package pe.edu.pucp.eventia.rest.dto.evento;

public class InscripcionRegistroDTO {
    private String idEvento;
    private String usuario;

    public InscripcionRegistroDTO() {}

    public InscripcionRegistroDTO(String idEvento, String usuario) {
        this.idEvento = idEvento;
        this.usuario = usuario;
    }

    public String getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(String idEvento) {
        this.idEvento = idEvento;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
}

