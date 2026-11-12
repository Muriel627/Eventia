package pe.edu.pucp.eventia.rest.mapper;

import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.model.espacio.OficinaDetalle;
import pe.edu.pucp.eventia.rest.dto.OficinaDTO;
import pe.edu.pucp.eventia.rest.util.Parametros;

import java.util.ArrayList;
import java.util.List;

public final class OficinaMapper {

    private OficinaMapper() {
    }

    public static OficinaDTO toDTO(OficinaDetalle o) {
        OficinaDTO dto = new OficinaDTO();
        dto.setIdOficina(o.idOficina());
        dto.setNombre(o.nombre());
        dto.setTelefonoAnexo(o.telefonoAnexo());
        dto.setCorreoElectronico(o.correoElectronico());
        dto.setSitioWebUrl(o.sitioWebUrl());
        dto.setEstado(o.estado());
        dto.setIdDireccion(o.idDireccion() == null ? 0 : o.idDireccion());
        dto.setDireccion(o.direccion());
        dto.setIdAdministrador(o.idAdministrador());
        dto.setAdministrador(o.administrador());
        dto.setCantidadEspacios(o.cantidadEspacios());
        return dto;
    }

    public static List<OficinaDTO> toDTOs(List<OficinaDetalle> oficinas) {
        List<OficinaDTO> dtos = new ArrayList<>();
        for (OficinaDetalle o : oficinas) {
            dtos.add(toDTO(o));
        }
        return dtos;
    }

    /** Solo los datos propios de la oficina: direccion y administrador van aparte. */
    public static Oficina toModelo(OficinaDTO dto, TipoEstado estadoPorDefecto) {
        Oficina o = new Oficina();
        o.setIdOficina(dto.getIdOficina());
        o.setNombre(dto.getNombre());
        o.setTelefonoAnexo(dto.getTelefonoAnexo());
        o.setCorreoElectronico(dto.getCorreoElectronico());
        o.setSitioWebUrl(dto.getSitioWebUrl());
        o.setTipoEstado(Parametros.estado(dto.getEstado(), estadoPorDefecto));
        return o;
    }
}