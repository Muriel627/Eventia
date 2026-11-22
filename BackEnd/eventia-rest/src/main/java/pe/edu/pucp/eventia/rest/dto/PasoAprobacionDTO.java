package pe.edu.pucp.eventia.rest.dto;

/** I3 - Un paso de la linea de tiempo del seguimiento. */
public class PasoAprobacionDTO {
    public int idAprobacion;
    public String tipoAprobacion;
    public String estado;
    public String fechaEmision;
    public String fechaRespuesta;
    public String motivoRechazo;
    public String observacion;
    public String responsable;

    public PasoAprobacionDTO() {
    }
}
