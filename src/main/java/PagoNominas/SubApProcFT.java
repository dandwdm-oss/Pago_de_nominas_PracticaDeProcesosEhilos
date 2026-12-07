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

        if (args.length != 4) {
            System.err.println("Se necesitan 4 argumentos: ruta, nombre, cantidad e hilos.");
            System.exit(1);
        }

        String ruta = args[0];
        String nombre = args[1];
        int numTransferencias = Integer.parseInt(args[2]);
        int numHilos = Integer.parseInt(args[3]);

        if (numTransferencias <= 0 || numHilos <= 0) {
            System.err.println("La cantidad de transferencias y de hilos debe ser positiva.");
            System.exit(1);
        }
            BigDecimal saldoCuentaEmp = BigDecimal.valueOf(ThreadLocalRandom.current().nextInt(150000,270001),2).multiply(BigDecimal.valueOf(numTransferencias));

            File transferencias = new File(ruta, nombre);

            File bloqueo = new File(ruta, "transferencias.lock");

            try (ExecutorService executorService = Executors.newFixedThreadPool(numHilos)) {

                System.out.println("PROCESADOR_LISTO");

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

                    System.out.println("FIN_LOTE");

                }

                Thread.sleep(1000);
            }

        } catch (InterruptedException e) {
                throw new RuntimeException(e);

            }


    }
}




