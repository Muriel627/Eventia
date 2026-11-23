package pe.edu.pucp.eventia.rest.mapper.aprobacion;

import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.rest.dto.aprobacion.AprobacionDTO;

import java.util.ArrayList;
import java.util.List;

public final class AprobacionMapper {

    private AprobacionMapper() {}

    public static AprobacionDTO toDTO(RegistroAprobacion ap) {
        if (ap == null) return null;
        AprobacionDTO dto = new AprobacionDTO();
        dto.setIdAprobacion(ap.getIdAprobacion());
        dto.setIdEvento(ap.getEventoRelacionado() != null ? ap.getEventoRelacionado().getIdEvento() : null);
        dto.setNombreEvento(ap.getNombreEvento() != null ? ap.getNombreEvento() : (ap.getEventoRelacionado() != null ? ap.getEventoRelacionado().getNombre() : ""));
        dto.setTipoEvento(ap.getTipoEvento() != null ? ap.getTipoEvento() : "");
        dto.setFecha(ap.getFecha() != null ? ap.getFecha() : "");
        dto.setHoraInicio(ap.getHoraInicio() != null ? ap.getHoraInicio() : "");
        dto.setHoraFin(ap.getHoraFin() != null ? ap.getHoraFin() : "");
        if (dto.getHoraInicio() != null && dto.getHoraFin() != null && !dto.getHoraInicio().isEmpty()) {
            dto.setHorario(dto.getHoraInicio().substring(0, Math.min(5, dto.getHoraInicio().length())) + " - " +
                           dto.getHoraFin().substring(0, Math.min(5, dto.getHoraFin().length())));
        }
        dto.setEspacio(ap.getEspacio() != null ? ap.getEspacio() : "");
        dto.setIdEspacio(ap.getIdEspacio());
        dto.setOficina(ap.getOficina() != null ? ap.getOficina() : "");
        dto.setIdOrganizador(ap.getIdOrganizador());
        dto.setOrganizador(ap.getOrganizador() != null ? ap.getOrganizador() : "");
        dto.setCategoria(ap.getCategoria() != null ? ap.getCategoria() : "");
        dto.setNivelPrioridad(ap.getNivelPrioridad());
        dto.setRatingOrganizador(ap.getRatingOrganizador());
        dto.setActasEvaluadasOrganizador(ap.getActasEvaluadasOrganizador());
        dto.setTieneOportunidad(ap.isTieneOportunidad());
        dto.setTipoAprobacion(ap.getTipoAprobacion() != null ? ap.getTipoAprobacion().name() : "");
        dto.setEstado(ap.getEstadoAprobacion() != null ? ap.getEstadoAprobacion().name() : "PENDIENTE");
        dto.setFechaEmision(ap.getFechaEmision() != null ? ap.getFechaEmision().toString() : "");
        dto.setFechaRespuesta(ap.getFechaRespuesta() != null ? ap.getFechaRespuesta().toString() : null);
        dto.setIdResponsable(ap.getIdResponsable() > 0 ? ap.getIdResponsable() : null);
        dto.setResponsable(ap.getResponsable() != null ? ap.getResponsable() : "");
        dto.setMotivoRechazo(ap.getMotivoRechazo() != null ? ap.getMotivoRechazo() : "");
        dto.setObservacion(ap.getObservacion() != null ? ap.getObservacion() : (ap.getMotivoRechazo() != null ? ap.getMotivoRechazo() : ""));
        dto.setTieneConflicto(ap.isTieneConflicto());
        dto.setAforoEsperado(ap.getAforoEsperado());
        dto.setDescripcionEvento(ap.getDescripcionEvento() != null ? ap.getDescripcionEvento() : "");
        return dto;
    }

    public static List<AprobacionDTO> toDTOs(List<RegistroAprobacion> lista) {
        List<AprobacionDTO> res = new ArrayList<>();
        if (lista != null) {
            for (RegistroAprobacion ap : lista) {
                res.add(toDTO(ap));
            }
        }
        return res;
    }
}

