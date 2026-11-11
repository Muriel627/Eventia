package pe.edu.pucp.eventia.rest.dto;

/** Cuerpo de un PATCH que cambia el estado del espacio. */
public class EstadoRequestDTO {
    private String estado;

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}