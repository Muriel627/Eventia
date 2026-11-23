package pe.edu.pucp.eventia.rest.dto.aprobacion;

import java.io.Serializable;

public class AprobacionDTO implements Serializable {
    private int idAprobacion;
    private String idEvento;
    private String nombreEvento;
    private String tipoEvento;
    private String tipoModalidad;
    private String fecha;
    private String horaInicio;
    private String horaFin;
    private String horario;
    private String espacio;
    private String oficina;
    private int idOrganizador;
    private String organizador;
    private String categoria;
    private int nivelPrioridad;
    private double ratingOrganizador;
    private int actasEvaluadasOrganizador;
    private boolean tieneOportunidad = true;
    private String tipoAprobacion;
    private String estado;
    private String fechaEmision;
    private String fechaRespuesta;
    private Integer idResponsable;
    private String responsable;
    private String motivoRechazo;
    private String observacion;
    private boolean tieneConflicto;
    private Integer posicionListaEspera;
    private int aforoEsperado;
    private String descripcionEvento;

    public AprobacionDTO() {}

    public int getIdAprobacion() { return idAprobacion; }
    public void setIdAprobacion(int idAprobacion) { this.idAprobacion = idAprobacion; }

    public String getIdEvento() { return idEvento; }
    public void setIdEvento(String idEvento) { this.idEvento = idEvento; }

    public String getNombreEvento() { return nombreEvento; }
    public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }

    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

    public String getTipoModalidad() { return tipoModalidad; }
    public void setTipoModalidad(String tipoModalidad) { this.tipoModalidad = tipoModalidad; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

    public String getHoraFin() { return horaFin; }
    public void setHoraFin(String horaFin) { this.horaFin = horaFin; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public String getEspacio() { return espacio; }
    public void setEspacio(String espacio) { this.espacio = espacio; }
    private int idEspacio;
    public int getIdEspacio() { return idEspacio; }
    public void setIdEspacio(int idEspacio) { this.idEspacio = idEspacio; }

    public String getOficina() { return oficina; }
    public void setOficina(String oficina) { this.oficina = oficina; }

    public int getIdOrganizador() { return idOrganizador; }
    public void setIdOrganizador(int idOrganizador) { this.idOrganizador = idOrganizador; }

    public String getOrganizador() { return organizador; }
    public void setOrganizador(String organizador) { this.organizador = organizador; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getNivelPrioridad() { return nivelPrioridad; }
    public void setNivelPrioridad(int nivelPrioridad) { this.nivelPrioridad = nivelPrioridad; }

    public double getRatingOrganizador() { return ratingOrganizador; }
    public void setRatingOrganizador(double ratingOrganizador) { this.ratingOrganizador = ratingOrganizador; }

    public int getActasEvaluadasOrganizador() { return actasEvaluadasOrganizador; }
    public void setActasEvaluadasOrganizador(int actasEvaluadasOrganizador) { this.actasEvaluadasOrganizador = actasEvaluadasOrganizador; }

    public boolean isTieneOportunidad() { return tieneOportunidad; }
    public void setTieneOportunidad(boolean tieneOportunidad) { this.tieneOportunidad = tieneOportunidad; }

    public String getTipoAprobacion() { return tipoAprobacion; }
    public void setTipoAprobacion(String tipoAprobacion) { this.tipoAprobacion = tipoAprobacion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(String fechaEmision) { this.fechaEmision = fechaEmision; }

    public String getFechaRespuesta() { return fechaRespuesta; }
    public void setFechaRespuesta(String fechaRespuesta) { this.fechaRespuesta = fechaRespuesta; }

    public Integer getIdResponsable() { return idResponsable; }
    public void setIdResponsable(Integer idResponsable) { this.idResponsable = idResponsable; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getMotivoRechazo() { return motivoRechazo; }
    public void setMotivoRechazo(String motivoRechazo) { this.motivoRechazo = motivoRechazo; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public boolean isTieneConflicto() { return tieneConflicto; }
    public void setTieneConflicto(boolean tieneConflicto) { this.tieneConflicto = tieneConflicto; }

    public Integer getPosicionListaEspera() { return posicionListaEspera; }
    public void setPosicionListaEspera(Integer posicionListaEspera) { this.posicionListaEspera = posicionListaEspera; }

    public int getAforoEsperado() { return aforoEsperado; }
    public void setAforoEsperado(int aforoEsperado) { this.aforoEsperado = aforoEsperado; }

    public String getDescripcionEvento() { return descripcionEvento; }
    public void setDescripcionEvento(String descripcionEvento) { this.descripcionEvento = descripcionEvento; }
}
