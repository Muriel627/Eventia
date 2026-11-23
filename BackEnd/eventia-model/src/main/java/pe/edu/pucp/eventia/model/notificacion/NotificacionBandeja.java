package pe.edu.pucp.eventia.model.notificacion;

import java.time.LocalDateTime;

public record NotificacionBandeja(
        int idNotificacion,
        String asunto,
        String mensaje,
        LocalDateTime fechaEnvio,
        String estado,
        String idEvento,
        String enlace,
        String icono,
        LocalDateTime fechaLectura) {
}
