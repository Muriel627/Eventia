package pe.edu.pucp.eventia.model.evento;

import java.time.LocalDateTime;

public record PasoAprobacion(
        int idAprobacion,
        String tipoAprobacion,
        String estado,
        LocalDateTime fechaEmision,
        LocalDateTime fechaRespuesta,
        String motivoRechazo,
        String responsable) {
}
