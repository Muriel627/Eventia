package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

import pe.edu.pucp.eventia.service.GestorEventos;
import java.time.LocalDateTime;

public class ReporteVolumenEventos extends ReporteEstadistico {
    private int totalEventosCreados;
    private int totalAprobados;
    private int totalRechazados;
    private int totalCancelados;

    public ReporteVolumenEventos(int idReporte, LocalDateTime periodoInicio, LocalDateTime periodoFin, Administrador generadoPor) {
        super(idReporte, periodoInicio, periodoFin, generadoPor);
    }

    @Override
    public void generar() {
        calcularTotales();
    }

    public void calcularTotales() {
        // Consultar a GestorEventos
        this.totalEventosCreados = 0;
        this.totalAprobados = 0;
        this.totalRechazados = 0;
        this.totalCancelados = 0;
    }
}

