package PagoNominas;

import java.io.IOException;
import java.util.List;

public class Principal {
    public static void main(String[] args){

        List<String> comando = List.of(
                "java", "-cp", System.getProperty("java.class.path"),
                Sub_AppGeneracionFT.class.getName(), "7", "C:\\Users\\daniel\\IdeaProjects\\Pago_de_nominas_PracticaDeProcesosEhilos\\src\\main\\java\\ficheros", "\\trasferencias.txt"
        );

        ProcessBuilder pb = new ProcessBuilder(comando);

        try {
            Process process = pb.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }
}
