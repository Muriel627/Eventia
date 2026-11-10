package pe.edu.pucp.eventia.bl.error;

/** El recurso solicitado no existe. La API responde 404. */
public class NoEncontradoException extends BLException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}