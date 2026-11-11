package pe.edu.pucp.eventia.model.espacio;
import pe.edu.pucp.eventia.model.acta.Acta;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.evento.Evento;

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
    private ArrayList<ItemInventario> listaInventario;
    private ArrayList<Evento> eventosAgendados;
    private ArrayList<BloqueoMantenimiento> listaMantenimientos;
    private ArrayList<Acta> historialActas;
    private TipoEstadoRecurso estado;
    public Espacio(){
        this.listaInventario = new ArrayList<>();
        this.eventosAgendados = new ArrayList<>();
        this.listaMantenimientos = new ArrayList<>();
        this.historialActas = new ArrayList<>();
        this.estado = TipoEstadoRecurso.DISPONIBLE;
    }
    public Espacio(int idEspacio,String nombre,TipoEspacio tipoEspacio,Oficina oficinaResponsable,
                   String ubicacion,int capacidadMaxima){
        this();
        this.idEspacio = idEspacio;
        this.nombre = nombre;
        this.tipoEspacio = tipoEspacio;
        this.ubicacion = ubicacion;
        this.capacidadMaxima = capacidadMaxima;
        this.oficinaResponsable = oficinaResponsable;
        
    }
    public TipoEstadoRecurso getEstado() {
        return estado;
    }

    public void setEstado(TipoEstadoRecurso estado) {
        this.estado = estado;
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

    public ArrayList<ItemInventario> getListaInventario() {
        return listaInventario;
    }

    public void setListaInventario(ArrayList<ItemInventario> listaInventario) {
        this.listaInventario = listaInventario;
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
    
    public void registrarActa(Acta acta) {
        historialActas.add(acta);
    }

    public ArrayList<Acta> getHistorialActas() {
        return new ArrayList<>(historialActas);
    }

    public boolean estaDisponible(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        if (this.estado != TipoEstadoRecurso.DISPONIBLE) return false;
        if (buscarEventoQueChoca(fecha, horaInicio, horaFin) != null) return false;

        LocalDateTime inicioLDT = LocalDateTime.of(fecha, horaInicio);
        LocalDateTime finLDT = LocalDateTime.of(fecha, horaFin);

        return !estaEnMantenimiento(inicioLDT, finLDT);
    }

    private boolean seSuperponen(LocalTime inicio1, LocalTime fin1, LocalTime inicio2, LocalTime fin2) {
        return inicio1.isBefore(fin2) && fin1.isAfter(inicio2);
    }

    /** Un evento RECHAZADO o CANCELADO no ocupa el espacio (igual que en los procedimientos SQL). */
    private boolean ocupaElEspacio(Evento e) {
        return e.getTipoEstadoEvento() != TipoEstadoEvento.RECHAZADO
                && e.getTipoEstadoEvento() != TipoEstadoEvento.CANCELADO;
    }

    public void agendarEvento(Evento evento) {
        eventosAgendados.add(evento);
    }

    public Evento buscarEventoQueChoca(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        for (Evento e : eventosAgendados) {
            if (!ocupaElEspacio(e)) continue;
            if (e.getFecha().equals(fecha)
                    && seSuperponen(horaInicio, horaFin, e.getHoraInicio(), e.getHoraFin())) {
                return e;
            }
        }
        return null;
    }

    public ArrayList<Evento> getEventosAgendados() {
        return eventosAgendados;
    }

    public void programarMantenimiento(LocalDateTime inicio, LocalDateTime fin, String motivo) {
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La fecha fin debe ser posterior a la fecha inicio");
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("El motivo del mantenimiento es obligatorio");
        }
        BloqueoMantenimiento nuevoMantenimiento = new BloqueoMantenimiento(motivo.trim(), inicio, fin);
        this.listaMantenimientos.add(nuevoMantenimiento);
    }

    public void agregarCaracteristica(ItemInventario caracteristica) {
        this.listaInventario.add(caracteristica);
    }

    public void removerCaracteristica(int idCaracteristica) {
        this.listaInventario.removeIf(c -> c.getIdItem() == idCaracteristica);
    }

    public boolean estaEnMantenimiento(LocalDateTime inicio, LocalDateTime fin) {
        for (BloqueoMantenimiento mant : this.listaMantenimientos) {
            if (mant.seCruzaCon(inicio, fin)) {   // ignora los bloqueos INACTIVO
                return true;
            }
        }
        return false;
    }

    public boolean estaTotalmenteLibre(LocalDateTime inicio, LocalDateTime fin) {
        if (this.estado != TipoEstadoRecurso.DISPONIBLE) return false;
        if (estaEnMantenimiento(inicio, fin)) return false;

        for (Evento evento : this.eventosAgendados) {
            if (!ocupaElEspacio(evento)) continue;
            LocalDateTime inicioEvento = LocalDateTime.of(evento.getFecha(), evento.getHoraInicio());
            LocalDateTime finEvento = LocalDateTime.of(evento.getFecha(), evento.getHoraFin());

            if (inicio.isBefore(finEvento) && fin.isAfter(inicioEvento)) {
                return false;
            }
        }
        return true;
    }

    /** Hay eventos futuros PENDIENTE, APROBADO o REPROGRAMADO (regla de la baja en el SQL). */
    public boolean tieneEventosFuturosActivos() {
        LocalDate hoy = LocalDate.now();
        for (Evento e : eventosAgendados) {
            if (e.getFecha().isBefore(hoy)) continue;
            if (e.getTipoEstadoEvento() == TipoEstadoEvento.PENDIENTE
                    || e.getTipoEstadoEvento() == TipoEstadoEvento.APROBADO
                    || e.getTipoEstadoEvento() == TipoEstadoEvento.REPROGRAMADO) {
                return true;
            }
        }
        return false;
    }

    public void habilitar() {
        this.estado = TipoEstadoRecurso.DISPONIBLE;
    }

    public void darDeBaja() {
        if (tieneEventosFuturosActivos()) {
            throw new IllegalStateException(
                    "No se puede dar de baja: el espacio tiene eventos futuros pendientes o aprobados");
        }
        this.estado = TipoEstadoRecurso.DE_BAJA;
    }

    public void marcarDaniado() {
        this.estado = TipoEstadoRecurso.DANIADO;
    }

    public void marcarEnMantenimiento() {
        this.estado = TipoEstadoRecurso.EN_MANTENIMIENTO;
    }
}

