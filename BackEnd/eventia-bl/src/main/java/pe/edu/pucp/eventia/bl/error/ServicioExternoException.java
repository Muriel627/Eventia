package pe.edu.pucp.eventia.bl.error;

/** Un servicio externo (por ejemplo la API de login de la PUCP) no esta disponible. La API responde 503. */
public class ServicioExternoException extends BLException {

    public ServicioExternoException(String mensaje) {
        super(mensaje);
    }

    public ServicioExternoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
