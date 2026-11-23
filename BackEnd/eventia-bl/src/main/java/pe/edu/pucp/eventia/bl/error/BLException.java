package pe.edu.pucp.eventia.bl.error;

public class BLException extends RuntimeException  {

    public BLException(String mensaje) {
        super(mensaje);
    }

    public BLException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}