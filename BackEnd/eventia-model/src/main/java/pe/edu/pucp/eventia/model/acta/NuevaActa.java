package pe.edu.pucp.eventia.model.acta;

import java.util.List;

/**
 * Datos que el administrador llena al registrar un acta. Los campos de
 * salida (estadoEquipamientoFinal, danios, puntaje, vistado) se ignoran
 * en un acta de recepcion, y mobiliario/observacionesEntrega en una de salida.
 */
public record NuevaActa(
        String idEvento,
        String estadoEspacio,           // BUENO, REGULAR, MALO
        String observaciones,
        boolean mobiliarioCompleto,
        String observacionesEntrega,
        String estadoEquipamientoFinal,
        boolean huboDanios,
        String detalleDanios,
        int puntaje,                    // 0 a 5
        boolean vistado,
        List<ItemActa> items) {
}
