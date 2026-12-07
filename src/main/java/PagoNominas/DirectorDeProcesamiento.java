package PagoNominas;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Coordina la distribución de transferencias entre los trabajadores y protege el saldo compartido.
 * Recibe una lista de transferencias y un saldo inicial mediante el constructor; entrega cada
 * transferencia una sola vez, informa si un pago puede realizarse y escribe transferencias
 * clasificadas en los ficheros de destino.
 */
public class DirectorDeProcesamiento {

    // Lista que ya has rellenado al leer el fichero.
    // Una vez que arranquen los hilos, la lista debe permanecer sin cambios.
    private  List<String> transferencias;
    private BigDecimal saldoCuentaEmp;

    // Posición de la próxima transferencia que vamos a entregar.
    // Empieza en 0 porque es la primera posición de una lista en Java.
    private int siguienteIndice = 0;

    /**
     * Crea el coordinador con las transferencias pendientes y el saldo disponible.
     *
     * @param transferencias líneas de transferencia que consumirán los trabajadores
     * @param saldoCuentaEmp saldo inicial compartido para pagar las transferencias
     */
    public DirectorDeProcesamiento(List<String> transferencias, BigDecimal saldoCuentaEmp) {
        this.transferencias = transferencias;
        this.saldoCuentaEmp = saldoCuentaEmp;
    }

    /**
     * Entrega la siguiente transferencia disponible de forma segura entre hilos.
     *
     * @return la próxima línea de transferencia o {@code null} cuando ya se han entregado todas
     */
    // Cada trabajador llama a este método cuando está listo para otra transferencia.
    // "synchronized" permite que solo un hilo a la vez ejecute este método
    // sobre el mismo coordinador. Los demás esperan su turno para entrar.
    public synchronized String obtenerSiguiente() {

        // Caso 1. Ya se han repartido todas las transferencias.
        // Por ejemplo, si hay 10, la última posición válida es la 9.
        // Cuando el índice llega a 10, devolvemos null para que el hilo termine.
        if (siguienteIndice >= transferencias.size()) {
            return null;
        }

        // Caso 2. Todavía quedan transferencias.
        // Recogemos la que corresponde a la posición actual.
        String transferencia = transferencias.get(siguienteIndice);

        // Avanzamos el índice ANTES de salir del método.
        // Así, el próximo hilo que entre encontrará la posición siguiente.
        siguienteIndice++;

        // Entregamos la transferencia. Al salir del método se libera el bloqueo
        // y otro hilo puede entrar, aunque el primero siga clasificando la suya.
        return transferencia;
    }

    /**
     * Descuenta del saldo el importe solicitado si hay fondos suficientes.
     * La sincronización hace que la comprobación y el descuento sean una única operación respecto a otros hilos.
     *
     * @param importe cantidad que se intentará pagar
     * @return {@code true} si se descontó el importe; {@code false} si el saldo no era suficiente
     */
    public synchronized boolean intentarPagar(BigDecimal importe) {
        if (saldoCuentaEmp.compareTo(importe) < 0) {
            return false;
        }

        saldoCuentaEmp = saldoCuentaEmp.subtract(importe);
        return true;
    }

    /**
     * Añade una línea de transferencia al fichero indicado.
     * La escritura se sincroniza con las demás escrituras del mismo coordinador y se añade al final del fichero.
     * No devuelve un valor.
     *
     * @param destino fichero al que se añadirá la transferencia
     * @param transferencia línea completa que se escribirá
     */
    public synchronized void escribirTransferencia(File destino, String transferencia) {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(destino, true))) {
            escritor.write(transferencia);
            escritor.newLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Error al escribir en " + destino, e);
        }
    }
}

