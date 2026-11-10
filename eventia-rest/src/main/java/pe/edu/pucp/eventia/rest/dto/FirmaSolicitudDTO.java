package pe.edu.pucp.eventia.rest.dto;

/** Cuerpo de POST /actas/{id}/firmas: quien firma y su observacion opcional. */
public class FirmaSolicitudDTO {
    private String usuario;
    private String observacion;

    public FirmaSolicitudDTO() {
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
