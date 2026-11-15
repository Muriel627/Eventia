package pe.edu.pucp.eventia.dao.reporte;

import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;

import java.sql.SQLException;
import java.time.LocalDate;

public interface ReporteDAO {
    ReporteAsistencia obtenerReporteAsistencia(LocalDate desde, LocalDate hasta, String oficina) throws SQLException;
    ReporteOcupacion obtenerReporteOcupacion(LocalDate desde, LocalDate hasta, String oficina) throws SQLException;
    ReporteVolumen obtenerReporteVolumen(LocalDate desde, LocalDate hasta, String oficina) throws SQLException;
}

