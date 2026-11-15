package pe.edu.pucp.eventia.rest.dto;

import java.util.List;

/** Cuerpo de POST /actas/recepcion y /actas/salida. usuario = codigo o correo de quien registra. */
public class NuevaActaDTO {
    private String usuario;
    private String idEvento;
    private String estadoEspacio;
    private String observaciones;
    private boolean mobiliarioCompleto;
    private String observacionesEntrega;
    private String estadoEquipamientoFinal;
    private boolean huboDanios;
    private String detalleDanios;
    private int puntaje;
    private boolean vistado;
    private List<ItemActaDTO> items;

    public NuevaActaDTO() {
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(String idEvento) {
        this.idEvento = idEvento;
    }

    public String getEstadoEspacio() {
        return estadoEspacio;
    }

    public void setEstadoEspacio(String estadoEspacio) {
        this.estadoEspacio = estadoEspacio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public boolean isMobiliarioCompleto() {
        return mobiliarioCompleto;
    }

    public void setMobiliarioCompleto(boolean mobiliarioCompleto) {
        this.mobiliarioCompleto = mobiliarioCompleto;
    }

    public String getObservacionesEntrega() {
        return observacionesEntrega;
    }

    public void setObservacionesEntrega(String observacionesEntrega) {
        this.observacionesEntrega = observacionesEntrega;
    }

    public String getEstadoEquipamientoFinal() {
        return estadoEquipamientoFinal;
    }

    public void setEstadoEquipamientoFinal(String estadoEquipamientoFinal) {
        this.estadoEquipamientoFinal = estadoEquipamientoFinal;
    }

    public boolean isHuboDanios() {
        return huboDanios;
    }

    public void setHuboDanios(boolean huboDanios) {
        this.huboDanios = huboDanios;
    }

    public String getDetalleDanios() {
        return detalleDanios;
    }

    public void setDetalleDanios(String detalleDanios) {
        this.detalleDanios = detalleDanios;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public boolean isVistado() {
        return vistado;
    }

    public void setVistado(boolean vistado) {
        this.vistado = vistado;
    }

    public List<ItemActaDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemActaDTO> items) {
        this.items = items;
    }
}
