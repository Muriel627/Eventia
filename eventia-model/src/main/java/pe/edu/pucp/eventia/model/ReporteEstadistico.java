package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

import pe.edu.pucp.eventia.util.ExportadorExcel;

import java.time.LocalDateTime;

public abstract class ReporteEstadistico {
    private int idReporte;
    private LocalDateTime fechaGeneracion;
    private LocalDateTime periodoInicio;
    private LocalDateTime periodoFin;
    private Administrador generadoPor;

    public ReporteEstadistico(int idReporte, LocalDateTime periodoInicio, LocalDateTime periodoFin, Administrador generadoPor) {
        this.idReporte = idReporte;
        this.fechaGeneracion = LocalDateTime.now();
        this.periodoInicio = periodoInicio;
        this.periodoFin = periodoFin;
        this.generadoPor = generadoPor;
    }

    public int getIdReporte() { return idReporte; }
    public void setIdReporte(int idReporte) { this.idReporte = idReporte; }

    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }
    public void setFechaGeneracion(LocalDateTime fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }

    public LocalDateTime getPeriodoInicio() { return periodoInicio; }
    public void setPeriodoInicio(LocalDateTime periodoInicio) { this.periodoInicio = periodoInicio; }

    public LocalDateTime getPeriodoFin() { return periodoFin; }
    public void setPeriodoFin(LocalDateTime periodoFin) { this.periodoFin = periodoFin; }

    public Administrador getGeneradoPor() { return generadoPor; }
    public void setGeneradoPor(Administrador generadoPor) { this.generadoPor = generadoPor; }

    public abstract void generar();

    public void exportarExcel() {
        ExportadorExcel exportador = new ExportadorExcel("Reporte_" + idReporte + ".xlsx");
        exportador.crearLibro();
        exportador.crearHoja("Datos");
        exportador.guardarArchivo("Reporte_" + idReporte + ".xlsx");
    }
}

