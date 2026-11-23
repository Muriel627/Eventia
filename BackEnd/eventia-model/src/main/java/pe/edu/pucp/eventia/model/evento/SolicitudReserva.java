package pe.edu.pucp.eventia.model.evento;

import pe.edu.pucp.eventia.model.enums.TipoEvento;
import pe.edu.pucp.eventia.model.enums.TipoModalidad;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record SolicitudReserva(
        String idEvento,
        String identificador,
        int idEspacio,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        int capacidad,
        String nombre,
        String descripcion,
        TipoEvento tipoEvento,
        TipoModalidad modalidad,
        String urlTransmision,
        List<String> requisitos,
        String justificacionConflicto) {
}
