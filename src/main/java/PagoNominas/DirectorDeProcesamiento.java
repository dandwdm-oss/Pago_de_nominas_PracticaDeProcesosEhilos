package PagoNominas;

import java.util.List;

public class DirectorDeProcesamiento {

    // Lista que ya has rellenado al leer el fichero.
    // Una vez que arranquen los hilos, la lista debe permanecer sin cambios.
    private final List<String> transferencias;

    // Posición de la próxima transferencia que vamos a entregar.
    // Empieza en 0 porque es la primera posición de una lista en Java.
    private int siguienteIndice = 0;

    public DirectorDeProcesamiento(List<String> transferencias) {
        // Guardamos la lista recibida para poder consultarla en obtenerSiguiente().
        // "this.transferencias" es el atributo de este coordinador.
        this.transferencias = transferencias;
    }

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
}

