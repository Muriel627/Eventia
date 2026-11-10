package pe.edu.pucp.eventia.bl.error;

/** Los datos no cumplen una regla de negocio. La API responde 400. */
public class ValidacionException extends BLException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}