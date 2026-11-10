package pe.edu.pucp.eventia.model.acta;

/**
 * Una fila del conteo de inventario de un acta (tabla ACTA_ITEM):
 * cuanto se esperaba segun el inventario del espacio y cuanto se verifico.
 */
public record ItemActa(
        Integer idArticulo,
        String nombreArticulo,
        int cantidadEsperada,
        int cantidadVerificada,
        String estado,          // DISPONIBLE, DANIADO, EN_MANTENIMIENTO, FALTANTE
        String observacion) {
}
