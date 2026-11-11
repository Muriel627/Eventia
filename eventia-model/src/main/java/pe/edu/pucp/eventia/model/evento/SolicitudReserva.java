package pe.edu.pucp.eventia.model.evento;

import pe.edu.pucp.eventia.model.enums.TipoEvento;
import pe.edu.pucp.eventia.model.enums.TipoModalidad;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Datos que el organizador envia al solicitar (o editar) una reserva (RF-05).
 * idEvento es null al registrar: lo genera la base de datos (EV-###).
 * identificador: codigo PUCP o correo de la sesion (contrato C6).
 * capacidad: capacidad personalizada del evento (contrato C2, <= capacidad del espacio).
 * justificacionConflicto: solo si el horario se cruza con otra reserva; se envia en el aviso al aprobador.
 */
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
