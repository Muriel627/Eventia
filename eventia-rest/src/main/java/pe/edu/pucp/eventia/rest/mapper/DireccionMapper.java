package pe.edu.pucp.eventia.rest.mapper;

import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.rest.dto.DireccionDTO;

public final class DireccionMapper {

    private DireccionMapper() {
    }

    public static DireccionDTO toDTO(Direccion d, int cantidadOficinas) {
        DireccionDTO dto = new DireccionDTO();
        dto.setIdDireccion(d.getIdDireccion());
        dto.setNombre(d.getNombre());
        dto.setEstado(d.getTipoEstado() == null ? TipoEstado.ACTIVO.name() : d.getTipoEstado().name());
        dto.setCantidadOficinas(cantidadOficinas);
        return dto;
    }

    public static Direccion toModelo(DireccionDTO dto) {
        Direccion d = new Direccion();
        d.setIdDireccion(dto.getIdDireccion());
        d.setNombre(dto.getNombre());
        d.setTipoEstado("INACTIVO".equals(dto.getEstado()) ? TipoEstado.INACTIVO : TipoEstado.ACTIVO);
        return d;
    }
}