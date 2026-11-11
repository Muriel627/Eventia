package pe.edu.pucp.eventia.model.espacio;

import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.time.LocalDateTime;

public class BloqueoMantenimiento {
    private int idBloqueo;
    private String motivo;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;
    private TipoEstado estado;


    public BloqueoMantenimiento() {
        this.estado = TipoEstado.ACTIVO;
    }

    public BloqueoMantenimiento(String motivo, LocalDateTime fechaHoraInicio, LocalDateTime fechaHoraFin) {
        this();
        this.motivo = motivo;
        this.fechaHoraInicio = fechaHoraInicio;
        this.fechaHoraFin = fechaHoraFin;
    }

    public BloqueoMantenimiento(int idBloqueo, String motivo, LocalDateTime fechaHoraInicio,
                                LocalDateTime fechaHoraFin, TipoEstado estado) {
        this.idBloqueo = idBloqueo;
        this.motivo = motivo;
        this.fechaHoraInicio = fechaHoraInicio;
        this.fechaHoraFin = fechaHoraFin;
        this.estado = estado;
    }


    public boolean seCruzaCon(LocalDateTime inicio, LocalDateTime fin) {
        if (this.estado == TipoEstado.INACTIVO) {
            return false;
        }

        if (inicio == null || fin == null || this.fechaHoraInicio == null || this.fechaHoraFin == null) {
            return false;
        }

        return inicio.isBefore(this.fechaHoraFin) && fin.isAfter(this.fechaHoraInicio);
    }

    public int getIdBloqueo() {
        return idBloqueo;
    }

    public void setIdBloqueo(int idBloqueo) {
        this.idBloqueo = idBloqueo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDateTime getFechaHoraInicio() {
        return fechaHoraInicio;
    }

    public void setFechaHoraInicio(LocalDateTime fechaHoraInicio) {
        this.fechaHoraInicio = fechaHoraInicio;
    }

    public LocalDateTime getFechaHoraFin() {
        return fechaHoraFin;
    }

    public void setFechaHoraFin(LocalDateTime fechaHoraFin) {
        this.fechaHoraFin = fechaHoraFin;
    }

    public TipoEstado getEstado() {
        return estado;
    }

    public void setEstado(TipoEstado estado) {
        this.estado = estado;
    }

    public void cancelar() {
        this.estado = TipoEstado.INACTIVO;
    }
}

