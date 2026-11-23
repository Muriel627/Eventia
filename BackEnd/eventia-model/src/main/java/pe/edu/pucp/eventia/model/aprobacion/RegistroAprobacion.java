package pe.edu.pucp.eventia.model.aprobacion;

import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;
import pe.edu.pucp.eventia.model.enums.TipoAprobacion;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.time.LocalDateTime;

public class RegistroAprobacion {
    private static int contador=1;
    private int idAprobacion;
    private EstadoAprobacion estadoAprobacion;
    private LocalDateTime fechaEmision;
    private LocalDateTime fechaRespuesta;
    private String motivoRechazo;
    private Boolean esObligatoria;
    private Evento eventoRelacionado;
    private TipoAprobacion tipoAprobacion;
    /** idAsistente de quien debe responder: la Autoridad (paso 1) o el Administrador del espacio (paso 2). */
    private int idResponsable;
    private String observacion;

    // Campos enriquecidos para la vista y listados
    private String nombreEvento;
    private String tipoEvento;
    private String fecha;
    private String horaInicio;
    private String horaFin;
    private String espacio;
    private String oficina;
    private int idOrganizador;
    private String organizador;
    private String categoria;
    private int nivelPrioridad;
    private double ratingOrganizador = 5.0;
    private int actasEvaluadasOrganizador;
    private boolean tieneOportunidad = true;
    private String responsable;
    private boolean tieneConflicto;
    private int aforoEsperado;
    private String descripcionEvento;

    public RegistroAprobacion() {
        this.estadoAprobacion = EstadoAprobacion.PENDIENTE;
        this.fechaEmision = LocalDateTime.now();
        this.esObligatoria = true;
        this.tipoAprobacion = TipoAprobacion.ADMINISTRADOR_ESPACIO;
    }

    public RegistroAprobacion(int idAprobacion, Evento eventoRelacionado, LocalDateTime fechaEmision,
                              LocalDateTime fechaRespuesta, String motivoRechazo, EstadoAprobacion estadoAprobacion,
                              Boolean esObligatoria, TipoAprobacion tipoAprobacion) {
        this.idAprobacion = idAprobacion;
        this.eventoRelacionado = eventoRelacionado;
        this.fechaEmision = fechaEmision;
        this.fechaRespuesta = fechaRespuesta;
        this.motivoRechazo = motivoRechazo;
        this.estadoAprobacion = estadoAprobacion;
        this.esObligatoria = esObligatoria;
        this.tipoAprobacion = tipoAprobacion;
    }

    public RegistroAprobacion(Evento eventoRelacionado, LocalDateTime fechaEmision,
                              Boolean esObligatoria,TipoAprobacion tipoAprobacion){
        this.idAprobacion=contador;
        this.estadoAprobacion=EstadoAprobacion.PENDIENTE;
        this.fechaEmision=fechaEmision;
        this.fechaRespuesta=null;
        this.eventoRelacionado=eventoRelacionado;
        this.motivoRechazo=null;
        this.esObligatoria=esObligatoria;
        this.tipoAprobacion=tipoAprobacion;
        contador++;
    }

    public int getIdAprobacion() {
        return idAprobacion;
    }

    public RegistroAprobacion setIdAprobacion(int idAprobacion) {
        this.idAprobacion = idAprobacion;
        return this;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public RegistroAprobacion setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
        return this;
    }

    public LocalDateTime getFechaRespuesta() {
        return fechaRespuesta;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }


    public Boolean getEsObligatoria() {
        return esObligatoria;
    }

    public RegistroAprobacion setEsObligatoria(Boolean esObligatoria) {
        this.esObligatoria = esObligatoria;
        return this;
    }

    public EstadoAprobacion getEstadoAprobacion() {
        return estadoAprobacion;
    }

    public boolean aprobar() {
        if (this.estadoAprobacion != EstadoAprobacion.PENDIENTE) {
            // Ya fue resuelta antes, no se puede volver a aprobar
            return false;
        }
        this.estadoAprobacion = EstadoAprobacion.APROBADO;
        this.motivoRechazo = null; // por si acaso, limpiamos cualquier motivo previo
        this.fechaRespuesta = LocalDateTime.now();
        return true;
    }

    public boolean rechazar(String motivo) {
        if (this.estadoAprobacion != EstadoAprobacion.PENDIENTE) {
            return false;
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Debe indicar un motivo de rechazo.");
        }
        this.estadoAprobacion = EstadoAprobacion.RECHAZADO;
        this.motivoRechazo = motivo;
        this.fechaRespuesta = LocalDateTime.now();
        return true;
    }

    public boolean estaResuelta() {
        return this.estadoAprobacion != EstadoAprobacion.PENDIENTE;
    }

    public String obtenerDetalleDecision() {
        return switch (this.estadoAprobacion) {
            case PENDIENTE -> "AprobaciÃ³n pendiente desde " + fechaEmision;
            case APROBADO -> "Aprobado el " + fechaRespuesta;
            case RECHAZADO -> "Rechazado el " + fechaRespuesta + ". Motivo: " + motivoRechazo;
        };
    }

    public Evento getEventoRelacionado() {
        return eventoRelacionado;
    }

    public RegistroAprobacion setEventoRelacionado(Evento eventoRelacionado) {
        this.eventoRelacionado = eventoRelacionado;
        return this;
    }

    public TipoAprobacion getTipoAprobacion() {
        return tipoAprobacion;
    }

    public RegistroAprobacion setFechaRespuesta(LocalDateTime fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
        return this;
    }

    public RegistroAprobacion setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
        return this;
    }

    public RegistroAprobacion setEstadoAprobacion(EstadoAprobacion estadoAprobacion) {
        this.estadoAprobacion = estadoAprobacion;
        return this;
    }

    public RegistroAprobacion setTipoAprobacion(TipoAprobacion tipoAprobacion) {
        this.tipoAprobacion = tipoAprobacion;
        return this;
    }


    public int getIdResponsable() {
        return idResponsable;
    }

    public RegistroAprobacion setIdResponsable(int idResponsable) {
        this.idResponsable = idResponsable;
        return this;
    }

    public String getNombreEvento() { return nombreEvento; }
    public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }

    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

    public String getHoraFin() { return horaFin; }
    public void setHoraFin(String horaFin) { this.horaFin = horaFin; }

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

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public int getAforoEsperado() { return aforoEsperado; }
    public void setAforoEsperado(int aforoEsperado) { this.aforoEsperado = aforoEsperado; }

    public String getDescripcionEvento() { return descripcionEvento; }
    public void setDescripcionEvento(String descripcionEvento) { this.descripcionEvento = descripcionEvento; }

    public boolean isTieneConflicto() { return tieneConflicto; }
    public void setTieneConflicto(boolean tieneConflicto) { this.tieneConflicto = tieneConflicto; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}