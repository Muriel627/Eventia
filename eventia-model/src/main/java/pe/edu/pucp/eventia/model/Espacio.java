package pe.edu.pucp.eventia.model;
import java.time.LocalTime;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Espacio {
    private int idEspacio;
    private String nombre;
    private TipoEspacio tipoEspacio;
    private String ubicacion;
    private int capacidadMaxima;
    private Oficina oficinaResponsable;
    private ArrayList<Caracteristica> listaCaracteristicas;
    private TipoEstadoEspacio estado;
    private ArrayList<Evento> eventosAgendados;
    private ArrayList<BloqueoMantenimiento> listaMantenimientos;

    public Espacio(){
        this.listaCaracteristicas = new ArrayList<>();
        this.eventosAgendados = new ArrayList<>();
        this.listaMantenimientos = new ArrayList<>();
    }
    public Espacio(int idEspacio,String nombre,TipoEspacio tipoEspacio,Oficina oficinaResponsable,
                   String ubicacion,int capacidadMaxima){
        this.idEspacio = idEspacio;
        this.nombre = nombre;
        this.tipoEspacio = tipoEspacio;
        this.ubicacion = ubicacion;
        this.capacidadMaxima = capacidadMaxima;
        this.oficinaResponsable = oficinaResponsable;

        this.estado = TipoEstadoEspacio.DISPONIBLE;

        this.listaCaracteristicas = new ArrayList<>();
        this.eventosAgendados = new ArrayList<>();
        this.listaMantenimientos = new ArrayList<>();
    }
    public int getIdEspacio() {
        return idEspacio;
    }

    public Espacio setIdEspacio(int idEspacio) {
        this.idEspacio = idEspacio;
        return this;
    }

    public String getNombre() {
        return nombre;
    }

    public Espacio setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public TipoEspacio getTipoEspacio() {
        return tipoEspacio;
    }

    public Espacio setTipoEspacio(TipoEspacio tipoEspacio) {
        this.tipoEspacio = tipoEspacio;
        return this;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public Espacio setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
        return this;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public Espacio setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
        return this;
    }


    public Oficina getOficinaResponsable() {
        return oficinaResponsable;
    }

    public Espacio setOficinaResponsable(Oficina oficinaResponsable) {
        this.oficinaResponsable = oficinaResponsable;
        return this;
    }

    public ArrayList<Caracteristica> getListaCaracteristicas() {
        return listaCaracteristicas;
    }

    public void setListaCaracteristicas(ArrayList<Caracteristica> listaCaracteristicas) {
        this.listaCaracteristicas = listaCaracteristicas;
    }

    public TipoEstadoEspacio getEstado() {
        return estado;
    }

    public void setEstado(TipoEstadoEspacio estado) {
        this.estado = estado;
    }

    public void setEventosAgendados(ArrayList<Evento> eventosAgendados) {
        this.eventosAgendados = eventosAgendados;
    }

    public ArrayList<BloqueoMantenimiento> getListaMantenimientos() {
        return listaMantenimientos;
    }

    public void setListaMantenimientos(ArrayList<BloqueoMantenimiento> listaMantenimientos) {
        this.listaMantenimientos = listaMantenimientos;
    }

    public boolean estaDisponible(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        if (this.estado == TipoEstadoEspacio.DE_BAJA) return false;

        if (buscarEventoQueChoca(fecha, horaInicio, horaFin) != null) return false;

        LocalDateTime inicioLDT = LocalDateTime.of(fecha, horaInicio);
        LocalDateTime finLDT = LocalDateTime.of(fecha, horaFin);

        if (estaEnMantenimiento(inicioLDT, finLDT)) return false;

        return true;
    }

    private boolean seSuperponen(LocalTime inicio1, LocalTime fin1, LocalTime inicio2, LocalTime fin2) {
        return inicio1.isBefore(fin2) && fin1.isAfter(inicio2);
    }

    public void agendarEvento(Evento evento) {
        eventosAgendados.add(evento);
    }

    public Evento buscarEventoQueChoca(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        for (Evento e : eventosAgendados) {
            if (e.getFecha().equals(fecha)) {

                if (seSuperponen(horaInicio, horaFin, e.getHoraInicio(), e.getHoraFin())) {
                    return e;
                }
            }
        }
        return null;
    }

    public ArrayList<Evento> getEventosAgendados() {
        return eventosAgendados;
    }
    public void programarMantenimiento(LocalDateTime inicio, LocalDateTime fin, String motivo){
        BloqueoMantenimiento nuevoMantenimiento = new BloqueoMantenimiento(motivo, inicio, fin);
        this.listaMantenimientos.add(nuevoMantenimiento);
    }

    public void agregarCaracteristica(Caracteristica caracteristica){
        this.listaCaracteristicas.add(caracteristica);
    }
    public void removerCaracteristica(int idCaracteristica){
        this.listaCaracteristicas.removeIf(c -> c.getIdCaracteristica() == idCaracteristica);
    }
    public boolean estaEnMantenimiento(LocalDateTime inicio, LocalDateTime fin) {
        for (BloqueoMantenimiento mant : this.listaMantenimientos) {
            if (inicio.isBefore(mant.getFechaHoraFin()) && fin.isAfter(mant.getFechaHoraInicio())) {
                return true;
            }
        }
        return false;
    }
    public boolean estaTotalmenteLibre(LocalDateTime inicio, LocalDateTime fin) {
        if (this.estado == TipoEstadoEspacio.DE_BAJA) {
            return false;
        }
        if (estaEnMantenimiento(inicio, fin)) {
            return false;
        }
        for (Evento evento : this.eventosAgendados) {
            LocalDateTime inicioEvento = LocalDateTime.of(evento.getFecha(), evento.getHoraInicio());
            LocalDateTime finEvento = LocalDateTime.of(evento.getFecha(), evento.getHoraFin());

            if (inicio.isBefore(finEvento) && fin.isAfter(inicioEvento)) {
                return false;
            }
        }
        return true;
    }
    public void habilitar() {
        this.estado = TipoEstadoEspacio.DISPONIBLE;
    }
    public void darDeBaja() {
        this.estado = TipoEstadoEspacio.DE_BAJA;
    }
}
