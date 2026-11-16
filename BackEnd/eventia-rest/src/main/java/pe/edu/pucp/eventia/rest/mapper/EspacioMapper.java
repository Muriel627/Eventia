package pe.edu.pucp.eventia.rest.mapper;

import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.Articulo;
import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;
import pe.edu.pucp.eventia.model.espacio.ConflictoHorario;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.rest.dto.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Convierte entre el modelo y los DTO de espacios. Los datos invalidos lanzan ValidacionException (400). */
public final class EspacioMapper {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private EspacioMapper() {
    }

    // ---------- Espacio ----------
    public static EspacioDTO aDTO(Espacio e) {
        EspacioDTO dto = new EspacioDTO();
        dto.setIdEspacio(e.getIdEspacio());
        dto.setNombre(e.getNombre());
        dto.setTipoEspacio(e.getTipoEspacio() != null ? e.getTipoEspacio().name() : null);
        dto.setUbicacion(e.getUbicacion());
        dto.setCapacidadMaxima(e.getCapacidadMaxima());
        if (e.getOficinaResponsable() != null) {
            dto.setIdOficina(e.getOficinaResponsable().getIdOficina());
            dto.setNombreOficina(e.getOficinaResponsable().getNombre());
        }
        dto.setEstado(e.getEstado() != null ? e.getEstado().name() : null);
        return dto;
    }

    public static List<EspacioDTO> aDTOEspacios(List<Espacio> lista) {
        return lista.stream().map(EspacioMapper::aDTO).toList();
    }

    public static Espacio aModelo(EspacioEstadoRequestDTO dto) {
        if (dto == null) {
            throw new ValidacionException("Los datos del espacio son obligatorios");
        }
        Oficina oficina = new Oficina();
        oficina.setIdOficina(dto.getIdOficina());

        Espacio e = new Espacio();
        e.setNombre(dto.getNombre());
        e.setTipoEspacio(parsearTipoEspacio(dto.getTipoEspacio()));
        e.setUbicacion(dto.getUbicacion());
        e.setCapacidadMaxima(dto.getCapacidadMaxima());
        e.setOficinaResponsable(oficina);
        return e;
    }

    public static TipoEspacio parsearTipoEspacio(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El tipo de espacio es obligatorio");
        }
        try {
            return TipoEspacio.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ValidacionException("Tipo de espacio no valido: " + valor);
        }
    }

    /** Sirve para el estado del cuerpo y para el filtro ?estado= (null/vacio = null). */
    public static TipoEstadoRecurso parsearEstado(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return TipoEstadoRecurso.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ValidacionException("Estado no valido: " + valor);
        }
    }

    /** Variante del filtro ?tipo=: null/vacio = sin filtro. */
    public static TipoEspacio parsearTipoFiltro(String valor) {
        return (valor == null || valor.isBlank()) ? null : parsearTipoEspacio(valor);
    }

    // ---------- Inventario ----------
    public static ItemInventarioDTO aDTO(ItemInventario item) {
        ItemInventarioDTO dto = new ItemInventarioDTO();
        dto.setIdItem(item.getIdItem());
        dto.setNombre(item.getNombre());
        dto.setCantidad(item.getCantidad());
        return dto;
    }

    public static List<ItemInventarioDTO> aDTOItems(List<ItemInventario> lista) {
        return lista.stream().map(EspacioMapper::aDTO).toList();
    }

    public static ItemInventario aModelo(ItemInventarioDTO dto) {
        if (dto == null) {
            throw new ValidacionException("Los datos del item son obligatorios");
        }
        try {
            return new ItemInventario(dto.getIdItem(), dto.getNombre(), dto.getCantidad());
        } catch (IllegalArgumentException ex) {   // setCantidad lanza si es negativa
            throw new ValidacionException(ex.getMessage());
        }
    }

    // ---------- Articulo ----------
    public static ArticuloDTO aDTO(Articulo a) {
        ArticuloDTO dto = new ArticuloDTO();
        dto.setIdArticulo(a.getIdArticulo());
        dto.setNombre(a.getNombre());
        dto.setCategoria(a.getCategoria());
        dto.setEstado(a.getEstado() == null ? TipoEstado.ACTIVO.name() : a.getEstado().name());
        dto.setEspaciosQueLoUsan(a.getEspaciosQueLoUsan());
        return dto;
    }

    public static List<ArticuloDTO> aDTOArticulos(List<Articulo> lista) {
        return lista.stream().map(EspacioMapper::aDTO).toList();
    }

    public static Articulo aModelo(ArticuloDTO dto) {
        if (dto == null) {
            throw new ValidacionException("Los datos del articulo son obligatorios");
        }
        TipoEstado estado = TipoEstado.ACTIVO;
        if (dto.getEstado() != null && !dto.getEstado().isBlank()) {
            try {
                estado = TipoEstado.valueOf(dto.getEstado().trim().toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new ValidacionException("Estado del articulo no valido: use ACTIVO o INACTIVO");
            }
        }
        // La categoria y el estado tambien viajan: antes se descartaban y el articulo quedaba sin categoria.
        return new Articulo(dto.getIdArticulo(), dto.getNombre(), dto.getCategoria(), estado);
    }

    // ---------- Bloqueo de mantenimiento ----------
    public static BloqueoMantenimientoDTO aDTO(BloqueoMantenimiento b) {
        BloqueoMantenimientoDTO dto = new BloqueoMantenimientoDTO();
        dto.setIdBloqueo(b.getIdBloqueo());
        dto.setMotivo(b.getMotivo());
        dto.setFechaHoraInicio(b.getFechaHoraInicio() != null ? b.getFechaHoraInicio().toString() : null);
        dto.setFechaHoraFin(b.getFechaHoraFin() != null ? b.getFechaHoraFin().toString() : null);
        dto.setEstado(b.getEstado() != null ? b.getEstado().name() : null);
        return dto;
    }

    public static List<BloqueoMantenimientoDTO> aDTOBloqueos(List<BloqueoMantenimiento> lista) {
        return lista.stream().map(EspacioMapper::aDTO).toList();
    }

    // ---------- Conflictos (C1) ----------
    public static ConflictoHorarioDTO aDTO(ConflictoHorario c) {
        ConflictoHorarioDTO dto = new ConflictoHorarioDTO();
        dto.setIdEvento(c.idEvento());
        dto.setNombre(c.nombre());
        dto.setOrganizador(c.organizador());
        dto.setHoraInicio(c.horaInicio() != null ? c.horaInicio().format(HORA) : null);
        dto.setHoraFin(c.horaFin() != null ? c.horaFin().format(HORA) : null);
        dto.setEstado(c.estado());
        dto.setNivelPrioridad(c.nivelPrioridad());
        return dto;
    }

    public static List<ConflictoHorarioDTO> aDTOConflictos(List<ConflictoHorario> lista) {
        return lista.stream().map(EspacioMapper::aDTO).toList();
    }

    public static HorarioSugeridoDTO aDTO(LocalTime hora) {
        return new HorarioSugeridoDTO(hora.format(HORA));
    }

    // ---------- Parseo de parametros de la URL ----------
    public static LocalDate parsearFecha(String valor) {
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new ValidacionException("Fecha no valida (formato yyyy-MM-dd)");
        }
    }

    public static LocalTime parsearHora(String valor) {
        try {
            return LocalTime.parse(valor);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new ValidacionException("Hora no valida (formato HH:mm)");
        }
    }

    public static LocalDateTime parsearFechaHora(String valor) {
        try {
            return LocalDateTime.parse(valor);
        } catch (DateTimeParseException | NullPointerException ex) {
            throw new ValidacionException("Fecha y hora no validas (formato yyyy-MM-ddTHH:mm)");
        }
    }
}