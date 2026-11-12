package pe.edu.pucp.eventia.bl.error;

/** Falta la sesion o las credenciales no son validas. La API responde 401. */
public class NoAutenticadoException extends BLException {

    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
