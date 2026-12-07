package PagoNominas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Proceso secundario que genera un fichero con transferencias ficticias o simula un fallo de generación.
 * Recibe por la entrada estándar la cantidad, el nombre y la ruta; comunica el resultado por consola
 * y crea o elimina el fichero de bloqueo mientras escribe el lote.
 */
public class Sub_AppGeneracionFT {
    /**
     * Lee la configuración del lote, simula el tiempo y resultado de la generación y crea el fichero.
     * No devuelve un valor.
     *
     * @param args argumentos de línea de comandos (la configuración se recibe por la entrada estándar)
     */
    public static void main(String[] args) {

        Scanner entrada = new Scanner(System.in);

        int numTransferencias = Integer.parseInt(entrada.nextLine());
        String nombre = entrada.nextLine();
        String ruta = entrada.nextLine();

        String rutaCompleta = Path.of(ruta, nombre).toString();
        System.out.println("Ruta del fichero: " + rutaCompleta);


        Random random = new Random();


        // Añade una demora aleatoria de uno a cinco segundos para simular el proceso de generación.

        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(1, 6) * 1000L);

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // La probabilidad de error se obtiene con un entero uniforme entre 1 y 100, ambos incluidos.


        int numError = random.nextInt(100) + 1;

        // Los valores hasta 30 representan un fallo simulado; los demás permiten crear el fichero.

        if (numError <= 30) {

            System.err.println("Error al generar el fichero");
            System.exit(1);

        }
        else {


            Utilidades_App.crearFicheroBloqueo(ruta);


            Utilidades_App.crearFichero(rutaCompleta, numTransferencias);

            Utilidades_App.borrarFicheroBloqueo(ruta);


            System.out.println("Fichero creado correctamente");



            System.exit(0);


        }

    }
}
