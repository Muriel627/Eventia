package pe.edu.pucp.eventia.model.notificacion;
import pe.edu.pucp.eventia.model.enums.EstadoNotificacion;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.time.LocalDateTime;

public class Notificacion {

    private int idNotificacion;
    private String asunto;
    private String mensaje;
    private LocalDateTime fechaEnvio;
    private EstadoNotificacion estadoNotificacion;
    private Asistente destinatario;
    private Evento eventoRelacionado;
    private String rol;   // rol para el que es el aviso (null = ASISTENTE)

    public Notificacion(String asunto, String mensaje, Asistente destinatario, Evento eventoRelacionado) {
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.destinatario = destinatario;
        this.eventoRelacionado = eventoRelacionado;
        this.estadoNotificacion = EstadoNotificacion.PENDIENTE;
    }

    public int getIdNotificacion() {
        return idNotificacion;
    }

    public Notificacion setIdNotificacion(int idNotificacion) {
        this.idNotificacion = idNotificacion;
        return this;
    }

    public String getAsunto() {
        return asunto;
    }

    public Notificacion setAsunto(String asunto) {
        this.asunto = asunto;
        return this;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Notificacion setMensaje(String mensaje) {
        this.mensaje = mensaje;
        return this;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public Notificacion setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
        return this;
    }

    public EstadoNotificacion getEstadoNotificacion() {
        return estadoNotificacion;
    }

    public Notificacion setEstadoNotificacion(EstadoNotificacion estadoNotificacion) {
        this.estadoNotificacion = estadoNotificacion;
        return this;
    }

    public Asistente getDestinatario() {
        return destinatario;
    }

    public Notificacion setDestinatario(Asistente destinatario) {
        this.destinatario = destinatario;
        return this;
    }

    public Evento getEventoRelacionado() {
        return eventoRelacionado;
    }

    public Notificacion setEventoRelacionado(Evento eventoRelacionado) {
        this.eventoRelacionado = eventoRelacionado;
        return this;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
