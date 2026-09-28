package pe.edu.pucp.eventia.bl;

public class BusinessLogicException extends Exception {

    public BusinessLogicException(String mensaje) {
        super(mensaje);
    }

    public BusinessLogicException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}