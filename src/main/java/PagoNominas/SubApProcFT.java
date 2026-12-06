package PagoNominas;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

public class SubApProcFT {
    public static void main(String[] args) {

        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {

            String ruta = br.readLine();
            String nombre = br.readLine();
            int numTransferencias = Integer.parseInt(br.readLine());
            int numHilos = Integer.parseInt(br.readLine());
            BigDecimal saldoCuentaEmp = BigDecimal.valueOf(ThreadLocalRandom.current().nextInt(150000,270001),2).multiply(BigDecimal.valueOf(numTransferencias));

            File transferencias = new File(ruta, nombre);

            File bloqueo = new File(ruta, "transferencias.lock");

            try (ExecutorService executorService = Executors.newFixedThreadPool(numHilos)) {


            while (!Thread.currentThread().isInterrupted()) {
                if (transferencias.isFile() && !bloqueo.exists()) {
                    //Fichero listo

                    Utilidades_App.procesarFichero(transferencias, numTransferencias, numHilos,executorService,saldoCuentaEmp);

                    File carpetaFicheros = new File(ruta);
                    File carpetaJava = carpetaFicheros.getParentFile();
                    File carpetaProcesadas = new File(carpetaJava, "transferenciasProcesadas");


                    if (!carpetaProcesadas.isDirectory() && !carpetaProcesadas.mkdirs()) {
                        throw new IllegalStateException("No se pudo crear la carpeta " + carpetaProcesadas);
                    }

                    String nombreArchivo = System.currentTimeMillis() + "_" + transferencias.getName();
                    File destino = new File(carpetaProcesadas, nombreArchivo);

                    if (!transferencias.renameTo(destino)) {
                        throw new IllegalStateException("No se pudo mover el fichero a " + destino);
                    }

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




