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

/**
 * Agrupa operaciones estáticas de generación, gestión de ficheros y procesamiento de transferencias.
 * Recibe rutas, cantidades, datos del lote y recursos de ejecución como parámetros; produce los
 * ficheros de entrada/salida y el informe agregado del trabajo realizado.
 */
public class Utilidades_App {

    private static final Random RANDOM = new Random();

    /**
     * Genera un número de cuenta ficticio cuyo primer dígito identifica su categoría.
     *
     * @return cuenta aleatoria como cadena, comenzando por 1 o 2
     */
    public static String generarCuentaEmp() {

        String cuentaEmp = "";

        //Generar primer numero entre uno y dos aleatorio.

        ;
        int numeroUnoDos = RANDOM.nextInt(2) + 1;

        // Añade un número aleatorio en el intervalo [10 000 000, 910 000 000) al prefijo de categoría.

        long numeroCuenta = RANDOM.nextLong(900000000) + 10000000;

        // devolver resultado
        cuentaEmp = String.valueOf(numeroUnoDos) + String.valueOf(numeroCuenta);

        return cuentaEmp;

    }

    /**
     * Genera un importe ficticio con dos decimales dentro del intervalo de 1 500,00 a 3 000,00.
     *
     * @return importe aleatorio expresado como {@code float}
     */
    public static float generarImporte() {


        // El entero de centavos entre 150 000 y 300 000 se divide entre 100 para obtener el importe.

        float importe = (150000 + RANDOM.nextInt(150001)) / 100f;


        return importe;

    }

    /**
     * Crea o reemplaza un fichero con el número solicitado de transferencias ficticias.
     * Cada línea contiene una cuenta y un importe separados por punto y coma.
     * No devuelve un valor.
     *
     * @param ruta ruta completa del fichero que se escribirá
     * @param numTransacciones cantidad de líneas que se generarán
     */
    public static void crearFichero(String ruta, int numTransacciones) {


        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            for (int i = 0; i < numTransacciones; i++) {

                String numCuenta = Utilidades_App.generarCuentaEmp();
                float importe = Utilidades_App.generarImporte();

                // Locale.US fija el punto decimal para que el formato no dependa de la región del sistema.
                bw.write(numCuenta + ";" + String.format(Locale.US, "%.2f", importe));
                bw.newLine();

            }

        } catch (IOException e) {
            throw new RuntimeException("Error al escribir en " + ruta, e);
        }


    }

    /**
     * Crea el directorio indicado si hace falta y crea de forma exclusiva el fichero de bloqueo.
     * No devuelve un valor.
     *
     * @param ruta directorio donde se creará {@code transferencias.lock}
     */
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

    /**
     * Elimina el fichero de bloqueo del directorio indicado si existe.
     * No devuelve un valor.
     *
     * @param ruta directorio que contiene {@code transferencias.lock}
     */
    public static void borrarFicheroBloqueo(String ruta) {
        File bloqueo = new File(ruta, "transferencias.lock");

        if (bloqueo.exists() && !bloqueo.delete()) {
            throw new IllegalStateException("No se pudo borrar el bloqueo " + bloqueo);
        }
    }

    /**
     * Lee y valida un lote, lo reparte entre trabajadores y espera a que todas las tareas terminen.
     * Al finalizar, imprime los resultados individuales y el total del lote.
     * No devuelve un valor.
     *
     * @param fichero fichero de entrada con las transferencias
     * @param numTranferencias cantidad de líneas esperada en el fichero
     * @param numHilos cantidad de trabajadores que se enviarán al ejecutor
     * @param executorService ejecutor de hilos que realiza las tareas
     * @param saldoCuentaEmp saldo compartido disponible para pagar transferencias
     */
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

            // La lista queda completa antes de arrancar los trabajadores, que la consumen en paralelo.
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

            // get() espera a cada tarea y permite propagar aquí los fallos ocurridos dentro de un trabajador.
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

    /**
     * Imprime las estadísticas de cada trabajador y acumula las cifras globales del lote.
     * No devuelve un valor.
     *
     * @param trabajadores tareas completadas cuyos contadores se incluirán en el informe
     */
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





