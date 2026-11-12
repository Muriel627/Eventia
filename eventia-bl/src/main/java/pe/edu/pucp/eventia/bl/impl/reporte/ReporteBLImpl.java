package pe.edu.pucp.eventia.bl.impl.reporte;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.reporte.ReporteBL;
import pe.edu.pucp.eventia.dao.impl.reporte.ReporteDAOImpl;
import pe.edu.pucp.eventia.dao.reporte.ReporteDAO;
import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;

import java.sql.SQLException;
import java.time.LocalDate;

public class ReporteBLImpl implements ReporteBL {

    private final ReporteDAO reporteDAO;

    public ReporteBLImpl() {
        this.reporteDAO = new ReporteDAOImpl();
    }

    public ReporteBLImpl(ReporteDAO reporteDAO) {
        this.reporteDAO = reporteDAO;
    }

    private void validarRangoFechas(LocalDate desde, LocalDate hasta) throws ValidacionException {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ValidacionException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'.");
        }
    }

    @Override
    public ReporteAsistencia obtenerReporteAsistencia(LocalDate desde, LocalDate hasta, String oficina) throws BLException {
        validarRangoFechas(desde, hasta);
        try {
            return reporteDAO.obtenerReporteAsistencia(desde, hasta, oficina);
        } catch (SQLException ex) {
            throw new BLException("No se pudo generar el reporte de asistencia.", ex);
        }
    }

    @Override
    public ReporteOcupacion obtenerReporteOcupacion(LocalDate desde, LocalDate hasta, String oficina) throws BLException {
        validarRangoFechas(desde, hasta);
        try {
            return reporteDAO.obtenerReporteOcupacion(desde, hasta, oficina);
        } catch (SQLException ex) {
            throw new BLException("No se pudo generar el reporte de ocupacion.", ex);
        }
    }

    @Override
    public ReporteVolumen obtenerReporteVolumen(LocalDate desde, LocalDate hasta, String oficina) throws BLException {
        validarRangoFechas(desde, hasta);
        try {
            return reporteDAO.obtenerReporteVolumen(desde, hasta, oficina);
        } catch (SQLException ex) {
            throw new BLException("No se pudo generar el reporte de volumen.", ex);
        }
    }
}

