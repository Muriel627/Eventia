package pe.edu.pucp.eventia.rest.mapper;

import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.model.enums.TipoEvento;
import pe.edu.pucp.eventia.model.enums.TipoModalidad;
import pe.edu.pucp.eventia.model.evento.EspacioReservable;
import pe.edu.pucp.eventia.model.evento.PasoAprobacion;
import pe.edu.pucp.eventia.model.evento.Ponente;
import pe.edu.pucp.eventia.model.evento.ResultadoSolicitud;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;
import pe.edu.pucp.eventia.model.evento.SolicitudReserva;
import pe.edu.pucp.eventia.model.evento.SolicitudResumen;
import pe.edu.pucp.eventia.rest.dto.EspacioReservableDTO;
import pe.edu.pucp.eventia.rest.dto.PasoAprobacionDTO;
import pe.edu.pucp.eventia.rest.dto.PonenteDTO;
import pe.edu.pucp.eventia.rest.dto.RespuestaSolicitudDTO;
import pe.edu.pucp.eventia.rest.dto.SeguimientoDTO;
import pe.edu.pucp.eventia.rest.dto.SolicitudDTO;
import pe.edu.pucp.eventia.rest.dto.SolicitudResumenDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/** I3 - Conversion entre los DTO de la API y el modelo (solicitudes, eventos y ponentes). */
public final class SolicitudMapper {

    private SolicitudMapper() {
    }

    // ---------------- entrada ----------------

    public static SolicitudReserva toModel(SolicitudDTO dto, String idEvento) throws ValidacionException {
        if (dto == null) throw new ValidacionException("Los datos de la solicitud son requeridos.");
        return new SolicitudReserva(
                idEvento,
                dto.organizador,
                dto.idEspacio,
                fecha(dto.fecha, "fecha"),
                hora(dto.horaInicio, "horaInicio"),
                hora(dto.horaFin, "horaFin"),
                dto.capacidad,
                dto.nombre,
                dto.descripcion,
                enumValor(TipoEvento.class, dto.tipoEvento, "tipoEvento"),
                enumValor(TipoModalidad.class, dto.modalidad, "modalidad"),
                dto.urlTransmision,
                dto.requisitos == null ? List.of() : dto.requisitos,
                dto.justificacionConflicto);
    }

    public static Ponente toModel(PonenteDTO dto, String idEvento, int idPonente) throws ValidacionException {
        if (dto == null) throw new ValidacionException("Los datos del ponente son requeridos.");
        byte[] foto = null;
        if (dto.fotoBase64 != null && !dto.fotoBase64.isBlank()) {
            String base64 = dto.fotoBase64.trim();
            int coma = base64.indexOf(',');                     // admite "data:image/png;base64,...."
            if (base64.startsWith("data:") && coma > 0) base64 = base64.substring(coma + 1);
            try {
                foto = Base64.getDecoder().decode(base64);
            } catch (IllegalArgumentException ex) {
                throw new ValidacionException("La foto no tiene un formato Base64 válido.");
            }
        }
        return new Ponente(idPonente, idEvento, dto.nombre, dto.afiliacion, dto.biografia, foto,
                foto == null ? null : dto.fotoTipo);
    }

    public static LocalDate fecha(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.isBlank()) throw new ValidacionException("El campo '" + campo + "' es requerido (aaaa-mm-dd).");
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidacionException("El campo '" + campo + "' debe tener el formato aaaa-mm-dd.");
        }
    }

    public static LocalTime hora(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.isBlank()) throw new ValidacionException("El campo '" + campo + "' es requerido (hh:mm).");
        try {
            return LocalTime.parse(texto.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidacionException("El campo '" + campo + "' debe tener el formato hh:mm.");
        }
    }

    private static <E extends Enum<E>> E enumValor(Class<E> tipo, String texto, String campo) throws ValidacionException {
        if (texto == null || texto.isBlank()) throw new ValidacionException("El campo '" + campo + "' es requerido.");
        try {
            return Enum.valueOf(tipo, texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ValidacionException("El valor '" + texto + "' no es válido para '" + campo + "'.");
        }
    }

    // ---------------- salida ----------------

    public static RespuestaSolicitudDTO toDTO(ResultadoSolicitud r) {
        RespuestaSolicitudDTO dto = new RespuestaSolicitudDTO();
        dto.idEvento = r.idEvento();
        dto.tipoAprobacion = r.tipoAprobacion();
        dto.enConflicto = r.enConflicto();
        dto.mensaje = "Solicitud " + r.idEvento() + " registrada. "
                + ("AUTORIDAD".equals(r.tipoAprobacion())
                   ? "Pasa primero por el visto bueno de la autoridad."
                   : "Pasa directamente a la aprobación del administrador del espacio.");
        return dto;
    }

    public static SolicitudResumenDTO toDTO(SolicitudResumen s) {
        SolicitudResumenDTO dto = new SolicitudResumenDTO();
        dto.idEvento = s.idEvento();
        dto.nombre = s.nombre();
        dto.tipoEvento = s.tipoEvento();
        dto.tipoModalidad = s.tipoModalidad();
        dto.estado = s.estado();
        dto.fecha = texto(s.fecha());
        dto.horaInicio = texto(s.horaInicio());
        dto.horaFin = texto(s.horaFin());
        dto.capacidad = s.capacidad();
        dto.idEspacio = s.idEspacio();
        dto.espacio = s.espacio();
        dto.ubicacion = s.ubicacion();
        dto.fechaSolicitud = texto(s.fechaSolicitud());
        dto.inscritos = s.inscritos();
        dto.enConflicto = s.enConflicto();
        return dto;
    }

    public static List<SolicitudResumenDTO> toResumenDTOs(List<SolicitudResumen> lista) {
        List<SolicitudResumenDTO> dtos = new ArrayList<>();
        for (SolicitudResumen s : lista) dtos.add(toDTO(s));
        return dtos;
    }

    public static SeguimientoDTO toDTO(SolicitudDetalle d) {
        SeguimientoDTO dto = new SeguimientoDTO();
        dto.idEvento = d.idEvento();
        dto.nombre = d.nombre();
        dto.descripcion = d.descripcion();
        dto.tipoEvento = d.tipoEvento();
        dto.tipoModalidad = d.tipoModalidad();
        dto.estado = d.estado();
        dto.fecha = texto(d.fecha());
        dto.horaInicio = texto(d.horaInicio());
        dto.horaFin = texto(d.horaFin());
        dto.capacidad = d.capacidad();
        dto.urlTransmision = d.urlTransmision();
        dto.motivoCancelacion = d.motivoCancelacion();
        dto.idEspacio = d.idEspacio();
        dto.espacio = d.espacio();
        dto.ubicacion = d.ubicacion();
        dto.capacidadMaximaEspacio = d.capacidadMaximaEspacio();
        dto.idOrganizador = d.idOrganizador();
        dto.organizador = d.organizador();
        dto.codigoOrganizador = d.codigoOrganizador();
        dto.correoOrganizador = d.correoOrganizador();
        dto.fechaSolicitud = texto(d.fechaSolicitud());
        dto.inscritos = d.inscritos();
        dto.enConflicto = d.enConflicto();
        dto.requisitos = new ArrayList<>(d.requisitos());
        for (PasoAprobacion p : d.pasos()) {
            PasoAprobacionDTO paso = new PasoAprobacionDTO();
            paso.idAprobacion = p.idAprobacion();
            paso.tipoAprobacion = p.tipoAprobacion();
            paso.estado = p.estado();
            paso.fechaEmision = texto(p.fechaEmision());
            paso.fechaRespuesta = texto(p.fechaRespuesta());
            paso.motivoRechazo = p.motivoRechazo();
            paso.responsable = p.responsable();
            dto.pasos.add(paso);
        }
        dto.idActaRecepcion = d.idActaRecepcion();
        dto.fechaRecepcion = texto(d.fechaRecepcion());
        dto.estadoEspacioRecepcion = d.estadoEspacioRecepcion();
        dto.idActaSalida = d.idActaSalida();
        dto.fechaSalida = texto(d.fechaSalida());
        dto.puntaje = d.puntaje();
        dto.vistado = d.vistado();
        dto.huboDanios = d.huboDanios();
        dto.detalleDanios = d.detalleDanios();
        return dto;
    }

    public static List<EspacioReservableDTO> toEspacioDTOs(List<EspacioReservable> lista) {
        List<EspacioReservableDTO> dtos = new ArrayList<>();
        for (EspacioReservable e : lista) {
            EspacioReservableDTO dto = new EspacioReservableDTO();
            dto.idEspacio = e.idEspacio();
            dto.nombre = e.nombre();
            dto.tipoEspacio = e.tipoEspacio();
            dto.ubicacion = e.ubicacion();
            dto.capacidadMaxima = e.capacidadMaxima();
            dto.estado = e.estado();
            dto.oficina = e.oficina();
            dto.enMantenimiento = e.enMantenimiento();
            dto.inventario = new ArrayList<>(e.inventario());
            dtos.add(dto);
        }
        return dtos;
    }

    public static PonenteDTO toDTO(Ponente p) {
        PonenteDTO dto = new PonenteDTO();
        dto.idPonente = p.idPonente();
        dto.idEvento = p.idEvento();
        dto.nombre = p.nombre();
        dto.afiliacion = p.afiliacion();
        dto.biografia = p.biografia();
        dto.fotoBase64 = p.foto() == null ? null : Base64.getEncoder().encodeToString(p.foto());
        dto.fotoTipo = p.fotoTipo();
        return dto;
    }

    public static List<PonenteDTO> toPonenteDTOs(List<Ponente> lista) {
        List<PonenteDTO> dtos = new ArrayList<>();
        for (Ponente p : lista) dtos.add(toDTO(p));
        return dtos;
    }

    private static String texto(LocalDate f) {
        return f == null ? null : f.toString();
    }

    private static String texto(LocalTime h) {
        return h == null ? null : h.toString();          // "15:00"
    }

    private static String texto(LocalDateTime f) {
        return f == null ? null : f.withNano(0).toString();
    }
}
