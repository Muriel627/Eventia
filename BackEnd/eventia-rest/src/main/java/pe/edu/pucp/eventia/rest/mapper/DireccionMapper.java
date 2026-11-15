package pe.edu.pucp.eventia.rest.mapper;

import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.rest.dto.DireccionDTO;
import pe.edu.pucp.eventia.rest.util.Parametros;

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

    /** estadoPorDefecto: el que se usa si el cuerpo no trae 'estado' (ACTIVO al crear, el actual al editar). */
    public static Direccion toModelo(DireccionDTO dto, TipoEstado estadoPorDefecto) {
        Direccion d = new Direccion();
        d.setIdDireccion(dto.getIdDireccion());
        d.setNombre(dto.getNombre());
        d.setTipoEstado(Parametros.estado(dto.getEstado(), estadoPorDefecto));
        return d;
    }
}