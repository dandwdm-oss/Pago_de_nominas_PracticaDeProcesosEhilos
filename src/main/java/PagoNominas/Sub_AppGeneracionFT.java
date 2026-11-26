package PagoNominas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Sub_AppGeneracionFT {
    public static void main(String[] args) {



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

            try(BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {

                String rutaFichero = br.readLine();

                String nombre = br.readLine();

                int numeroTransacciones = Integer.parseInt(br.readLine().trim());

            } catch (IOException e) {
                throw new RuntimeException(e);
            }


            System.out.println("Fichero creado correctamente");

            //Recoger datos para la transación

            //Generar fichero




        }

    }
}
