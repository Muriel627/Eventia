import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;

public class Evento {
    private String identificador;
    private String nombre;
    private String descripcion;
    private TipoEvento tipoEvento;
    private TipoModalidad modalidad;
    private TipoEstadoEvento estadoEvento;
    private Date fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private ArrayList<String> requisitos;
    private int cantidadInscritos;
    private ArrayList<Inscripcion> listaInscritos;

    public Evento(String identificador,String nombre,String descripcion,TipoEvento tipoEvento,TipoModalidad modalidad,TipoEstadoEvento estadoEvento,
                  Date fecha,LocalTime horaInicio,LocalTime horaFin,int cantidadInscritos){
        this.identificador=identificador;
        this.nombre=nombre;
        this.descripcion=descripcion;
        this.tipoEvento=tipoEvento;
        this.modalidad=modalidad;
        this.estadoEvento=estadoEvento;
        this.fecha=fecha;
        this.horaInicio=horaInicio;
        this.horaFin=horaFin;
        this.cantidadInscritos = cantidadInscritos;
        this.listaInscritos=new ArrayList<>();
    }
    public String getIdentificador() {
        return identificador;
    }

    public Evento setIdentificador(String identificador) {
        this.identificador = identificador;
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
        return modalidad;
    }

    public Evento setModalidad(TipoModalidad modalidad) {
        this.modalidad = modalidad;
        return this;
    }

    public TipoEstadoEvento getEstadoEvento() {
        return estadoEvento;
    }

    public Evento setEstadoEvento(TipoEstadoEvento estadoEvento) {
        this.estadoEvento = estadoEvento;
        return this;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Evento setFecha(LocalDate fecha) {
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

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public Evento setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
        return this;
    }

    public ArrayList<Inscripcion> getListaInscritos() {
        return listaInscritos;
    }

    public void addInscripcion(Inscripcion inscripcion) {
        this.listaInscritos.add(inscripcion);
        System.out.println("Inscripción registrada en el evento.");
    }

}
