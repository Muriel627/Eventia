package pe.edu.pucp.eventia.rest.mapper.usuario;

import pe.edu.pucp.eventia.model.usuario.HistorialOrganizador;
import pe.edu.pucp.eventia.rest.dto.usuario.HistorialOrganizadorDTO;

public final class HistorialOrganizadorMapper {

    private HistorialOrganizadorMapper() {}

    public static HistorialOrganizadorDTO toDTO(HistorialOrganizador h) {
        if (h == null) return null;
        HistorialOrganizadorDTO dto = new HistorialOrganizadorDTO();
        dto.setIdOrganizador(h.getIdOrganizador());
        dto.setNombre(h.getNombre());
        dto.setCargo(h.getCargo());
        dto.setCorreo(h.getCorreo());
        dto.setDescripcion(h.getDescripcion());
        dto.setCategoria(h.getCategoria());
        dto.setNivelPrioridad(h.getNivelPrioridad());
        dto.setTieneOportunidad(h.isTieneOportunidad());
        dto.setEventosOrganizados(h.getEventosOrganizados());
        dto.setEventosTerminados(h.getEventosTerminados());
        dto.setActasEvaluadas(h.getActasEvaluadas());
        dto.setIncidentesRegistrados(h.getIncidentesRegistrados());
        dto.setRatingTotal(h.getRatingTotal());

        if (h.getEventos() != null) {
            for (HistorialOrganizador.EventoHistorial ev : h.getEventos()) {
                HistorialOrganizadorDTO.EventoHistorialDTO ed = new HistorialOrganizadorDTO.EventoHistorialDTO();
                ed.setIdEvento(ev.getIdEvento());
                ed.setNombreEvento(ev.getNombreEvento());
                ed.setTipoEvento(ev.getTipoEvento());
                ed.setTipoModalidad(ev.getTipoModalidad());
                ed.setEstado(ev.getEstado());
                ed.setFecha(ev.getFecha());
                ed.setHoraInicio(ev.getHoraInicio());
                ed.setHoraFin(ev.getHoraFin());
                if (ev.getHoraInicio() != null && ev.getHoraFin() != null) {
                    ed.setHorario(ev.getHoraInicio().substring(0, Math.min(5, ev.getHoraInicio().length())) + " - " +
                                  ev.getHoraFin().substring(0, Math.min(5, ev.getHoraFin().length())));
                }
                ed.setEspacio(ev.getEspacio());
                ed.setIdActa(ev.getIdActa());
                ed.setPuntaje(ev.getPuntaje());
                ed.setHuboDanios(ev.isHuboDanios());
                ed.setDetalleDanios(ev.getDetalleDanios());
                ed.setEstadoEquipamientoFinal(ev.getEstadoEquipamientoFinal());
                ed.setComentarios(ev.getComentarios());
                dto.getEventos().add(ed);
            }
        }
        return dto;
    }
}

