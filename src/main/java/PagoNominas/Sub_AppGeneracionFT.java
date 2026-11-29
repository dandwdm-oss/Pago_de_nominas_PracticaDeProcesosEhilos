package PagoNominas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Sub_AppGeneracionFT {
    public static void main(String[] args) {

        int numero = Integer.parseInt(args[0]);
        String nombre = args[1];
        String ruta = args[2];

        String rutaCompleta = ruta + nombre;



        Random random = new Random();


        //Esperar aleatoriaente entre (1-5 seg)

        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(1,6)* 1000L);

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        //Generar un numero aleatirio entre (1-100)



        int numError = random.nextInt(100) + 1;

        //Si ese numero es <= 30, fichero genrado con errores (produce un codigo de error y termina su ejecución)

        if (numError <= 30) {

            System.out.println("Error al generar el fichero");
            System.exit(1);

        }
        //Si el numero generado es >= 31, el fichero se creo correctamente continua con la ejecución
        else{

          Utilidades_App.crearFichero(rutaCompleta,numero);


            System.out.println("Fichero creado correctamente");

            //Recoger datos para la transación

            //Generar fichero




        }

    }
}
