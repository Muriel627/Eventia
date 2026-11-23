package pe.edu.pucp.eventia.rest.dto.evento;

public class BusquedaIaRequestDTO {
    private String consulta;
    private String usuario;

    public BusquedaIaRequestDTO() {}

    public BusquedaIaRequestDTO(String consulta, String usuario) {
        this.consulta = consulta;
        this.usuario = usuario;
    }

    public String getConsulta() {
        return consulta;
    }

    public void setConsulta(String consulta) {
        this.consulta = consulta;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }
}

