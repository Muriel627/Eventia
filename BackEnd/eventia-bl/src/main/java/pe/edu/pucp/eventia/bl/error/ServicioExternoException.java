package pe.edu.pucp.eventia.bl.error;

public class ServicioExternoException extends BLException {

    public ServicioExternoException(String mensaje) {
        super(mensaje);
    }

    public ServicioExternoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
