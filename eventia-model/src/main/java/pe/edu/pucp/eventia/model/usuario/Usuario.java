package pe.edu.pucp.eventia.model.usuario;

import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;

import java.time.LocalDateTime;

/**
 * Cuenta de acceso de un Asistente (RF-01).
 * El login lo hace la PUCP: Eventia NUNCA guarda la contrasena.
 * Solo se guarda la sesion: el token que entrega la PUCP (en la BD como hash) y cuando vence.
 */
public class Usuario {
    private int idUsuario;
    private String correoPUCP;
    /** Tras iniciar sesion: el token para el cliente. Si viene de la BD: su hash SHA-256. */
    private String tokenSesion;
    private LocalDateTime fechaExpiracionSesion;
    private LocalDateTime fechaUltimoAcceso;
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

    public String getTokenSesion() {
        return tokenSesion;
    }

    public Usuario setTokenSesion(String tokenSesion) {
        this.tokenSesion = tokenSesion;
        return this;
    }

    public LocalDateTime getFechaExpiracionSesion() {
        return fechaExpiracionSesion;
    }

    public Usuario setFechaExpiracionSesion(LocalDateTime fechaExpiracionSesion) {
        this.fechaExpiracionSesion = fechaExpiracionSesion;
        return this;
    }

    public LocalDateTime getFechaUltimoAcceso() {
        return fechaUltimoAcceso;
    }

    public Usuario setFechaUltimoAcceso(LocalDateTime fechaUltimoAcceso) {
        this.fechaUltimoAcceso = fechaUltimoAcceso;
        return this;
    }

    public Asistente getAsistente() {
        return asistente;
    }

    public Usuario setAsistente(Asistente asistente) {
        this.asistente = asistente;
        return this;
    }

    /** Guarda la sesion entregada por la PUCP. */
    public void actualizarSesion(String token, LocalDateTime expiracion) {
        this.tokenSesion = token;
        this.fechaExpiracionSesion = expiracion;
        this.fechaUltimoAcceso = LocalDateTime.now();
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

    public CategoriaUsuario getCategoriaUsuario() {
        return (asistente != null) ? asistente.getCategoriaUsuario() : null;
    }
}