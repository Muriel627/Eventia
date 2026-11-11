package pe.edu.pucp.eventia.rest.dto;

/** I3 - Respuesta de POST /solicitudes (201). */
public class RespuestaSolicitudDTO {
    public String idEvento;
    public String estado = "PENDIENTE";
    /** Primer paso: AUTORIDAD (nivel 4) o ADMINISTRADOR_ESPACIO (nivel 1 a 3). */
    public String tipoAprobacion;
    /** Cuantas reservas vigentes se cruzan con el horario pedido. */
    public int enConflicto;
    public String mensaje;

    public RespuestaSolicitudDTO() {
    }
}
