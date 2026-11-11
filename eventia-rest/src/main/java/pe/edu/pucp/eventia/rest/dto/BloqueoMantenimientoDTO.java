package pe.edu.pucp.eventia.rest.dto;

/** Bloqueo por mantenimiento. Fechas ISO: 2026-11-20T08:00 */
public class BloqueoMantenimientoDTO {
    private int idBloqueo;
    private String motivo;
    private String fechaHoraInicio;
    private String fechaHoraFin;
    private String estado;

    public int getIdBloqueo() { return idBloqueo; }
    public void setIdBloqueo(int idBloqueo) { this.idBloqueo = idBloqueo; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getFechaHoraInicio() { return fechaHoraInicio; }
    public void setFechaHoraInicio(String fechaHoraInicio) { this.fechaHoraInicio = fechaHoraInicio; }
    public String getFechaHoraFin() { return fechaHoraFin; }
    public void setFechaHoraFin(String fechaHoraFin) { this.fechaHoraFin = fechaHoraFin; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
