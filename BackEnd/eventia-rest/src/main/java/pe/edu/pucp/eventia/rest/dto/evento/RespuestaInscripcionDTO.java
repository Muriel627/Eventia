package pe.edu.pucp.eventia.rest.dto.evento;

public class RespuestaInscripcionDTO {
    private int idInscripcion;
    private String idEvento;
    private String mensajeAviso;
    private String estado;

    public RespuestaInscripcionDTO() {}

    public RespuestaInscripcionDTO(int idInscripcion, String idEvento, String mensajeAviso, String estado) {
        this.idInscripcion = idInscripcion;
        this.idEvento = idEvento;
        this.mensajeAviso = mensajeAviso;
        this.estado = estado;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public String getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(String idEvento) {
        this.idEvento = idEvento;
    }

    public String getMensajeAviso() {
        return mensajeAviso;
    }

    public void setMensajeAviso(String mensajeAviso) {
        this.mensajeAviso = mensajeAviso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}

