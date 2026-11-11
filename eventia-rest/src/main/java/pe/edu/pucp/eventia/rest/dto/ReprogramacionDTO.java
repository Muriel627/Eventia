package pe.edu.pucp.eventia.rest.dto;

/** I3 - Cuerpo de PATCH /eventos/{id}/reprogramar. Fecha "2026-11-27", horas "15:00". */
public class ReprogramacionDTO {
    public String usuario;
    public boolean porAdministrador;
    public int idEspacio;
    public String fecha;
    public String horaInicio;
    public String horaFin;
    public String motivo;

    public ReprogramacionDTO() {
    }
}
