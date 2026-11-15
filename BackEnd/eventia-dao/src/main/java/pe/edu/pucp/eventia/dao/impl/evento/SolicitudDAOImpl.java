package pe.edu.pucp.eventia.dao.impl.evento;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.evento.SolicitudDAO;
import pe.edu.pucp.eventia.model.evento.DestinatarioAviso;
import pe.edu.pucp.eventia.model.evento.EspacioReservable;
import pe.edu.pucp.eventia.model.evento.PasoAprobacion;
import pe.edu.pucp.eventia.model.evento.ResultadoSolicitud;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;
import pe.edu.pucp.eventia.model.evento.SolicitudReserva;
import pe.edu.pucp.eventia.model.evento.SolicitudResumen;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SolicitudDAOImpl implements SolicitudDAO {

    @Override
    public List<EspacioReservable> listarEspaciosReservables(LocalDate fecha) throws SQLException {
        List<EspacioReservable> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_listar_espacios_reservables(?)}")) {
            if (fecha == null) cs.setNull(1, Types.DATE); else cs.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    String inventario = rs.getString("inventario");
                    lista.add(new EspacioReservable(
                            rs.getInt("idEspacio"),
                            rs.getString("nombre"),
                            rs.getString("tipoEspacio"),
                            rs.getString("ubicacion"),
                            rs.getInt("capacidadMaxima"),
                            rs.getString("estado"),
                            rs.getString("oficina"),
                            rs.getBoolean("enMantenimiento"),
                            inventario == null ? List.of() : Arrays.asList(inventario.split("\\|"))));
                }
            }
        }
        return lista;
    }

    @Override
    public ResultadoSolicitud registrar(SolicitudReserva s) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_registrar_solicitud(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setString(1, s.identificador());
            cs.setInt(2, s.idEspacio());
            llenarDatos(cs, 3, s);
            try (ResultSet rs = cs.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("La base de datos no devolvio el codigo del evento registrado.");
                }
                return new ResultadoSolicitud(rs.getString("idEvento"), rs.getString("tipoAprobacion"),
                        rs.getInt("idResponsable"), rs.getInt("enConflicto"));
            }
        }
    }

    @Override
    public void actualizar(SolicitudReserva s) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_actualizar_solicitud(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setString(1, s.idEvento());
            cs.setString(2, s.identificador());
            cs.setInt(3, s.idEspacio());
            llenarDatos(cs, 4, s);
            cs.execute();
        }
    }

    /** Parametros comunes de registrar y actualizar: fecha ... requisitos (10 parametros desde 'desde'). */
    private static void llenarDatos(CallableStatement cs, int desde, SolicitudReserva s) throws SQLException {
        cs.setDate(desde, Date.valueOf(s.fecha()));
        cs.setTime(desde + 1, Time.valueOf(s.horaInicio()));
        cs.setTime(desde + 2, Time.valueOf(s.horaFin()));
        cs.setInt(desde + 3, s.capacidad());
        cs.setString(desde + 4, s.nombre());
        cs.setString(desde + 5, s.descripcion());
        cs.setString(desde + 6, s.tipoEvento().name());
        cs.setString(desde + 7, s.modalidad().name());
        cs.setString(desde + 8, s.urlTransmision());
        cs.setString(desde + 9, s.requisitos() == null ? "" : String.join("\n", s.requisitos()));
    }

    @Override
    public List<SolicitudResumen> listarDeOrganizador(String identificador) throws SQLException {
        List<SolicitudResumen> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_listar_solicitudes_organizador(?)}")) {
            cs.setString(1, identificador);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new SolicitudResumen(
                            rs.getString("idEvento"),
                            rs.getString("nombre"),
                            rs.getString("tipoEvento"),
                            rs.getString("tipoModalidad"),
                            rs.getString("tipoEstadoEvento"),
                            rs.getDate("fecha").toLocalDate(),
                            rs.getTime("horaInicio").toLocalTime(),
                            rs.getTime("horaFin").toLocalTime(),
                            rs.getInt("capacidad"),
                            rs.getInt("idEspacio"),
                            rs.getString("espacio"),
                            rs.getString("ubicacion"),
                            fechaHora(rs, "fechaSolicitud"),
                            rs.getInt("inscritos"),
                            rs.getInt("enConflicto")));
                }
            }
        }
        return lista;
    }

    @Override
    public SolicitudDetalle obtener(String idEvento) throws SQLException {
        try (Connection con = conectar()) {
            List<PasoAprobacion> pasos = new ArrayList<>();
            try (CallableStatement cs = con.prepareCall("{call sp_listar_pasos_aprobacion(?)}")) {
                cs.setString(1, idEvento);
                try (ResultSet rs = cs.executeQuery()) {
                    while (rs.next()) {
                        pasos.add(new PasoAprobacion(
                                rs.getInt("idAprobacion"),
                                rs.getString("tipoAprobacion"),
                                rs.getString("estadoAprobacion"),
                                fechaHora(rs, "fechaEmision"),
                                fechaHora(rs, "fechaRespuesta"),
                                rs.getString("motivoRechazo"),
                                rs.getString("responsable")));
                    }
                }
            }

            try (CallableStatement cs = con.prepareCall("{call sp_obtener_solicitud(?)}")) {
                cs.setString(1, idEvento);
                try (ResultSet rs = cs.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    String requisitos = rs.getString("requisitos");
                    return new SolicitudDetalle(
                            rs.getString("idEvento"),
                            rs.getString("nombre"),
                            rs.getString("descripcion"),
                            rs.getString("tipoEvento"),
                            rs.getString("tipoModalidad"),
                            rs.getString("tipoEstadoEvento"),
                            rs.getDate("fecha").toLocalDate(),
                            rs.getTime("horaInicio").toLocalTime(),
                            rs.getTime("horaFin").toLocalTime(),
                            rs.getInt("capacidad"),
                            rs.getString("urlTransmision"),
                            rs.getString("motivoCancelacion"),
                            rs.getInt("idEspacio"),
                            rs.getString("espacio"),
                            rs.getString("ubicacion"),
                            rs.getInt("capacidadMaxima"),
                            rs.getInt("idOrganizador"),
                            rs.getString("organizador"),
                            rs.getString("codigoOrganizador"),
                            rs.getString("correoOrganizador"),
                            fechaHora(rs, "fechaSolicitud"),
                            rs.getInt("inscritos"),
                            rs.getInt("enConflicto"),
                            requisitos == null || requisitos.isBlank() ? List.of() : Arrays.asList(requisitos.split("\n")),
                            pasos,
                            rs.getString("idActaRecepcion"),
                            fechaHora(rs, "fechaRecepcion"),
                            rs.getString("estadoEspacioRecepcion"),
                            rs.getString("idActaSalida"),
                            fechaHora(rs, "fechaSalida"),
                            (Integer) rs.getObject("puntaje", Integer.class),
                            rs.getObject("vistado") == null ? null : rs.getBoolean("vistado"),
                            rs.getObject("huboDanios") == null ? null : rs.getBoolean("huboDanios"),
                            rs.getString("detalleDanios"));
                }
            }
        }
    }

    @Override
    public String cancelar(String idEvento, String identificador, boolean porAdministrador, String motivo) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_cancelar_evento(?, ?, ?, ?)}")) {
            cs.setString(1, idEvento);
            cs.setString(2, identificador);
            cs.setBoolean(3, porAdministrador);
            cs.setString(4, motivo);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? rs.getString("estadoAnterior") : null;
            }
        }
    }

    @Override
    public String reprogramar(String idEvento, String identificador, boolean porAdministrador, int idEspacio,
                              LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_reprogramar_evento(?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setString(1, idEvento);
            cs.setString(2, identificador);
            cs.setBoolean(3, porAdministrador);
            cs.setInt(4, idEspacio);
            cs.setDate(5, Date.valueOf(fecha));
            cs.setTime(6, Time.valueOf(horaInicio));
            cs.setTime(7, Time.valueOf(horaFin));
            cs.setString(8, motivo);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? rs.getString("tipoAprobacion") : null;
            }
        }
    }

    @Override
    public List<DestinatarioAviso> destinatarios(String idEvento) throws SQLException {
        List<DestinatarioAviso> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_destinatarios_evento(?)}")) {
            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new DestinatarioAviso(rs.getInt("idAsistente"), rs.getString("rol")));
                }
            }
        }
        return lista;
    }

    private static LocalDateTime fechaHora(ResultSet rs, String columna) throws SQLException {
        Timestamp t = rs.getTimestamp(columna);
        return t == null ? null : t.toLocalDateTime();
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y los datos de db.properties.");
        }
        return con;
    }
}
