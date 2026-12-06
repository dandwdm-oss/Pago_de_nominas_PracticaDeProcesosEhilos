package PagoNominas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Sub_AppGeneracionFT {
    public static void main(String[] args) {

        int numeroTransacciones = Integer.parseInt(args[0]);
        String nombre = args[1];
        String ruta = args[2];

        String rutaCompleta = Path.of(ruta, nombre).toString();
        System.out.println("Ruta del fichero: " + rutaCompleta);


        Random random = new Random();


        //Esperar aleatoriaente entre (1-5 seg)

        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(1, 6) * 1000L);

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        //Generar un numero aleatirio entre (1-100)


        int numError = random.nextInt(100) + 1;

        //Si ese numero es <= 30, fichero genrado con errores (produce un codigo de error y termina su ejecución)

        if (numError <= 30) {

            System.err.println("Error al generar el fichero");
            System.exit(1);

        }
        //Si el numero generado es >= 31, el fichero se creo correctamente continua con la ejecución
        else {


            Utilidades_App.crearFicheroBloqueo(ruta);


            Utilidades_App.crearFichero(rutaCompleta, numeroTransacciones);


            System.out.println("Fichero creado correctamente");

            Utilidades_App.borrarFicheroBloqueo(ruta);

            System.exit(0);


        }

    }
}
