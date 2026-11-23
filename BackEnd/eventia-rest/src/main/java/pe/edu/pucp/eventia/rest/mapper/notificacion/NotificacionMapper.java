package pe.edu.pucp.eventia.rest.mapper.notificacion;

import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;
import pe.edu.pucp.eventia.rest.dto.notificacion.NotificacionDTO;

import java.util.ArrayList;
import java.util.List;

public final class NotificacionMapper {

    private NotificacionMapper() {
    }

    public static NotificacionDTO toDTO(NotificacionBandeja n) {
        NotificacionDTO dto = new NotificacionDTO();
        dto.setIdNotificacion(n.idNotificacion());
        dto.setAsunto(n.asunto());
        dto.setMensaje(n.mensaje());
        dto.setFechaEnvio(n.fechaEnvio() == null ? null : n.fechaEnvio().toString());
        dto.setEstado(n.estado());
        dto.setIdEvento(n.idEvento());
        dto.setEnlace(n.enlace());
        dto.setIcono(n.icono() == null ? "bi-bell" : n.icono());
        dto.setFechaLectura(n.fechaLectura() == null ? null : n.fechaLectura().toString());
        return dto;
    }

    public static List<NotificacionDTO> toDTOs(List<NotificacionBandeja> lista) {
        List<NotificacionDTO> dtos = new ArrayList<>();
        for (NotificacionBandeja n : lista) {
            dtos.add(toDTO(n));
        }
        return dtos;
    }
}
