package pe.edu.pucp.eventia.model.acta;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.time.LocalDateTime;
import java.util.ArrayList;

public abstract class Acta {
    private String idActa;
    private String observaciones;
    private String estadoEspacio;
    private LocalDateTime fechaHoraRegistro;
    private Evento evento;
    private Espacio espacio;
    private ArrayList<ItemInventario> inventarioRegistrado;

    protected Acta(String idActa, String estadoEspacio, Evento evento, Espacio espacio,
                   ArrayList<ItemInventario> inventarioRegistrado) {
        this.idActa = idActa;
        this.estadoEspacio = estadoEspacio;
        this.fechaHoraRegistro = LocalDateTime.now();
        this.evento = evento;
        this.espacio = espacio;
        this.inventarioRegistrado = inventarioRegistrado;
        this.observaciones = "";
    }

    public String getIdActa() {
        return idActa;
    }

    public LocalDateTime getFechaHoraRegistro() {
        return fechaHoraRegistro;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public Acta setObservaciones(String observaciones) {
        this.observaciones = observaciones;
        return this;
    }

    public String getEstadoEspacio() {
        return estadoEspacio;
    }

    public Acta setEstadoEspacio(String estadoEspacio) {
        this.estadoEspacio = estadoEspacio;
        return this;
    }

    public Evento getEvento() {
        return evento;
    }

    public Espacio getEspacio() {
        return espacio;
    }

    public ArrayList<ItemInventario> getInventarioRegistrado() {
        return new ArrayList<>(inventarioRegistrado);
    }

    public abstract String generarConstancia();
}
