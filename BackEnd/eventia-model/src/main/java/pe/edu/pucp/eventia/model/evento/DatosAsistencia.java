package pe.edu.pucp.eventia.model.evento;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lo necesario para registrar la asistencia de una inscripcion (codigo QR del asistente):
 * quien es, a que evento corresponde, quien lo organiza y cuando ocurre.
 */
public record DatosAsistencia(
        int idInscripcion,
        int idAsistente,
        String asistente,
        String idEvento,
        String evento,
        int idOrganizador,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        String estadoInscripcion,
        boolean asistio) {
}
