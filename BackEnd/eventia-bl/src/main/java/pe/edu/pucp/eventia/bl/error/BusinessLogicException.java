package pe.edu.pucp.eventia.bl.error;

import pe.edu.pucp.eventia.bl.error.BLException;

public class BusinessLogicException extends BLException {

    public BusinessLogicException(String mensaje) {
        super(mensaje);
    }

    public BusinessLogicException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}