package pe.edu.pucp.eventia.rest.dto;

/** Cuerpo de PATCH /usuarios/{id}/estado. */
public class EstadoDTO {
    private boolean activo;

    public EstadoDTO() {
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}