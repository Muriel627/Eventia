package pe.edu.pucp.eventia.model.evento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Detalle de una solicitud: edicion, comprobante y seguimiento (sp_obtener_solicitud
 * + sp_listar_pasos_aprobacion). Los datos de actas son null si aun no existen.
 */
public record SolicitudDetalle(
        String idEvento,
        String nombre,
        String descripcion,
        String tipoEvento,
        String tipoModalidad,
        String estado,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        int capacidad,
        String urlTransmision,
        String motivoCancelacion,
        int idEspacio,
        String espacio,
        String ubicacion,
        int capacidadMaximaEspacio,
        int idOrganizador,
        String organizador,
        String codigoOrganizador,
        String correoOrganizador,
        LocalDateTime fechaSolicitud,
        int inscritos,
        int enConflicto,
        List<String> requisitos,
        List<PasoAprobacion> pasos,
        String idActaRecepcion,
        LocalDateTime fechaRecepcion,
        String estadoEspacioRecepcion,
        String idActaSalida,
        LocalDateTime fechaSalida,
        Integer puntaje,
        Boolean vistado,
        Boolean huboDanios,
        String detalleDanios) {
}
