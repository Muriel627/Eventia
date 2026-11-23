package pe.edu.pucp.eventia.rest.mapper.evento;

import pe.edu.pucp.eventia.model.evento.Encuesta;
import pe.edu.pucp.eventia.model.evento.InscripcionResumen;
import pe.edu.pucp.eventia.rest.dto.evento.EncuestaDTO;
import pe.edu.pucp.eventia.rest.dto.evento.InscripcionDTO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class InscripcionMapper {

    private InscripcionMapper() {}

    public static InscripcionDTO toDTO(InscripcionResumen item) {
        if (item == null) return null;
        InscripcionDTO dto = new InscripcionDTO();
        dto.setIdInscripcion(item.getIdInscripcion());
        dto.setIdEvento(item.getIdEvento());
        dto.setNombreEvento(item.getNombreEvento());
        dto.setDescripcionEvento(item.getDescripcionEvento());
        dto.setTipoEvento(item.getTipoEvento());
        dto.setTipoModalidad(item.getTipoModalidad());
        if (item.getFecha() != null) dto.setFecha(item.getFecha().toString());
        if (item.getHoraInicio() != null) dto.setHoraInicio(item.getHoraInicio().toString());
        if (item.getHoraFin() != null) dto.setHoraFin(item.getHoraFin().toString());
        dto.setEspacio(item.getEspacio());
        dto.setUbicacion(item.getUbicacion());
        dto.setOrganizador(item.getOrganizador());
        if (item.getFechaInscripcion() != null) dto.setFechaInscripcion(item.getFechaInscripcion().toString());
        dto.setEstado(item.getEstado());
        dto.setAsistioAlEvento(item.isAsistioAlEvento());
        dto.setEstadoEncuesta(item.getEstadoEncuesta());
        dto.setIdEncuesta(item.getIdEncuesta());
        if (item.getFechaEncuesta() != null) dto.setFechaEncuesta(item.getFechaEncuesta().toString());
        return dto;
    }

    public static List<InscripcionDTO> toDTOList(List<InscripcionResumen> lista) {
        List<InscripcionDTO> dtos = new ArrayList<>();
        if (lista != null) {
            for (InscripcionResumen item : lista) {
                dtos.add(toDTO(item));
            }
        }
        return dtos;
    }

    public static Encuesta toModel(EncuestaDTO dto) {
        if (dto == null) return null;
        Encuesta enc = new Encuesta(
                dto.getIdInscripcion(),
                dto.getPuntajeContenido(),
                dto.getPuntajePonentes(),
                dto.getPuntajeOrganizacion(),
                dto.getPuntajeEspacio(),
                dto.getComentario()
        );
        enc.setIdEncuesta(dto.getIdEncuesta());
        return enc;
    }
}

