package pe.edu.pucp.eventia.model;
import java.util.UUID;

public class Usuario {
    private String idUsuario;
    private String correoPucp;
    private String contrasenia;
    private String tokenSession;

    public Usuario(String idUsuario,String correoPucp,String contrasenia){
        this.idUsuario=idUsuario;
        this.correoPucp=correoPucp;
        this.contrasenia=contrasenia;
        this.tokenSession= UUID.randomUUID().toString(); //genera un cadena String aleatoria//
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public Usuario setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
        return this;
    }

    public String getCorreoPucp() {
        return correoPucp;
    }

    public Usuario setCorreoPucp(String correoPucp) {
        this.correoPucp = correoPucp;
        return this;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public Usuario setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
        return this;
    }

    public String getTokenSession() {
        return tokenSession;
    }

    public Usuario setTokenSession(String tokenSession) {
        this.tokenSession = tokenSession;
        return this;
    }
}
