package pe.edu.pucp.eventia.bl.error;

/** La persona esta identificada pero no tiene permiso para la operacion. La API responde 403. */
public class AccesoDenegadoException extends BLException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
