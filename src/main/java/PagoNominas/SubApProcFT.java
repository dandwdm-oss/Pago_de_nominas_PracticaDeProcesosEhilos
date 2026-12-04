package PagoNominas;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

public class SubApProcFT {
    public static void main(String[] args) {

        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {

            String ruta = br.readLine();
            String nombre = br.readLine();
            int numTrasnferencias = Integer.parseInt(br.readLine());
            int numHilos = Integer.parseInt(br.readLine());

            File transferencias = new File(ruta, nombre);

            File bloqueo = new File(ruta, "transferencias.lock");

            while (!Thread.currentThread().isInterrupted()) {
                if (transferencias.isFile() && !bloqueo.exists()) {
                    //Fichero listo


                }

                Thread.sleep(1000);
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}




