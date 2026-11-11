package pe.edu.pucp.eventia.bl.error;

/**
 * Excepcion base de la capa de negocio (estandar del curso: BLException,
 * NoEncontradoException y ValidacionException). La capa REST la traduce
 * a un codigo HTTP en ManejadorErrores.
 */
public class BLException extends RuntimeException  {

    public BLException(String mensaje) {
        super(mensaje);
    }

    public BLException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}