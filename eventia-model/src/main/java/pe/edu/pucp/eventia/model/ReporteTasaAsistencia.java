package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

import pe.edu.pucp.eventia.service.GestorEventos;
import java.time.LocalDateTime;

public class ReporteTasaAsistencia extends ReporteEstadistico {
    private int idEvento;
    private int aforoTotal;
    private int inscritos;
    private int asistentesReales;
    private double tasaAsistencia;

    public ReporteTasaAsistencia(int idReporte, LocalDateTime periodoInicio, LocalDateTime periodoFin, Administrador generadoPor, int idEvento) {
        super(idReporte, periodoInicio, periodoFin, generadoPor);
        this.idEvento = idEvento;
    }

    @Override
    public void generar() {
        this.tasaAsistencia = calcularTasa();
    }

    public double calcularTasa() {
        // Consultar a GestorEventos
        if (inscritos == 0) return 0.0;
        return (double) asistentesReales / inscritos * 100;
    }
}

