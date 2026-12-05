package PagoNominas;

public class Trabajador implements Runnable{

    private final DirectorDeProcesamiento DIRECTOR;

    public Trabajador(DirectorDeProcesamiento director) {
        this.DIRECTOR = director;
    }

    @Override
    public void run() {

            String transferencia = DIRECTOR.obtenerSiguiente();

            while (transferencia!=null){

                transferencia = DIRECTOR.obtenerSiguiente();
            }

    }
}
