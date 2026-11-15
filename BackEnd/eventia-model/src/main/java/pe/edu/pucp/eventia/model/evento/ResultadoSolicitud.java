package pe.edu.pucp.eventia.model.evento;

/**
 * Respuesta de sp_registrar_solicitud.
 * tipoAprobacion: primer paso del flujo (AUTORIDAD o ADMINISTRADOR_ESPACIO).
 * idResponsable: administrador que debe responder (0 si el paso es de la autoridad).
 * enConflicto: cuantas reservas vigentes se cruzan con el horario pedido.
 */
public record ResultadoSolicitud(String idEvento, String tipoAprobacion, int idResponsable, int enConflicto) {
}
