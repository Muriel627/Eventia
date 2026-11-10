package pe.edu.pucp.eventia.model.evento;

public class ResultadoInscripcion {
    private int idInscripcion;
    private String idEvento;
    private String mensajeAviso;

    public ResultadoInscripcion() {}

    public ResultadoInscripcion(int idInscripcion, String idEvento, String mensajeAviso) {
        this.idInscripcion = idInscripcion;
        this.idEvento = idEvento;
        this.mensajeAviso = mensajeAviso;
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
}

