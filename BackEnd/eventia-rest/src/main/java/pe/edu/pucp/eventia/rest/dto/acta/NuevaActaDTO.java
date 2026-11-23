package pe.edu.pucp.eventia.rest.dto.acta;

import java.util.List;

public class NuevaActaDTO {
    private String usuario;
    private String idEvento;
    private String estadoEspacio;
    private String observaciones;
    private Boolean mobiliarioCompleto;
    private String observacionesEntrega;
    private String estadoEquipamientoFinal;
    private Boolean huboDanios;
    private String detalleDanios;
    private Integer puntaje;
    private Boolean vistado;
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

    public Boolean getMobiliarioCompleto() {
        return mobiliarioCompleto;
    }

    public void setMobiliarioCompleto(Boolean mobiliarioCompleto) {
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

    public Boolean getHuboDanios() {
        return huboDanios;
    }

    public void setHuboDanios(Boolean huboDanios) {
        this.huboDanios = huboDanios;
    }

    public String getDetalleDanios() {
        return detalleDanios;
    }

    public void setDetalleDanios(String detalleDanios) {
        this.detalleDanios = detalleDanios;
    }

    public Integer getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(Integer puntaje) {
        this.puntaje = puntaje;
    }

    public Boolean getVistado() {
        return vistado;
    }

    public void setVistado(Boolean vistado) {
        this.vistado = vistado;
    }

    public List<ItemActaDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemActaDTO> items) {
        this.items = items;
    }
}
