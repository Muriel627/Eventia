package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

import java.time.LocalDateTime;

public class RegistroAuditoria {
    private int idRegistro;
    private Usuario usuario;
    private String accionRealizada;
    private String entidadAfectada;
    private int idEntidadAfectada;
    private String estadoAnterior;
    private String estadoNuevo;
    private String motivo;
    private LocalDateTime fechaHora;

    public RegistroAuditoria(int idRegistro, Usuario usuario, String accionRealizada, String entidadAfectada,
                             int idEntidadAfectada, String estadoAnterior, String estadoNuevo, String motivo,
                             LocalDateTime fechaHora) {
        this.idRegistro = idRegistro;
        this.usuario = usuario;
        this.accionRealizada = accionRealizada;
        this.entidadAfectada = entidadAfectada;
        this.idEntidadAfectada = idEntidadAfectada;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.motivo = motivo;
        this.fechaHora = fechaHora;
    }

    public int getIdRegistro() { return idRegistro; }
    public void setIdRegistro(int idRegistro) { this.idRegistro = idRegistro; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getAccionRealizada() { return accionRealizada; }
    public void setAccionRealizada(String accionRealizada) { this.accionRealizada = accionRealizada; }

    public String getEntidadAfectada() { return entidadAfectada; }
    public void setEntidadAfectada(String entidadAfectada) { this.entidadAfectada = entidadAfectada; }

    public int getIdEntidadAfectada() { return idEntidadAfectada; }
    public void setIdEntidadAfectada(int idEntidadAfectada) { this.idEntidadAfectada = idEntidadAfectada; }

    public String getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(String estadoAnterior) { this.estadoAnterior = estadoAnterior; }

    public String getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(String estadoNuevo) { this.estadoNuevo = estadoNuevo; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public void generarRegistro() {
        // Logica para generar registro
    }

    public String obtenerDetalle() {
        return "Accion: " + accionRealizada + " en " + entidadAfectada + " por " + (usuario != null ? usuario.getIdUsuario() : "Desconocido");
    }
}

