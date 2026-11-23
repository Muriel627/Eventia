package pe.edu.pucp.eventia.rest.dto.evento;

public class EncuestaDTO {
    private int idEncuesta;
    private int idInscripcion;
    private String usuario;
    private int puntajeContenido;
    private int puntajePonentes;
    private int puntajeOrganizacion;
    private int puntajeEspacio;
    private String comentario;
    private String fechaRegistro;

    public EncuestaDTO() {}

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

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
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

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}

