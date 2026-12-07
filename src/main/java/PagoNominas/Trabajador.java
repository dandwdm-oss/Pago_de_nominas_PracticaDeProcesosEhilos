package PagoNominas;

import java.io.File;
import java.math.BigDecimal;

/**
 * Tarea concurrente que consume transferencias del director, intenta pagarlas y las clasifica por
 * cuenta y disponibilidad de saldo. Recibe el coordinador y tres ficheros de salida; mantiene
 * contadores e importes procesados y pagados que pueden consultarse al terminar la tarea.
 */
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

    /**
     * Crea un trabajador asociado al coordinador y a los ficheros de clasificación.
     *
     * @param director coordinador que entrega transferencias y controla el saldo común
     * @param rutaInternas destino de las transferencias a cuentas internas
     * @param rutaExternas destino de las transferencias a cuentas externas
     * @param rutaSinSaldo destino de las transferencias que no pudieron pagarse
     */
    public Trabajador(DirectorDeProcesamiento director, File rutaInternas,
                      File rutaExternas, File rutaSinSaldo) {
        this.DIRECTOR = director;
        this.rutaInternas = rutaInternas;
        this.rutaExternas = rutaExternas;
        this.rutaSinSaldo = rutaSinSaldo;

    }

    /** @return fichero de destino de las transferencias internas */
    public File getRutaInternas() {
        return rutaInternas;
    }

    /** @return fichero de destino de las transferencias externas */
    public File getRutaExternas() {
        return rutaExternas;
    }

    /** @return fichero de destino de las transferencias que no pudieron pagarse */
    public File getRutaSinSaldo() {
        return rutaSinSaldo;
    }

    /** @return suma de los importes de todas las transferencias procesadas por este trabajador */
    public BigDecimal getImporteTotalProcesado() {
        return importeTotalProcesado;
    }

    /** @return número de transferencias dirigidas a cuentas internas */
    public int getNumInternas() {
        return numInternas;
    }

    /** @return número de transferencias dirigidas a cuentas externas */
    public int getNumExternas() {
        return numExternas;
    }

    /** @return número de transferencias que no se pudieron pagar por falta de saldo */
    public int getNumSinSaldo() {
        return numSinSaldo;
    }

    /** @return suma de los importes de las transferencias pagadas por este trabajador */
    public BigDecimal getImporteTotalPagado() {
        return importeTotalPagado;
    }

    /**
     * Procesa las transferencias asignadas hasta que el director indica que no quedan más.
     * Cada línea debe contener una cuenta y un importe separados por punto y coma; los resultados
     * se escriben en el fichero correspondiente y se actualizan los contadores de esta tarea.
     * No devuelve un valor.
     */
    @Override
    public void run() {

            String transferencia = DIRECTOR.obtenerSiguiente();


            while (transferencia!=null){

                // El formato del fichero separa el número de cuenta y el importe con punto y coma.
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

                // Introduce una pausa entre transferencias para simular el tiempo de procesamiento.
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

    }
}
