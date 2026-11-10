package pe.edu.pucp.eventia.model.evento;

import java.time.LocalDateTime;

public class Encuesta {
    private int idEncuesta;
    private int idInscripcion;
    private int puntajeContenido;
    private int puntajePonentes;
    private int puntajeOrganizacion;
    private int puntajeEspacio;
    private String comentario;
    private LocalDateTime fechaRegistro;

    public Encuesta() {}

    public Encuesta(int idInscripcion, int puntajeContenido, int puntajePonentes,
                    int puntajeOrganizacion, int puntajeEspacio, String comentario) {
        this.idInscripcion = idInscripcion;
        this.puntajeContenido = puntajeContenido;
        this.puntajePonentes = puntajePonentes;
        this.puntajeOrganizacion = puntajeOrganizacion;
        this.puntajeEspacio = puntajeEspacio;
        this.comentario = comentario;
        this.fechaRegistro = LocalDateTime.now();
    }

    public int getIdEncuesta() {
        return idEncuesta;
    }

    public void setIdEncuesta(int idEncuesta) {
        this.idEncuesta = idEncuesta;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public int getPuntajeContenido() {
        return puntajeContenido;
    }

    public void setPuntajeContenido(int puntajeContenido) {
        this.puntajeContenido = puntajeContenido;
    }

    public int getPuntajePonentes() {
        return puntajePonentes;
    }

    public void setPuntajePonentes(int puntajePonentes) {
        this.puntajePonentes = puntajePonentes;
    }

    public int getPuntajeOrganizacion() {
        return puntajeOrganizacion;
    }

    public void setPuntajeOrganizacion(int puntajeOrganizacion) {
        this.puntajeOrganizacion = puntajeOrganizacion;
    }

    public int getPuntajeEspacio() {
        return puntajeEspacio;
    }

    public void setPuntajeEspacio(int puntajeEspacio) {
        this.puntajeEspacio = puntajeEspacio;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}

