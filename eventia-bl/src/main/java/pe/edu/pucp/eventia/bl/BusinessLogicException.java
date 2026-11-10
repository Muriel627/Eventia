package pe.edu.pucp.eventia.bl;

import pe.edu.pucp.eventia.bl.error.BLException;

/**
 * Excepcion historica del proyecto. Ahora extiende BLException para que el
 * codigo existente siga compilando sin cambios y la API pueda tratarla igual
 * que las excepciones nuevas (responde 400).
 */
public class BusinessLogicException extends BLException {

    public BusinessLogicException(String mensaje) {
        super(mensaje);
    }

    public BusinessLogicException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}