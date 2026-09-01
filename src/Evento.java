import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;

public class Evento {
    private String idEvento;
    private String nombre;
    private String descripcion;
    private TipoEvento tipoEvento;
    private TipoModalidad tipoModalidad;
    private TipoEstadoEvento tipoEstadoEvento;
    private Date fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private UnidadAcademica unidadAcademica;
    private Facultad facultad;
    private ArrayList<String> requisitos;
    private int cantidadInscritos;
    private byte[] imagen;
    private String url;
    private Espacio espacioEvento;
    private Organizador organizador;
    private ArrayList<Inscripcion> listaInscritos;


    public Evento() {
        this.requisitos = new ArrayList<>();
        this.listaInscritos = new ArrayList<>();
    }


    public Evento(String idEvento,String nombre,String descripcion,TipoEvento tipoEvento,TipoModalidad modalidad,TipoEstadoEvento estadoEvento,
                  Date fecha,LocalTime horaInicio,LocalTime horaFin,UnidadAcademica unidadAcademica,Facultad facultad,int cantidadInscritos,
                  ArrayList<String> requisitos,byte[] imagen,String url,Espacio espacioEvento , Organizador organizador,ArrayList<Inscripcion> listaInscritos){
        this.idEvento = idEvento;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipoEvento = tipoEvento;
        this.tipoModalidad = modalidad;
        this.tipoEstadoEvento = estadoEvento;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.unidadAcademica = unidadAcademica;
        this.facultad = facultad;
        this.requisitos = (requisitos != null) ? requisitos : new ArrayList<>();
        this.cantidadInscritos = cantidadInscritos;
        this.imagen = imagen;
        this.url = url;
        this.espacioEvento = espacioEvento;
        this.organizador = organizador;
        this.listaInscritos = (listaInscritos != null) ? listaInscritos : new ArrayList<>();
    }
    public String getIdEvento() {
        return idEvento;
    }

    public Evento setIdEvento(String idEvento) {
        this.idEvento = idEvento;
        return this;
    }

    public String getNombre() {
        return nombre;
    }

    public Evento setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Evento setDescripcion(String descripcion) {
        this.descripcion = descripcion;
        return this;
    }

    public TipoEvento getTipoEvento() {
        return tipoEvento;
    }

    public Evento setTipoEvento(TipoEvento tipoEvento) {
        this.tipoEvento = tipoEvento;
        return this;
    }

    public TipoModalidad getModalidad() {
        return tipoModalidad;
    }

    public TipoModalidad getTipoModalidad() {
        return tipoModalidad;
    }

    public Evento setModalidad(TipoModalidad tipoModalidad) {
        this.tipoModalidad = tipoModalidad;
        return this;
    }

    public Evento setTipoModalidad(TipoModalidad tipoModalidad) {
        this.tipoModalidad = tipoModalidad;
        return this;
    }

    public TipoEstadoEvento getEstadoEvento() {
        return tipoEstadoEvento;
    }

    public TipoEstadoEvento getTipoEstadoEvento() {
        return tipoEstadoEvento;
    }

    public Evento setEstadoEvento(TipoEstadoEvento tipoEstadoEvento) {
        this.tipoEstadoEvento = tipoEstadoEvento;
        return this;
    }

    public Evento setTipoEstadoEvento(TipoEstadoEvento tipoEstadoEvento) {
        this.tipoEstadoEvento = tipoEstadoEvento;
        return this;
    }

    public Date getFecha() {
        return fecha;
    }

    public Evento setFecha(Date fecha) {
        this.fecha = fecha;
        return this;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public Evento setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
        return this;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public Evento setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
        return this;
    }

    public ArrayList<Inscripcion> getListaInscritos() {
        return listaInscritos;
    }


    public UnidadAcademica getUnidadAcademica() {
        return unidadAcademica;
    }

    public Evento setUnidadAcademica(UnidadAcademica unidadAcademica) {
        this.unidadAcademica = unidadAcademica;
        return this;
    }

    public Facultad getFacultad() {
        return facultad;
    }

    public Evento setFacultad(Facultad facultad) {
        this.facultad = facultad;
        return this;
    }

    public ArrayList<String> getRequisitos() {
        return requisitos;
    }

    public Evento setRequisitos(ArrayList<String> requisitos) {
        this.requisitos = requisitos;
        return this;
    }

    public int getCantidadInscritos() {
        return cantidadInscritos;
    }

    public Evento setCantidadInscritos(int cantidadInscritos) {
        this.cantidadInscritos = cantidadInscritos;
        return this;
    }

    public byte[] getImagen() {
        return imagen;
    }

    public Evento setImagen(byte[] imagen) {
        this.imagen = imagen;
        return this;
    }

    public String getUrl() {
        return url;
    }

    public Evento setUrl(String url) {
        this.url = url;
        return this;
    }

    public Espacio getEspacioEvento() {
        return espacioEvento;
    }

    public Evento setEspacioEvento(Espacio espacioEvento) {
        this.espacioEvento = espacioEvento;
        return this;
    }

    public Organizador getOrganizador() {
        return organizador;
    }

    public Evento setOrganizador(Organizador organizador) {
        this.organizador = organizador;
        return this;
    }

    public ArrayList<Inscripcion> getListaInscritas() {
        return listaInscritos;
    }

    public Evento setListaInscritas(ArrayList<Inscripcion> listaInscritas) {
        this.listaInscritos = listaInscritas;
        return this;
    }

    public Evento setListaInscritos(ArrayList<Inscripcion> listaInscritos) {
        this.listaInscritos = listaInscritos;
        return this;
    }

    public void addInscripcion(Inscripcion inscripcion) {
        if (this.listaInscritos == null) {
            this.listaInscritos = new ArrayList<>();
        }
        this.listaInscritos.add(inscripcion);
        this.cantidadInscritos++;
        System.out.println("Inscripción registrada en el evento.");
    }

}
