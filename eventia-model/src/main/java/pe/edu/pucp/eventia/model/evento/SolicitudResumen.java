package pe.edu.pucp.eventia.model.evento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Una fila de "Mis eventos" (sp_listar_solicitudes_organizador). */
public record SolicitudResumen(
        String idEvento,
        String nombre,
        String tipoEvento,
        String tipoModalidad,
        String estado,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        int capacidad,
        int idEspacio,
        String espacio,
        String ubicacion,
        LocalDateTime fechaSolicitud,
        int inscritos,
        int enConflicto) {
}
