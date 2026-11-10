package pe.edu.pucp.eventia.model.acta;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Acta completa tal como la muestra la constancia (vista vw_acta):
 * datos del acta, del evento, del espacio, las dos firmas y el conteo.
 * Los campos de recepcion o de salida quedan vacios segun tipoActa.
 */
public record ActaResumen(
        String idActa,
        String tipoActa,                 // RECEPCION o SALIDA
        String idEvento,
        String evento,
        LocalDate fechaEvento,
        LocalTime horaInicio,
        LocalTime horaFin,
        String espacio,
        String ubicacion,
        int idOficina,
        int idOrganizador,
        String organizador,
        String estadoEspacio,
        String observaciones,
        LocalDateTime fechaHoraRegistro,
        boolean mobiliarioCompleto,
        String observacionesEntrega,
        String estadoEquipamientoFinal,
        boolean huboDanios,
        String detalleDanios,
        int puntaje,
        boolean vistado,
        Integer idAdministradorFirmante,
        FirmaActa firmaAdministrador,
        FirmaActa firmaOrganizador,
        List<ItemActa> items) {

    public boolean esRecepcion() {
        return "RECEPCION".equals(tipoActa);
    }

    public boolean firmadaPorOrganizador() {
        return firmaOrganizador != null;
    }

    /** Devuelve la misma acta con su conteo de inventario. */
    public ActaResumen conItems(List<ItemActa> conteo) {
        return new ActaResumen(idActa, tipoActa, idEvento, evento, fechaEvento, horaInicio, horaFin, espacio,
                ubicacion, idOficina, idOrganizador, organizador, estadoEspacio, observaciones, fechaHoraRegistro,
                mobiliarioCompleto, observacionesEntrega, estadoEquipamientoFinal, huboDanios, detalleDanios,
                puntaje, vistado, idAdministradorFirmante, firmaAdministrador, firmaOrganizador, List.copyOf(conteo));
    }
}
