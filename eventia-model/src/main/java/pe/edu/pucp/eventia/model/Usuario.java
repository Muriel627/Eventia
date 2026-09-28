package pe.edu.pucp.eventia.model;

import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.time.LocalDateTime;
import java.util.UUID;

public class Usuario {
    private int idUsuario;
    private String correoPUCP;
    private String contrasena;
    private String tokenSesion;
    private LocalDateTime fechaExpiracionSesion;
    private Asistente asistente;

    public int getIdUsuario() {
        return idUsuario;
    }

    public Usuario setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
        return this;
    }

    public String getCorreoPUCP() {
        return correoPUCP;
    }

    public Usuario setCorreoPUCP(String correoPUCP) {
        this.correoPUCP = correoPUCP;
        return this;
    }

    public Usuario setContrasena(String contrasena) {
        this.contrasena = contrasena; // pendiente: aplicar hash antes de guardar
        return this;
    }

    public boolean validarContrasena(String contrasenaIngresada) {
        return this.contrasena != null && this.contrasena.equals(contrasenaIngresada);
    }

    public String getTokenSesion() {
        return tokenSesion;
    }

    public String generarTokenSesion() {
        return UUID.randomUUID().toString();
    }

    public void actualizarToken(String nuevoToken) {
        this.tokenSesion = nuevoToken;
        this.fechaExpiracionSesion = (nuevoToken != null) ? LocalDateTime.now().plusHours(2) : null;
    }

    public void invalidarSesion() {
        this.tokenSesion = null;
        this.fechaExpiracionSesion = null;
    }

    public boolean sesionExpirada() {
        if (tokenSesion == null || fechaExpiracionSesion == null) {
            return true;
        }
        return LocalDateTime.now().isAfter(fechaExpiracionSesion);
    }

    public Asistente getAsistente() {
        return asistente;
    }

    public Usuario setAsistente(Asistente asistente) {
        this.asistente = asistente;
        return this;
    }

    public CategoriaUsuario getCategoriaUsuario() {
        return (asistente != null) ? asistente.getCategoriaUsuario() : null;
    }
}
