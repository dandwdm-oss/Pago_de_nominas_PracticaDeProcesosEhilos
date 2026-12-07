package PagoNominas;

import java.io.File;
import java.math.BigDecimal;

public class Trabajador implements Runnable{

    private final DirectorDeProcesamiento DIRECTOR;
    private final File rutaInternas;
    private final File rutaExternas;
    private final File rutaSinSaldo;
    private BigDecimal importeTotalProcesado = BigDecimal.ZERO;
    private int numInternas;
    private int numExternas;
    private int numSinSaldo;
    private BigDecimal importeTotalPagado = BigDecimal.ZERO;

    public Trabajador(DirectorDeProcesamiento director, File rutaInternas,
                      File rutaExternas, File rutaSinSaldo) {
        this.DIRECTOR = director;
        this.rutaInternas = rutaInternas;
        this.rutaExternas = rutaExternas;
        this.rutaSinSaldo = rutaSinSaldo;

    }

    public File getRutaInternas() {
        return rutaInternas;
    }

    public File getRutaExternas() {
        return rutaExternas;
    }

    public File getRutaSinSaldo() {
        return rutaSinSaldo;
    }

    public BigDecimal getImporteTotalProcesado() {
        return importeTotalProcesado;
    }

    public int getNumInternas() {
        return numInternas;
    }

    public int getNumExternas() {
        return numExternas;
    }

    public int getNumSinSaldo() {
        return numSinSaldo;
    }

    public BigDecimal getImporteTotalPagado() {
        return importeTotalPagado;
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

                boolean pagada = DIRECTOR.intentarPagar(importe);

                if (!pagada) {
                    destino = rutaSinSaldo;
                }

                DIRECTOR.escribirTransferencia(destino, transferencia);

                // Toda transferencia procesada suma su importe, incluso si no se ha pagado.
                importeTotalProcesado = importeTotalProcesado.add(importe);

                if (cuenta.charAt(0) == '1') {
                    numInternas++;
                } else {
                    numExternas++;  // El switch anterior ya ha comprobado que empieza por '2'.
                }

                if (pagada) {
                    importeTotalPagado = importeTotalPagado.add(importe);
                } else {
                    numSinSaldo++;
                }


                transferencia = DIRECTOR.obtenerSiguiente();

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

    }
}
