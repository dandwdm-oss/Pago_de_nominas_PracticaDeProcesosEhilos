package PagoNominas;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SubApProcFT {
    public static void main(String[] args) {

        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {

            String ruta = br.readLine();
            String nombre = br.readLine();
            int numTrasnferencias = Integer.parseInt(br.readLine());
            int numHilos = Integer.parseInt(br.readLine());

            File transferencias = new File(ruta, nombre);

            File bloqueo = new File(ruta, "transferencias.lock");

            try (ExecutorService executorService = Executors.newFixedThreadPool(numHilos)) {


            while (!Thread.currentThread().isInterrupted()) {
                if (transferencias.isFile() && !bloqueo.exists()) {
                    //Fichero listo

                    Utilidades_App.procesarFichero(transferencias, numTrasnferencias, numHilos,executorService);



                }

                Thread.sleep(1000);
            }

        }


        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}




