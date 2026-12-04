package PagoNominas;

import java.io.*;
import java.util.Locale;
import java.util.Random;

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

    public static void crearFicheroBloqueo() {

        File bloqueo = new File("C:\\ficheros", "transferencias.lock");
        try {
            bloqueo.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


}


