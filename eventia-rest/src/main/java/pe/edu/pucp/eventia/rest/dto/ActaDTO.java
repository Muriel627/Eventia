package pe.edu.pucp.eventia.rest.dto;

import java.util.List;

/** Acta completa (constancia) con sus firmas y su conteo de inventario. */
public class ActaDTO {
    private String idActa;
    private String tipoActa;
    private String idEvento;
    private String evento;
    private String fechaEvento;
    private String horaInicio;
    private String horaFin;
    private String espacio;
    private String ubicacion;
    private String organizador;
    private int idOrganizador;   // id (ASISTENTE) del organizador: la UI decide la propiedad por id, no por nombre
    private String estadoEspacio;
    private String observaciones;
    private String fechaHoraRegistro;
    private boolean mobiliarioCompleto;
    private String observacionesEntrega;
    private String estadoEquipamientoFinal;
    private boolean huboDanios;
    private String detalleDanios;
    private int puntaje;
    private boolean vistado;
    private FirmaActaDTO firmaAdministrador;
    private FirmaActaDTO firmaOrganizador;
    private List<ItemActaDTO> items;

    public ActaDTO() {
    }

    public String getIdActa() {
        return idActa;
    }

    public void setIdActa(String idActa) {
        this.idActa = idActa;
    }

    public String getTipoActa() {
        return tipoActa;
    }

    public void setTipoActa(String tipoActa) {
        this.tipoActa = tipoActa;
    }

    public String getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(String idEvento) {
        this.idEvento = idEvento;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public String getFechaEvento() {
        return fechaEvento;
    }

    public void setFechaEvento(String fechaEvento) {
        this.fechaEvento = fechaEvento;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public String getEspacio() {
        return espacio;
    }

    public void setEspacio(String espacio) {
        this.espacio = espacio;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getOrganizador() {
        return organizador;
    }

    public int getIdOrganizador() {
        return idOrganizador;
    }

    public void setIdOrganizador(int idOrganizador) {
        this.idOrganizador = idOrganizador;
    }

    public void setOrganizador(String organizador) {
        this.organizador = organizador;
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

    public String getFechaHoraRegistro() {
        return fechaHoraRegistro;
    }

    public void setFechaHoraRegistro(String fechaHoraRegistro) {
        this.fechaHoraRegistro = fechaHoraRegistro;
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

    public FirmaActaDTO getFirmaAdministrador() {
        return firmaAdministrador;
    }

    public void setFirmaAdministrador(FirmaActaDTO firmaAdministrador) {
        this.firmaAdministrador = firmaAdministrador;
    }

    public FirmaActaDTO getFirmaOrganizador() {
        return firmaOrganizador;
    }

    public void setFirmaOrganizador(FirmaActaDTO firmaOrganizador) {
        this.firmaOrganizador = firmaOrganizador;
    }

    public List<ItemActaDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemActaDTO> items) {
        this.items = items;
    }
}
