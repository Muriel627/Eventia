package pe.edu.pucp.eventia.model.notificacion;

import java.time.LocalDateTime;

/** Notificacion tal como la ve su destinatario en la campana y en el historial. */
public record NotificacionBandeja(
        int idNotificacion,
        String asunto,
        String mensaje,
        LocalDateTime fechaEnvio,
        String estado,            // ENVIADA o LEIDA
        String idEvento,
        String enlace,
        String icono,
        LocalDateTime fechaLectura) {
}
