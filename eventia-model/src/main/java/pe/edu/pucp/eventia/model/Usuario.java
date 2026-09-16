package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

import java.time.LocalDateTime;
import pe.edu.pucp.eventia.model.enums.TipoUsuario;

public class Usuario {
    private String idUsuario;
    private String correoPUCP;
    private String contrasenaHash;
    private String tokenSesion;
    private LocalDateTime fechaUltimaActividad;
    private TipoUsuario tipoUsuario;

    public Usuario() {}

    public Usuario(String idUsuario, String correoPUCP, String contrasenaHash, TipoUsuario tipoUsuario) {
        this.idUsuario = idUsuario;
        this.correoPUCP = correoPUCP;
        this.contrasenaHash = contrasenaHash;
        this.tipoUsuario = tipoUsuario;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCorreoPUCP() {
        return correoPUCP;
    }

    public void setCorreoPUCP(String correoPUCP) {
        this.correoPUCP = correoPUCP;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public void setContrasenaHash(String contrasenaHash) {
        this.contrasenaHash = contrasenaHash;
    }

    public String getTokenSesion() {
        return tokenSesion;
    }

    public void setTokenSesion(String tokenSesion) {
        this.tokenSesion = tokenSesion;
    }

    public LocalDateTime getFechaUltimaActividad() {
        return fechaUltimaActividad;
    }

    public void setFechaUltimaActividad(LocalDateTime fechaUltimaActividad) {
        this.fechaUltimaActividad = fechaUltimaActividad;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(TipoUsuario tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public String encriptarContrasena(String contrasenaPlano) {
        return "hash_" + contrasenaPlano;
    }

    public boolean validarContrasena(String contrasenaIngresada) {
        String hashIngresado = encriptarContrasena(contrasenaIngresada);
        return hashIngresado.equals(this.contrasenaHash);
    }

    public String generarTokenSesion() {
        return "token_" + System.currentTimeMillis();
    }

    public void actualizarToken(String nuevoToken) {
        this.tokenSesion = nuevoToken;
        this.fechaUltimaActividad = LocalDateTime.now();
    }

    public void invalidarSesion() {
        this.tokenSesion = null;
    }

    public boolean sesionExpirada() {
        if (fechaUltimaActividad == null) return true;
        return fechaUltimaActividad.plusMinutes(30).isBefore(LocalDateTime.now());
    }

    public void registrarActividad() {
        this.fechaUltimaActividad = LocalDateTime.now();
    }
}

