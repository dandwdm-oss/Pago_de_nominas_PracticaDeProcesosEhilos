package PagoNominas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.List;
import java.util.Scanner;

/**
 * Punto de entrada de la aplicación de nóminas: recoge la configuración por consola y coordina
 * los procesos generador y procesador. Recibe los datos mediante preguntas interactivas y muestra
 * por consola los mensajes y resultados de los procesos secundarios; no produce un valor de retorno.
 */
public class Principal {
    /**
     * Solicita al usuario los datos del lote y arranca los procesos que lo generan y procesan.
     * Los errores de entrada/salida e interrupción se notifican por consola; ante una interrupción
     * también restaura el indicador de interrupción del hilo.
     * No devuelve un valor.
     *
     * @param args argumentos de línea de comandos (no se utilizan; la configuración se solicita por consola)
     */
    public static void main(String[] args) throws IOException, InterruptedException {

        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Nombre del fichero [transfer_data]: ");
            String nombre = teclado.nextLine().trim();
            if (nombre.isEmpty()) {
                nombre = "transfer_data";
            }

            System.out.print("Ruta del fichero [./]: ");
            String ruta = teclado.nextLine().trim();
            if (ruta.isEmpty()) {
                ruta = "./";
            }

            int cantidad = pedirEnteroPositivo(teclado, "Número de transferencias: ");
            int numHilos = pedirEnteroPositivo(teclado, "Número de hilos: ");

            ejecutar(ruta, nombre, cantidad, numHilos);

        } catch (IOException e) {
            System.err.println("Error de ejecución: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Se ha interrumpido la ejecución.");
        }
    }

    /**
     * Repite la pregunta hasta que el usuario introduzca un entero mayor que cero.
     *
     * @param teclado lector de las respuestas de consola
     * @param pregunta texto que se mostrará antes de leer cada respuesta
     * @return el entero positivo introducido
     */
    private static int pedirEnteroPositivo(Scanner teclado, String pregunta) {
        while (true) {
            System.out.print(pregunta);
            try {
                int valor = Integer.parseInt(teclado.nextLine().trim());
                if (valor > 0) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // Se muestra la indicación y se repite la pregunta.
            }
            System.out.println("Introduce un número entero mayor que cero.");
        }
    }

    /**
     * Arranca el procesador, espera a que esté listo y después ejecuta el generador del lote.
     * Envía al generador sus datos por la entrada estándar y muestra la salida del procesador.
     * No devuelve un valor.
     *
     * @param ruta directorio de entrada y salida de los ficheros del lote
     * @param nombre nombre del fichero de transferencias que generará el proceso secundario
     * @param cantidad cantidad esperada de transferencias
     * @param numHilos número de trabajadores que utilizará el procesador
     * @throws IOException si no se puede arrancar o comunicar con alguno de los procesos
     * @throws InterruptedException si se interrumpe la espera de un proceso
     */
    private static void ejecutar(String ruta, String nombre, int cantidad, int numHilos)
            throws IOException, InterruptedException {

        String classpath = System.getProperty("java.class.path");

        List<String> comandoProcesador = List.of(
                "java", "-cp", classpath, SubApProcFT.class.getName(),
                ruta, nombre, String.valueOf(cantidad), String.valueOf(numHilos)
        );

        List<String> comandoGenerador = List.of(
                "java", "-cp", classpath, Sub_AppGeneracionFT.class.getName()
        );

        ProcessBuilder pbProcesador = new ProcessBuilder(comandoProcesador);
        // Combina la salida de error con la estándar, que es el flujo leído para detectar los marcadores.
        pbProcesador.redirectErrorStream(true);

        ProcessBuilder pbGenerador = new ProcessBuilder(comandoGenerador);
        // La salida del generador se muestra directamente; la del procesador se consume desde este proceso.
        pbGenerador.redirectOutput(ProcessBuilder.Redirect.INHERIT);
        pbGenerador.redirectError(ProcessBuilder.Redirect.INHERIT);

        Process procesador = pbProcesador.start();

        try (BufferedReader salida = new BufferedReader(
                new InputStreamReader(procesador.getInputStream()))) {

            // El generador no debe crear el fichero hasta que el procesador esté listo para detectarlo.
            if (!leerHasta(salida, "PROCESADOR_LISTO")) {
                System.err.println("El procesador terminó durante el arranque. Código: "
                        + procesador.waitFor());
                return;
            }

            Process generador = pbGenerador.start();
            try {
                // Orden que leerá Sub_AppGeneracionFT por System.in.
                try (PrintWriter entrada = new PrintWriter(generador.getOutputStream(), true)) {
                    entrada.println(cantidad);
                    entrada.println(nombre);
                    entrada.println(ruta);
                }

                int codigo = generador.waitFor();
                if (codigo != 0) {
                    System.err.println("El generador ha fallado. Código: " + codigo);
                    return;
                }
            } finally {
                if (generador.isAlive()) {
                    generador.destroyForcibly();
                }
            }

            // Muestra las acciones y el informe hasta que termina este lote.
            if (!leerHasta(salida, "FIN_LOTE")) {
                System.err.println("El procesador terminó sin completar el informe. Código: "
                        + procesador.waitFor());
            }

        } finally {
            if (procesador.isAlive()) {
                procesador.destroyForcibly();
            }
            procesador.waitFor();
        }
    }

    /**
     * Imprime la salida del procesador hasta encontrar el marcador indicado o terminar su salida.
     *
     * @param salida flujo de texto emitido por el proceso
     * @param mensajeEsperado línea que señala el final de la sección que se desea leer
     * @return {@code true} si se encontró el marcador; {@code false} si el flujo terminó antes
     * @throws IOException si ocurre un error al leer la salida del proceso
     */
    private static boolean leerHasta(BufferedReader salida, String mensajeEsperado)
            throws IOException {

        String linea;
        while ((linea = salida.readLine()) != null) {
            if (linea.equals(mensajeEsperado)) {
                return true;
            }
            System.out.println(linea);
        }
        return false;
    }
}
