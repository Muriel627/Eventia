package pe.edu.pucp.eventia.reportes;

public class ReporteException extends RuntimeException {

    public ReporteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
