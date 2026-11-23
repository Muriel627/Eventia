package pe.edu.pucp.eventia.model.espacio;

import java.time.LocalTime;

public record ConflictoHorario(
        String idEvento,
        String nombre,
        String organizador,
        LocalTime horaInicio,
        LocalTime horaFin,
        String estado,
        int nivelPrioridad) {
}
