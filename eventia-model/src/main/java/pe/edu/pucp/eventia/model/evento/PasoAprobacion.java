package pe.edu.pucp.eventia.model.evento;

import java.time.LocalDateTime;

/** Un paso del flujo de aprobacion de un evento (REGISTRO_APROBACION), para el seguimiento. */
public record PasoAprobacion(
        int idAprobacion,
        String tipoAprobacion,
        String estado,
        LocalDateTime fechaEmision,
        LocalDateTime fechaRespuesta,
        String motivoRechazo,
        String responsable) {
}
