package pe.edu.pucp.eventia.model.evento;

import java.util.List;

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
