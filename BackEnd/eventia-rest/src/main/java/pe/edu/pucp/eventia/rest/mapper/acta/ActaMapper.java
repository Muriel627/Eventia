package pe.edu.pucp.eventia.rest.mapper.acta;

import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.model.acta.EventoParaActa;
import pe.edu.pucp.eventia.model.acta.FirmaActa;
import pe.edu.pucp.eventia.model.acta.ItemActa;
import pe.edu.pucp.eventia.model.acta.NuevaActa;
import pe.edu.pucp.eventia.rest.dto.acta.ActaDTO;
import pe.edu.pucp.eventia.rest.dto.acta.EventoParaActaDTO;
import pe.edu.pucp.eventia.rest.dto.acta.FirmaActaDTO;
import pe.edu.pucp.eventia.rest.dto.acta.ItemActaDTO;
import pe.edu.pucp.eventia.rest.dto.acta.NuevaActaDTO;

import java.util.ArrayList;
import java.util.List;

public final class ActaMapper {

    private ActaMapper() {
    }

    public static ActaDTO toDTO(ActaResumen a) {
        ActaDTO dto = new ActaDTO();
        dto.setIdActa(a.idActa());
        dto.setTipoActa(a.tipoActa());
        dto.setIdEvento(a.idEvento());
        dto.setEvento(a.evento());
        dto.setFechaEvento(texto(a.fechaEvento()));
        dto.setHoraInicio(texto(a.horaInicio()));
        dto.setHoraFin(texto(a.horaFin()));
        dto.setEspacio(a.espacio());
        dto.setUbicacion(a.ubicacion());
        dto.setOrganizador(a.organizador());
        dto.setIdOrganizador(a.idOrganizador());
        dto.setEstadoEspacio(a.estadoEspacio());
        dto.setObservaciones(a.observaciones());
        dto.setFechaHoraRegistro(texto(a.fechaHoraRegistro()));
        dto.setMobiliarioCompleto(a.mobiliarioCompleto());
        dto.setObservacionesEntrega(a.observacionesEntrega());
        dto.setEstadoEquipamientoFinal(a.estadoEquipamientoFinal());
        dto.setHuboDanios(a.huboDanios());
        dto.setDetalleDanios(a.detalleDanios());
        dto.setPuntaje(a.puntaje());
        dto.setVistado(a.vistado());
        dto.setFirmaAdministrador(toDTO(a.firmaAdministrador()));
        dto.setFirmaOrganizador(toDTO(a.firmaOrganizador()));
        dto.setItems(toItemDTOs(a.items()));
        return dto;
    }

    public static List<ActaDTO> toDTOs(List<ActaResumen> actas) {
        List<ActaDTO> dtos = new ArrayList<>();
        for (ActaResumen a : actas) {
            dtos.add(toDTO(a));
        }
        return dtos;
    }

    public static EventoParaActaDTO toDTO(EventoParaActa e) {
        EventoParaActaDTO dto = new EventoParaActaDTO();
        dto.setIdEvento(e.idEvento());
        dto.setNombre(e.nombre());
        dto.setFecha(texto(e.fecha()));
        dto.setHoraInicio(texto(e.horaInicio()));
        dto.setHoraFin(texto(e.horaFin()));
        dto.setEstado(e.estado());
        dto.setEspacio(e.espacio());
        dto.setUbicacion(e.ubicacion());
        dto.setIdOficina(e.idOficina());
        dto.setOficina(e.oficina());
        dto.setOrganizador(e.organizador());
        dto.setIdOrganizador(e.idOrganizador());
        dto.setInscritos(e.inscritos());
        dto.setIdActaRecepcion(e.idActaRecepcion());
        dto.setRecepcionFirmadaOrganizador(e.recepcionFirmadaOrganizador());
        dto.setIdActaSalida(e.idActaSalida());
        return dto;
    }

    public static List<EventoParaActaDTO> toEventoDTOs(List<EventoParaActa> eventos) {
        List<EventoParaActaDTO> dtos = new ArrayList<>();
        for (EventoParaActa e : eventos) {
            dtos.add(toDTO(e));
        }
        return dtos;
    }

    public static List<ItemActaDTO> toItemDTOs(List<ItemActa> items) {
        List<ItemActaDTO> dtos = new ArrayList<>();
        for (ItemActa i : items) {
            ItemActaDTO dto = new ItemActaDTO();
            dto.setIdArticulo(i.idArticulo());
            dto.setNombreArticulo(i.nombreArticulo());
            dto.setCantidadEsperada(i.cantidadEsperada());
            dto.setCantidadVerificada(i.cantidadVerificada());
            dto.setEstado(i.estado());
            dto.setObservacion(i.observacion());
            dtos.add(dto);
        }
        return dtos;
    }

    public static NuevaActa toModelo(NuevaActaDTO dto) {
        List<ItemActa> items = new ArrayList<>();
        if (dto.getItems() != null) {
            for (ItemActaDTO i : dto.getItems()) {
                if (i == null) {
                    throw new pe.edu.pucp.eventia.bl.error.ValidacionException("La lista de items del acta contiene un elemento vacio.");
                }
                items.add(new ItemActa(i.getIdArticulo(), i.getNombreArticulo(), i.getCantidadEsperada(),
                        i.getCantidadVerificada(), i.getEstado(), i.getObservacion()));
            }
        }
        return new NuevaActa(dto.getIdEvento(), dto.getEstadoEspacio(), dto.getObservaciones(),
                Boolean.TRUE.equals(dto.getMobiliarioCompleto()), dto.getObservacionesEntrega(), dto.getEstadoEquipamientoFinal(),
                Boolean.TRUE.equals(dto.getHuboDanios()), dto.getDetalleDanios(),
                dto.getPuntaje() == null ? 0 : dto.getPuntaje(), Boolean.TRUE.equals(dto.getVistado()), items);
    }

    private static FirmaActaDTO toDTO(FirmaActa f) {
        if (f == null) {
            return null;
        }
        FirmaActaDTO dto = new FirmaActaDTO();
        dto.setFirmante(f.firmante());
        dto.setCargo(f.cargo());
        dto.setFechaHora(texto(f.fechaHora()));
        dto.setCodigoVerificacion(f.codigoVerificacion());
        dto.setObservacion(f.observacion());
        return dto;
    }

    private static String texto(Object valor) {
        return valor == null ? null : valor.toString();
    }
}
