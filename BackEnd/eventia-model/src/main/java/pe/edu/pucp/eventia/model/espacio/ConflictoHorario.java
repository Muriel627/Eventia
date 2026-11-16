package pe.edu.pucp.eventia.model.espacio;

import java.time.LocalTime;

/** Evento que choca con un horario pedido en un espacio (contrato C1). */
public record ConflictoHorario(
        String idEvento,
        String nombre,
        String organizador,
        LocalTime horaInicio,
        LocalTime horaFin,
        String estado,
        int nivelPrioridad) {
}
