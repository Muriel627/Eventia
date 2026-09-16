package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

import pe.edu.pucp.eventia.service.GestorEspacios;
import java.time.LocalDateTime;

public class ReporteOcupacionEspacios extends ReporteEstadistico {
    private int idEspacio;
    private double horasReservadas;
    private double horasDisponibles;
    private double porcentajeOcupacion;

    public ReporteOcupacionEspacios(int idReporte, LocalDateTime periodoInicio, LocalDateTime periodoFin, Administrador generadoPor, int idEspacio) {
        super(idReporte, periodoInicio, periodoFin, generadoPor);
        this.idEspacio = idEspacio;
    }

    @Override
    public void generar() {
        this.porcentajeOcupacion = calcularOcupacion();
    }

    public double calcularOcupacion() {
        // Consultar a GestorEspacios
        if (horasDisponibles == 0) return 0.0;
        return (horasReservadas / horasDisponibles) * 100;
    }
}

