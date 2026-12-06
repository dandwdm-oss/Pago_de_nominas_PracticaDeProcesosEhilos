package PagoNominas;

import java.io.File;
import java.math.BigDecimal;

public class Trabajador implements Runnable{

    private final DirectorDeProcesamiento DIRECTOR;
    private final File rutaInternas;
    private final File rutaExternas;
    private final File rutaSinSaldo;

    public Trabajador(DirectorDeProcesamiento director, File rutaInternas,
                      File rutaExternas, File rutaSinSaldo) {
        this.DIRECTOR = director;
        this.rutaInternas = rutaInternas;
        this.rutaExternas = rutaExternas;
        this.rutaSinSaldo = rutaSinSaldo;

    }

    @Override
    public void run() {

            String transferencia = DIRECTOR.obtenerSiguiente();


            while (transferencia!=null){

                String[] datos = transferencia.split(";");
                String cuenta = datos[0];
                BigDecimal importe = new BigDecimal(datos[1]);

                File destino;

                switch (cuenta.charAt(0)) {
                    case '1' : destino = rutaInternas;
                    break;
                    case '2' :  destino = rutaExternas;
                    break;
                    default:
                        throw new IllegalArgumentException("Cuenta incorrecta: " + cuenta);
                };

                if (!DIRECTOR.intentarPagar(importe)) {
                    destino = rutaSinSaldo;
                }

                DIRECTOR.escribirTransferencia(destino, transferencia);


                transferencia = DIRECTOR.obtenerSiguiente();

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

    }
}
