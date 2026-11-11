package pe.edu.pucp.eventia.bl.reporte;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;

import java.time.LocalDate;

public interface ReporteBL {
    ReporteAsistencia obtenerReporteAsistencia(LocalDate desde, LocalDate hasta, String oficina) throws BLException;
    ReporteOcupacion obtenerReporteOcupacion(LocalDate desde, LocalDate hasta, String oficina) throws BLException;
    ReporteVolumen obtenerReporteVolumen(LocalDate desde, LocalDate hasta, String oficina) throws BLException;
}

