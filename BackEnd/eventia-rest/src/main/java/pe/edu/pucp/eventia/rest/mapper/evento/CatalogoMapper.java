package pe.edu.pucp.eventia.rest.mapper.evento;

import pe.edu.pucp.eventia.model.evento.CatalogoEvento;
import pe.edu.pucp.eventia.rest.dto.evento.CatalogoEventoDTO;

import java.util.ArrayList;
import java.util.List;

public final class CatalogoMapper {

    private CatalogoMapper() {}

    public static CatalogoEventoDTO toDTO(CatalogoEvento ev) {
        if (ev == null) return null;
        CatalogoEventoDTO dto = new CatalogoEventoDTO();
        dto.setIdEvento(ev.getIdEvento());
        dto.setNombre(ev.getNombre());
        dto.setDescripcion(ev.getDescripcion());
        dto.setTipoEvento(ev.getTipoEvento());
        dto.setTipoModalidad(ev.getTipoModalidad());
        dto.setEstado(ev.getEstado());
        if (ev.getFecha() != null) dto.setFecha(ev.getFecha().toString());
        if (ev.getHoraInicio() != null) dto.setHoraInicio(ev.getHoraInicio().toString());
        if (ev.getHoraFin() != null) dto.setHoraFin(ev.getHoraFin().toString());
        dto.setIdEspacio(ev.getIdEspacio());
        dto.setEspacio(ev.getEspacio());
        dto.setUbicacion(ev.getUbicacion());
        dto.setIdOrganizador(ev.getIdOrganizador());
        dto.setOrganizador(ev.getOrganizador());
        dto.setFacultad(ev.getFacultad());
        dto.setCapacidad(ev.getCapacidad());
        dto.setCantidadInscritos(ev.getCantidadInscritos());
        dto.setVacantesDisponibles(ev.getVacantesDisponibles());
        return dto;
    }

    public static List<CatalogoEventoDTO> toDTOList(List<CatalogoEvento> lista) {
        List<CatalogoEventoDTO> dtos = new ArrayList<>();
        if (lista != null) {
            for (CatalogoEvento ev : lista) {
                dtos.add(toDTO(ev));
            }
        }
        return dtos;
    }
}

