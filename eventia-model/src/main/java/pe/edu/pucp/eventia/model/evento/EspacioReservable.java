package pe.edu.pucp.eventia.model.evento;

import java.util.List;

/**
 * Espacio que el organizador puede elegir en el paso 1 de la solicitud
 * (sp_listar_espacios_reservables). Vista propia del caso de uso de I3.
 */
public record EspacioReservable(
        int idEspacio,
        String nombre,
        String tipoEspacio,
        String ubicacion,
        int capacidadMaxima,
        String estado,
        String oficina,
        boolean enMantenimiento,
        List<String> inventario) {
}
