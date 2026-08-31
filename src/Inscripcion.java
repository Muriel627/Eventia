import java.time.LocalDate;

public class Inscripcion {
    private static int contador=1;
    private int idInscripcion;
    private LocalDate fechaInscripcion;
    private EstadoInscripcion estadoInscripcion;
    private Usuario usuario;
    public Inscripcion(LocalDate fechaInscripcion,Usuario usuario){
        this.idInscripcion=contador;
        this.fechaInscripcion=fechaInscripcion;
        this.estadoInscripcion=EstadoInscripcion.EN_ESPERA;
        this.usuario=usuario;
        contador++;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public Inscripcion setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
        return this;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public Inscripcion setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
        return this;
    }

    public EstadoInscripcion getEstadoInscripcion() {
        return estadoInscripcion;
    }

    public Inscripcion setEstadoInscripcion(EstadoInscripcion estadoInscripcion) {
        this.estadoInscripcion = estadoInscripcion;
        return this;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Inscripcion setUsuario(Usuario usuario) {
        this.usuario = usuario;
        return this;
    }
}
