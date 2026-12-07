package PagoNominas;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class Utilidades_App {

    private static final Random RANDOM = new Random();

    public static String generarCuentaEmp() {

        String cuentaEmp = "";

        //Generar primer numero entre uno y dos aleatorio.

        ;
        int numeroUnoDos = RANDOM.nextInt(2) + 1;

        // generar 8 digitos siguientenes entre 10000000-99999999

        long numeroCuenta = RANDOM.nextLong(900000000) + 10000000;

        // devolver resultado
        cuentaEmp = String.valueOf(numeroUnoDos) + String.valueOf(numeroCuenta);

        return cuentaEmp;

    }

    public static float generarImporte() {


        // Crea un n umero entero entre 150000 y 300000 posteriomente divide entre 100 y mueve dos posiciones la coma hacia la izquierda.

        float importe = (150000 + RANDOM.nextInt(150001)) / 100f;


        return importe;

    }

    public static void crearFichero(String ruta, int numTransacciones) {


        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            for (int i = 0; i < numTransacciones; i++) {

                String numCuenta = Utilidades_App.generarCuentaEmp();
                float importe = Utilidades_App.generarImporte();

                bw.write(numCuenta + ";" + String.format(Locale.US, "%.2f", importe));
                bw.newLine();

            }

        } catch (IOException e) {
            throw new RuntimeException("Error al escribir en " + ruta, e);
        }


    }

    public static void crearFicheroBloqueo(String ruta) {
        File carpeta = new File(ruta);
        File bloqueo = new File(carpeta, "transferencias.lock");

        try {
            if (!carpeta.isDirectory() && !carpeta.mkdirs() && !carpeta.isDirectory()) {
                throw new IOException("No se pudo crear la carpeta " + carpeta);
            }

            if (!bloqueo.createNewFile()) {
                throw new IOException("Ya existe el bloqueo " + bloqueo);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error al crear el bloqueo " + bloqueo, e);
        }
    }

    public static void borrarFicheroBloqueo(String ruta) {
        File bloqueo = new File(ruta, "transferencias.lock");

        if (bloqueo.exists() && !bloqueo.delete()) {
            throw new IllegalStateException("No se pudo borrar el bloqueo " + bloqueo);
        }
    }

    public static void procesarFichero(File fichero, int numTranferencias, int numHilos, ExecutorService executorService, BigDecimal saldoCuentaEmp){

        if (numHilos <=0){
            System.err.println("Debe haber al menos un hilo");
            System.exit(3);
        }

        List<String> trasferencias = new ArrayList<>();

        try(BufferedReader lect = new BufferedReader(new FileReader(fichero))) {

            String linea;

            while((linea=lect.readLine())!=null){

                trasferencias.add(linea);

            }

            if (trasferencias.size()!=numTranferencias){
                System.err.println("Se esperaban " + numTranferencias + " trasferencias y se han leido "+ trasferencias.size());
                System.exit(4);
            }

            DirectorDeProcesamiento directorDeProcesamiento = new DirectorDeProcesamiento(trasferencias,saldoCuentaEmp);

            File carpeta = fichero.getAbsoluteFile().getParentFile();
            File rutaInternas = new File(carpeta, "internas.txt");
            File rutaExternas = new File(carpeta, "externas.txt");
            File rutaSinSaldo = new File(carpeta, "sinSaldo.txt");



            List<Future<?>> tareas = new ArrayList<>();
            List<Trabajador> trabajadores = new ArrayList<>();

            for (int i = 0; i < numHilos; i++) {
                Trabajador trabajador = new Trabajador(
                        directorDeProcesamiento, rutaInternas, rutaExternas, rutaSinSaldo
                );

                trabajadores.add(trabajador);
                Future<?> tarea = executorService.submit(trabajador);
                tareas.add(tarea);
            }

            for (Future<?> tarea : tareas) {
                try {
                    tarea.get();
                } catch (ExecutionException e) {
                    throw new IOException("Error al procesar " + fichero.getName(), e.getCause());
                }
            }

            mostrarInforme(trabajadores);

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    private static void mostrarInforme(List<Trabajador> trabajadores) {
        int internas = 0;
        int externas = 0;
        int sinSaldo = 0;
        BigDecimal procesado = BigDecimal.ZERO;
        BigDecimal pagado = BigDecimal.ZERO;

        for (int i = 0; i < trabajadores.size(); i++) {
            Trabajador t = trabajadores.get(i);

            System.out.printf(
                    "Trabajador %d | Procesadas: %d | Importe procesado: %.2f | "
                            + "Importe pagado: %.2f | Internas: %d | Externas: %d | Sin saldo: %d%n",
                    i + 1, t.getNumInternas() + t.getNumExternas(),
                    t.getImporteTotalProcesado(), t.getImporteTotalPagado(),
                    t.getNumInternas(), t.getNumExternas(), t.getNumSinSaldo()
            );

            internas += t.getNumInternas();
            externas += t.getNumExternas();
            sinSaldo += t.getNumSinSaldo();
            procesado = procesado.add(t.getImporteTotalProcesado());
            pagado = pagado.add(t.getImporteTotalPagado());
        }

        System.out.printf(
                "TOTAL | Procesadas: %d | Importe procesado: %.2f | Importe pagado: %.2f | "
                        + "Internas: %d | Externas: %d | Sin saldo: %d%n",
                internas + externas, procesado, pagado, internas, externas, sinSaldo
        );
    }





    }





