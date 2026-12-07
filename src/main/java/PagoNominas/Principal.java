package PagoNominas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.List;
import java.util.Scanner;

public class Principal {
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
        pbProcesador.redirectErrorStream(true);

        ProcessBuilder pbGenerador = new ProcessBuilder(comandoGenerador);
        pbGenerador.redirectOutput(ProcessBuilder.Redirect.INHERIT);
        pbGenerador.redirectError(ProcessBuilder.Redirect.INHERIT);

        Process procesador = pbProcesador.start();

        try (BufferedReader salida = new BufferedReader(
                new InputStreamReader(procesador.getInputStream()))) {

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
