package pe.edu.pucp.eventia.rest.dto.evento;

public class RespuestaSolicitudDTO {
    public String idEvento;
    public String estado = "PENDIENTE";
    public String tipoAprobacion;
    public int enConflicto;
    public String mensaje;

    public RespuestaSolicitudDTO() {
    }
}
