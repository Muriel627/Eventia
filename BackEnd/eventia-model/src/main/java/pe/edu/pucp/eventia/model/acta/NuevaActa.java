package pe.edu.pucp.eventia.model.acta;

import java.util.List;

public record NuevaActa(
        String idEvento,
        String estadoEspacio,
        String observaciones,
        boolean mobiliarioCompleto,
        String observacionesEntrega,
        String estadoEquipamientoFinal,
        boolean huboDanios,
        String detalleDanios,
        int puntaje,
        boolean vistado,
        List<ItemActa> items) {
}
