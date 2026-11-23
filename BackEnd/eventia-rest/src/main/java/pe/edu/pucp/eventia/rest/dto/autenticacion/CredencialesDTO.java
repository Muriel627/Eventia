package pe.edu.pucp.eventia.rest.dto.autenticacion;


public class CredencialesDTO {
    private String identificador;
    private String contrasena;

    public CredencialesDTO() {
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}