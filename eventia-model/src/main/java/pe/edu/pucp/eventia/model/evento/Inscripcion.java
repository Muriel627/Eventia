package pe.edu.pucp.eventia.model.evento;

import pe.edu.pucp.eventia.model.enums.TipoEstadoInscripcion;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.util.Date;

public class Inscripcion {
    private static int contador=1;
    private int idInscripcion;
    private Date fechaInscripcion;
    private TipoEstadoInscripcion estadoInscripcion;
    private Asistente asistente;
    private Evento evento;
    private boolean asistioAlEvento;
    
    public Inscripcion(Date fechaInscripcion,Asistente asistente,Evento evento){
        this.idInscripcion=contador;
        this.fechaInscripcion=fechaInscripcion;
        this.estadoInscripcion = TipoEstadoInscripcion.PENDIENTE;
        this.asistente = asistente;
        this.evento=evento;
        this.asistioAlEvento = false;
        contador++;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public Inscripcion setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
        return this;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public Inscripcion setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
        return this;
    }

    public TipoEstadoInscripcion getEstadoInscripcion() {
        return estadoInscripcion;
    }

    public Inscripcion setEstadoInscripcion(TipoEstadoInscripcion estadoInscripcion) {
        this.estadoInscripcion = estadoInscripcion;
        return this;
    }

    public Asistente getAsistente() {
        return asistente;
    }

    public Inscripcion setAsistente(Asistente asistente) {
        this.asistente = asistente;
        return this;
    }

    public Evento getEvento() {
        return evento;
    }

    public Inscripcion setEvento(Evento evento) {
        this.evento = evento;
        return this;
    }

    public boolean isAsistioAlEvento() {
        return asistioAlEvento;
    }

    public Inscripcion setAsistioAlEvento(boolean asistioAlEvento) {
        this.asistioAlEvento = asistioAlEvento;
        return this;
    }

    // Método para marcar la asistencia en el evento
    public void registrarAsistenciaEfectiva() {
        this.asistioAlEvento = true;
    }
}

