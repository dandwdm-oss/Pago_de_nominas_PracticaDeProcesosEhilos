package PagoNominas;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class Principal {
    public static void main(String[] args) throws IOException, InterruptedException {
        String ruta = "C:\\Users\\daniel\\IdeaProjects\\Pago_de_nominas_PracticaDeProcesosEhilos\\src\\main\\java\\ficheros";
        String nombre = "trasferencias.txt";
        String cantidad = "7";
        int numHilos = 3;
        String classpath = System.getProperty("java.class.path");

        List<String> comandoGenerador = List.of(
                "java", "-cp", classpath,
                Sub_AppGeneracionFT.class.getName(), cantidad, nombre, ruta
        );

        List<String> comandoProcesador = List.of(
                "java", "-cp", classpath,
                SubApProcFT.class.getName()
        );

        ProcessBuilder pbGenerador = new ProcessBuilder(comandoGenerador);
        pbGenerador.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        pbGenerador.redirectError(ProcessBuilder.Redirect.INHERIT);

        ProcessBuilder pbProcesador = new ProcessBuilder(comandoProcesador);
        pbProcesador.redirectOutput(ProcessBuilder.Redirect.INHERIT);
        pbProcesador.redirectError(ProcessBuilder.Redirect.INHERIT);

        Process generador = pbGenerador.start();
        if (generador.waitFor() != 0) {
            return;
        }

        Process procesador = pbProcesador.start();
        try (PrintWriter entrada = new PrintWriter(procesador.getOutputStream(), true)) {
            entrada.println(ruta);
            entrada.println(nombre);
            entrada.println(cantidad);
            entrada.println(numHilos);
        }

        procesador.waitFor();
    }
}
