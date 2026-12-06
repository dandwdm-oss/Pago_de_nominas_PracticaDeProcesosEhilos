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


        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta, true))) {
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
            Files.createDirectories(carpeta.toPath());
            bloqueo.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException("Error al crear el bloqueo en " + bloqueo, e);
        }
    }
    public static void borrarFicheroBloqueo(String ruta) {
        File bloqueo = new File(ruta, "transferencias.lock");

        try {
            Files.deleteIfExists(bloqueo.toPath());
        } catch (IOException e) {
            throw new RuntimeException("Error al borrar el bloqueo: " + bloqueo, e);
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

            for (int i = 0; i < numHilos; i++) {
                // Enviamos un trabajador al grupo de hilos que creó el main.
                Future<?> tarea = executorService.submit(new Trabajador(directorDeProcesamiento,rutaInternas,rutaExternas,rutaSinSaldo));
                tareas.add(tarea);
            }

           // Todos los trabajadores están enviados. Ahora esperamos a que terminen.
            for (Future<?> tarea : tareas) {
                try {
                    tarea.get();
                } catch (ExecutionException e) {
                    throw new IOException("Error al procesar " + fichero.getName(), e.getCause());
                }
            }



        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }





    }





