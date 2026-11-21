package PagoNominas;

import java.io.BufferedReader;
import java.util.Random;

public class Utilidades_App {

    private static final Random RANDOM = new Random();

    public static String generarCuentaEmp () {
        
        String cuentaEmp = "";

        //Generar primer numero entre uno y dos aleatorio.

        ;
        int numeroUnoDos= RANDOM.nextInt(2)+1;

        // generar 8 digitos siguientenes entre 10000000-99999999

        long numeroCuenta = RANDOM.nextLong(900000000)+10000000;
        
        // devolver resultado
        cuentaEmp = String.valueOf(numeroUnoDos) + String.valueOf(numeroCuenta);

        return cuentaEmp;

    }

    public static float generarImporte(){


        // Crea un n umero entero entre 150000 y 300000 posteriomente divide entre 100 y mueve dos posiciones la coma hacia la izquierda.

        float importe = (150000 + RANDOM.nextInt(150001)) / 100f;


        return importe;

    }

    public static void crearFichero(){


    }
}
