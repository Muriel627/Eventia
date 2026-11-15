package pe.edu.pucp.eventia.model.evento;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoEvento;
import pe.edu.pucp.eventia.model.enums.TipoModalidad;
import pe.edu.pucp.eventia.model.enums.TipoEstadoInscripcion;
import pe.edu.pucp.eventia.model.enums.TipoAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.usuario.Administrador;
import pe.edu.pucp.eventia.model.usuario.Autoridad;
import pe.edu.pucp.eventia.model.usuario.Organizador;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Evento {
    private String idEvento;
    private String nombre;
    private String descripcion;
    private TipoEvento tipoEvento;
    private TipoModalidad tipoModalidad;
    private TipoEstadoEvento tipoEstadoEvento;
    private LocalDate fecha; // puse LocalDate porque es mas facil trabajar con los Local.
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private List<String> requisitos;
    private int cantidadInscritos;
    private Espacio espacioEvento;
    private Organizador organizador;
    private ArrayList<Inscripcion> listaInscritos;
    private ArrayList<RegistroAprobacion> listaAprobaciones;
    private ActaDeRecepcion actaDeRecepcion;
    private ActaDeSalida actaDeSalida;
    public Evento(String idEvento,String nombre,String descripcion,TipoEvento tipoEvento,TipoModalidad modalidad,
                  LocalDate fecha,LocalTime horaInicio,LocalTime horaFin,int cantidadInscritos, List<String> requisitos,
                  Espacio espacioEvento , Organizador organizador){
        this.idEvento = idEvento;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipoEvento = tipoEvento;
        this.tipoModalidad = modalidad;
        this.tipoEstadoEvento = TipoEstadoEvento.PENDIENTE;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.requisitos = requisitos;
        this.cantidadInscritos = cantidadInscritos;
        this.espacioEvento = espacioEvento;
        this.organizador = organizador;
        this.listaInscritos = new ArrayList<>();
        this.listaAprobaciones= new ArrayList<>();
    }

    /**
     * Constructor "shell": crea un Evento solo con su ID.
     * Usado por DAOs de otras entidades (ej. InscripcionDAOImpl) para
     * reconstruir referencias sin necesitar el EventoDAO completo.
     * La capa BL debe rehidratar el objeto completo cuando se requiera.
     */
    public Evento(String idEvento) {
        this.idEvento = idEvento;
        this.listaInscritos = new ArrayList<>();
        this.listaAprobaciones = new ArrayList<>();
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

    public List<String> getRequisitos() {
        return requisitos;
    }

    public Evento setRequisitos(List<String> requisitos) {
        this.requisitos = requisitos;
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

    public ArrayList<Inscripcion> getListaInscritos() {
        return listaInscritos;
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

    public ActaDeRecepcion getActaRecepcion() {
        return actaDeRecepcion;
    }

    public Evento setActaRecepcion(ActaDeRecepcion actaRecepcion) {
        this.actaDeRecepcion = actaRecepcion;
        return this;
    }

    public ActaDeSalida getActaSalida() {
        return actaDeSalida;
    }

    public Evento setActaSalida(ActaDeSalida actaSalida) {
        this.actaDeSalida = actaSalida;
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

    public boolean hayCupoDisponible() {
        return this.cantidadInscritos < this.espacioEvento.getCapacidadMaxima();
    }

    public boolean addInscripcion(Inscripcion inscripcion) {
        if (!hayCupoDisponible()) {
            inscripcion.setEstadoInscripcion(TipoEstadoInscripcion.CANCELADA);
            return false;
        }
        inscripcion.setEstadoInscripcion(TipoEstadoInscripcion.CONFIRMADA);
        this.listaInscritos.add(inscripcion);
        this.cantidadInscritos++;
        return true;
    }

    public RegistroAprobacion iniciarFlujoAprobacion(Autoridad autoridad) {
        RegistroAprobacion primerPaso = new RegistroAprobacion(this, LocalDateTime.now(), true, TipoAprobacion.AUTORIDAD);
        listaAprobaciones.add(primerPaso);
        autoridad.agregarSolicitud(primerPaso);
        return primerPaso;
    }

    public boolean primerPasoFueAprobado() {
        for (RegistroAprobacion r : listaAprobaciones) {
            if (r.getTipoAprobacion() == TipoAprobacion.AUTORIDAD) {
                return r.getEstadoAprobacion() == EstadoAprobacion.APROBADO;
            }
        }
        return false;
    }

    public RegistroAprobacion avanzarASegundoPaso(Administrador adminEspacio) {
        if (!primerPasoFueAprobado()) {
            throw new IllegalStateException("No se puede avanzar sin la aprobaciÃ³n de la autoridad.");
        }
        RegistroAprobacion segundoPaso = new RegistroAprobacion(this, LocalDateTime.now(), true, TipoAprobacion.ADMINISTRADOR_ESPACIO);
        listaAprobaciones.add(segundoPaso);
        adminEspacio.agregarSolicitud(segundoPaso);
        return segundoPaso;
    }

    public void finalizarAprobacion() {
        if (existeAprobado(TipoAprobacion.AUTORIDAD) && existeAprobado(TipoAprobacion.ADMINISTRADOR_ESPACIO)) {
            this.tipoEstadoEvento = TipoEstadoEvento.APROBADO;
        }
    }

    private boolean existeAprobado(TipoAprobacion tipo) {
        for (RegistroAprobacion r : listaAprobaciones) {
            if (r.getTipoAprobacion() == tipo && r.getEstadoAprobacion() == EstadoAprobacion.APROBADO) {
                return true;
            }
        }
        return false;
    }

}

