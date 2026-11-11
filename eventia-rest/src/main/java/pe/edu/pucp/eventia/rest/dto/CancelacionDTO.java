package pe.edu.pucp.eventia.rest.dto;

/**
 * I3 - Cuerpo de PATCH /eventos/{id}/cancelar.
 * porAdministrador = true aplica la regla de 48 h.
 */
public class CancelacionDTO {
    public String usuario;
    public boolean porAdministrador;
    public String motivo;

    public CancelacionDTO() {
    }
}
