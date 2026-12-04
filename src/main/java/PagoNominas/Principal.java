package PagoNominas;

import java.io.IOException;
import java.util.List;

public class Principal {
    public static void main(String[] args) {

        List<String> comando = List.of(
                "java", "-cp", System.getProperty("java.class.path"),
                Sub_AppGeneracionFT.class.getName(), "7", "trasferencias.txt", "C:\\Users\\daniel\\IdeaProjects\\Pago_de_nominas_PracticaDeProcesosEhilos\\src\\main\\java\\ficheros"
        );

        ProcessBuilder pb = new ProcessBuilder(comando);
        pb.inheritIO();

        try {

            Process proceso = pb.start();
            int codigoSalida = proceso.waitFor();
            System.out.println("Código de salida del subproceso: " + codigoSalida);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo iniciar el subproceso", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Se ha interrumpido la espera del subproceso.");
        }


    }
}
