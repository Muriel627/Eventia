package pe.edu.pucp.eventia.dao.impl.reporte;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.reporte.ReporteDAO;
import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReporteDAOImpl implements ReporteDAO {

    @Override
    public ReporteAsistencia obtenerReporteAsistencia(LocalDate desde, LocalDate hasta, String oficina) throws SQLException {
        ReporteAsistencia reporte = new ReporteAsistencia();
        String sql = "{CALL sp_reporte_asistencia(?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            if (desde != null) cs.setDate(1, Date.valueOf(desde)); else cs.setNull(1, java.sql.Types.DATE);
            if (hasta != null) cs.setDate(2, Date.valueOf(hasta)); else cs.setNull(2, java.sql.Types.DATE);
            if (oficina != null && !oficina.isBlank()) cs.setString(3, oficina.trim()); else cs.setNull(3, java.sql.Types.VARCHAR);

            boolean tieneResultados = cs.execute();
            if (tieneResultados) {
                try (ResultSet rs1 = cs.getResultSet()) {
                    while (rs1.next()) {
                        reporte.getGrupos().add(new ReporteAsistencia.GrupoTipoEvento(
                                rs1.getString("tipoEvento"),
                                rs1.getInt("totalEventos"),
                                rs1.getInt("totalInscritos"),
                                rs1.getInt("totalAsistentes"),
                                rs1.getDouble("tasaAsistencia")
                        ));
                    }
                }
            }
            double sumaAforo = 0;
            int eventosConAforo = 0;
            if (cs.getMoreResults()) {
                try (ResultSet rs2 = cs.getResultSet()) {
                    while (rs2.next()) {
                        int capacidad = rs2.getInt("capacidadMaxima");
                        if (capacidad > 0) {
                            sumaAforo += Math.min(100.0, rs2.getInt("asistentes") * 100.0 / capacidad);
                            eventosConAforo++;
                        }
                        ReporteAsistencia.DetalleEventoReporte det = new ReporteAsistencia.DetalleEventoReporte();
                        det.setIdEvento(rs2.getString("idEvento"));
                        det.setNombreEvento(rs2.getString("nombreEvento"));
                        det.setTipoEvento(rs2.getString("tipoEvento"));
                        Date d = rs2.getDate("fecha");
                        if (d != null) det.setFecha(d.toString());
                        det.setEspacio(rs2.getString("espacio"));
                        det.setOficina(rs2.getString("oficina"));
                        det.setInscritos(rs2.getInt("inscritos"));
                        det.setAsistentes(rs2.getInt("asistentes"));
                        det.setTasaAsistencia(rs2.getDouble("tasaAsistencia"));
                        reporte.getDetalle().add(det);
                    }
                }
            }
            // Totales consolidados
            reporte.setTotalEventos(reporte.getDetalle().size());
            int totalIns = reporte.getDetalle().stream().mapToInt(ReporteAsistencia.DetalleEventoReporte::getInscritos).sum();
            int totalAsi = reporte.getDetalle().stream().mapToInt(ReporteAsistencia.DetalleEventoReporte::getAsistentes).sum();
            reporte.setTotalInscritos(totalIns);
            reporte.setTotalAsistentes(totalAsi);
            reporte.setTasaAsistencia(totalIns == 0 ? 0 : Math.round(totalAsi * 1000.0 / totalIns) / 10.0);
            reporte.setAforoPromedio(eventosConAforo == 0 ? 0 : (int) Math.round(sumaAforo / eventosConAforo));
            return reporte;
        }
    }

    @Override
    public ReporteOcupacion obtenerReporteOcupacion(LocalDate desde, LocalDate hasta, String oficina) throws SQLException {
        ReporteOcupacion reporte = new ReporteOcupacion();
        String sql = "{CALL sp_reporte_ocupacion(?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            if (desde != null) cs.setDate(1, Date.valueOf(desde)); else cs.setNull(1, java.sql.Types.DATE);
            if (hasta != null) cs.setDate(2, Date.valueOf(hasta)); else cs.setNull(2, java.sql.Types.DATE);
            if (oficina != null && !oficina.isBlank()) cs.setString(3, oficina.trim()); else cs.setNull(3, java.sql.Types.VARCHAR);

            boolean tieneResultados = cs.execute();
            if (tieneResultados) {
                try (ResultSet rs1 = cs.getResultSet()) {
                    while (rs1.next()) {
                        reporte.getUsoOficinas().add(new ReporteOcupacion.UsoOficina(
                                rs1.getInt("idOficina"),
                                rs1.getString("oficina"),
                                rs1.getInt("espacios"),
                                rs1.getInt("eventos"),
                                rs1.getDouble("aforoPromedio")
                        ));
                    }
                }
            }
            if (cs.getMoreResults()) {
                try (ResultSet rs2 = cs.getResultSet()) {
                    while (rs2.next()) {
                        reporte.getUsoEspacios().add(new ReporteOcupacion.UsoEspacio(
                                rs2.getInt("idEspacio"),
                                rs2.getString("espacio"),
                                rs2.getString("tipoEspacio"),
                                rs2.getString("oficina"),
                                rs2.getInt("capacidadMaxima"),
                                rs2.getInt("usos"),
                                rs2.getInt("asistentes"),
                                rs2.getDouble("aforoPromedio")
                        ));
                    }
                }
            }
            return reporte;
        }
    }

    @Override
    public ReporteVolumen obtenerReporteVolumen(LocalDate desde, LocalDate hasta, String oficina) throws SQLException {
        ReporteVolumen reporte = new ReporteVolumen();
        String sql = "{CALL sp_reporte_volumen(?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            if (desde != null) cs.setDate(1, Date.valueOf(desde)); else cs.setNull(1, java.sql.Types.DATE);
            if (hasta != null) cs.setDate(2, Date.valueOf(hasta)); else cs.setNull(2, java.sql.Types.DATE);
            if (oficina != null && !oficina.isBlank()) cs.setString(3, oficina.trim()); else cs.setNull(3, java.sql.Types.VARCHAR);

            boolean tieneResultados = cs.execute();
            if (tieneResultados) {
                try (ResultSet rs1 = cs.getResultSet()) {
                    while (rs1.next()) {
                        reporte.getEvolucionMensual().add(new ReporteVolumen.EvolucionMes(
                                rs1.getInt("anio"),
                                rs1.getInt("mes"),
                                rs1.getInt("totalEventos"),
                                rs1.getInt("totalInscritos"),
                                rs1.getInt("totalAsistentes")
                        ));
                    }
                }
            }
            if (cs.getMoreResults()) {
                try (ResultSet rs2 = cs.getResultSet()) {
                    while (rs2.next()) {
                        reporte.getVolumenFacultades().add(new ReporteVolumen.VolumenFacultad(
                                rs2.getString("facultad"),
                                rs2.getInt("totalEventos"),
                                rs2.getInt("totalInscritos"),
                                rs2.getInt("totalAsistentes"),
                                rs2.getDouble("promedioPorEvento")
                        ));
                    }
                }
            }
            return reporte;
        }
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos.");
        }
        return con;
    }
}

