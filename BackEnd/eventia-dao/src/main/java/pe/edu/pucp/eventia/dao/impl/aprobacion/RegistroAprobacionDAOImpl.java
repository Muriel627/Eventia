package pe.edu.pucp.eventia.dao.impl.aprobacion;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.aprobacion.RegistroAprobacionDAO;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;
import pe.edu.pucp.eventia.model.enums.TipoAprobacion;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RegistroAprobacionDAOImpl implements RegistroAprobacionDAO {

    // ------------------------------------------------------------------
    // Escrituras: version normal (abre su conexion) -> delega en la transaccional
    // ------------------------------------------------------------------
    @Override
    public RegistroAprobacion save(RegistroAprobacion aprobacion) {
        try (Connection conn = conectar()) {
            return save(aprobacion, conn);
        } catch (SQLException e) {
            System.err.println("Error al insertar aprobacion: " + e.getMessage());
            return null;
        }
    }

    @Override
    public RegistroAprobacion update(RegistroAprobacion aprobacion) {
        boolean ok = actualizarEstadoAprobacion(aprobacion.getIdAprobacion(),
                aprobacion.getEstadoAprobacion(), aprobacion.getMotivoRechazo());
        return ok ? aprobacion : null;
    }

    @Override
    public boolean actualizarEstadoAprobacion(int idAprobacion, EstadoAprobacion nuevoEstado, String motivo) {
        try (Connection conn = conectar()) {
            return actualizarEstadoAprobacion(idAprobacion, nuevoEstado, motivo, conn);
        } catch (SQLException e) {
            System.err.println("Error al actualizar aprobacion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean remove(Integer idAprobacion) {
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall("{call sp_eliminar_aprobacion(?)}")) {
            cs.setInt(1, idAprobacion);
            return cs.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar aprobacion: " + e.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Escrituras transaccionales
    // ------------------------------------------------------------------
    @Override
    public RegistroAprobacion save(RegistroAprobacion ap, Connection conn) throws SQLException {
        // Orden de parametros = sp_insertar_aprobacion (7 parametros)
        String sql = "{call sp_insertar_aprobacion(?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, ap.getEventoRelacionado() != null ? ap.getEventoRelacionado().getIdEvento() : null);
            cs.setString(3, ap.getTipoAprobacion() != null ? ap.getTipoAprobacion().name()
                    : TipoAprobacion.ADMINISTRADOR_ESPACIO.name());
            cs.setString(4, ap.getEstadoAprobacion() != null ? ap.getEstadoAprobacion().name()
                    : EstadoAprobacion.PENDIENTE.name());
            cs.setBoolean(5, ap.getEsObligatoria() == null || ap.getEsObligatoria());
            cs.setTimestamp(6, Timestamp.valueOf(ap.getFechaEmision() != null ? ap.getFechaEmision() : LocalDateTime.now()));
            if (ap.getIdResponsable() > 0) {
                cs.setInt(7, ap.getIdResponsable());
            } else {
                cs.setNull(7, Types.INTEGER);
            }
            cs.executeUpdate();
            ap.setIdAprobacion(cs.getInt(1));
        }
        return ap;
    }

    @Override
    public boolean actualizarEstadoAprobacion(int idAprobacion, EstadoAprobacion nuevoEstado, String motivo,
                                              Connection conn) throws SQLException {
        String sql = "{call sp_actualizar_estado_aprobacion(?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idAprobacion);
            cs.setString(2, nuevoEstado.name());
            cs.setString(3, motivo);
            cs.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            return cs.executeUpdate() > 0;
        }
    }

    @Override
    public List<RegistroAprobacion> listarAprobaciones(String tipo, String estado) {
        List<RegistroAprobacion> lista = new ArrayList<>();
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall("{call sp_listar_aprobaciones(?, ?)}")) {
            cs.setString(1, (tipo != null && !tipo.isBlank()) ? tipo : null);
            cs.setString(2, (estado != null && !estado.isBlank()) ? estado : null);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDetalle(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar aprobaciones con sp_listar_aprobaciones: " + e.getMessage());
            List<RegistroAprobacion> fallback = listAll();
            for (RegistroAprobacion ap : fallback) {
                if ((tipo == null || tipo.isBlank() || (ap.getTipoAprobacion() != null && ap.getTipoAprobacion().name().equalsIgnoreCase(tipo))) &&
                    (estado == null || estado.isBlank() || (ap.getEstadoAprobacion() != null && ap.getEstadoAprobacion().name().equalsIgnoreCase(estado)))) {
                    lista.add(ap);
                }
            }
        }
        return lista;
    }

    @Override
    public RegistroAprobacion obtenerDetalle(int idAprobacion) {
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall("{call sp_obtener_aprobacion(?)}")) {
            cs.setInt(1, idAprobacion);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearDetalle(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener aprobacion por sp_obtener_aprobacion: " + e.getMessage());
        }
        return load(idAprobacion);
    }

    @Override
    public void registrarDecision(int idAprobacion, String decision, String motivo, Integer idResponsable) {
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall("{call sp_registrar_decision(?, ?, ?, ?)}")) {
            cs.setInt(1, idAprobacion);
            cs.setString(2, decision);
            cs.setString(3, (motivo != null && !motivo.isBlank()) ? motivo : null);
            if (idResponsable != null && idResponsable > 0) {
                cs.setInt(4, idResponsable);
            } else {
                cs.setNull(4, Types.INTEGER);
            }
            cs.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------
    // Lecturas
    // ------------------------------------------------------------------
    @Override
    public RegistroAprobacion load(Integer idAprobacion) {
        List<RegistroAprobacion> lista = consultar("{call sp_obtener_aprobacion_por_id(?)}", String.valueOf(idAprobacion), true);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<RegistroAprobacion> listAll() {
        return consultar("{call sp_listar_aprobaciones()}", null, false);
    }

    @Override
    public List<RegistroAprobacion> listarAprobacionesPorEvento(String idEvento) {
        return consultar("{call sp_listar_aprobaciones_por_evento(?)}", idEvento, false);
    }

    @Override
    public List<RegistroAprobacion> listarPorEvento(String idEvento) {
        return listarAprobacionesPorEvento(idEvento);
    }

    @Override
    public int obtenerAdministradorDeEspacio(int idEspacio) {
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall("{call sp_obtener_administrador_de_espacio(?)}")) {
            cs.setInt(1, idEspacio);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idAsistente");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar administrador del espacio: " + e.getMessage());
        }
        return 0;
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------
    private List<RegistroAprobacion> consultar(String sql, String parametro, boolean parametroEntero) {
        List<RegistroAprobacion> lista = new ArrayList<>();
        try (Connection conn = conectar();
             CallableStatement cs = conn.prepareCall(sql)) {
            if (parametro != null) {
                if (parametroEntero) {
                    cs.setInt(1, Integer.parseInt(parametro));
                } else {
                    cs.setString(1, parametro);
                }
            }
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar aprobaciones: " + e.getMessage());
        }
        return lista;
    }

    // Los nombres de columna son los que devuelven los SP (camelCase)
    private RegistroAprobacion mapear(ResultSet rs) throws SQLException {
        RegistroAprobacion ap = new RegistroAprobacion();
        ap.setIdAprobacion(rs.getInt("idAprobacion"));
        ap.setEventoRelacionado(new Evento(rs.getString("idEvento")));
        ap.setTipoAprobacion(TipoAprobacion.valueOf(rs.getString("tipoAprobacion")));
        // sp_listar_aprobaciones y sp_obtener_aprobacion devuelven el estado como "estado"; los demas, como
        // "estadoAprobacion". Antes solo se leia el segundo: la bandeja de aprobaciones salia siempre vacia.
        String estado;
        try {
            estado = rs.getString("estadoAprobacion");
        } catch (SQLException ex) {
            estado = rs.getString("estado");
        }
        ap.setEstadoAprobacion(EstadoAprobacion.valueOf(estado));
        ap.setEsObligatoria(rs.getBoolean("esObligatoria"));
        Timestamp emision = rs.getTimestamp("fechaEmision");
        if (emision != null) ap.setFechaEmision(emision.toLocalDateTime());
        Timestamp respuesta = rs.getTimestamp("fechaRespuesta");
        if (respuesta != null) ap.setFechaRespuesta(respuesta.toLocalDateTime());
        ap.setMotivoRechazo(rs.getString("motivoRechazo"));
        try { ap.setObservacion(rs.getString("observacion")); } catch (SQLException ignored) {}
        ap.setIdResponsable(rs.getInt("idResponsable"));
        return ap;
    }

    private RegistroAprobacion mapearDetalle(ResultSet rs) throws SQLException {
        RegistroAprobacion ap = mapear(rs);
        try { ap.setNombreEvento(rs.getString("nombreEvento")); } catch (SQLException ignored) {}
        try { ap.setTipoEvento(rs.getString("tipoEvento")); } catch (SQLException ignored) {}
        try {
            java.sql.Date d = rs.getDate("fecha");
            if (d != null) ap.setFecha(d.toString());
        } catch (SQLException ignored) {}
        try {
            java.sql.Time hi = rs.getTime("horaInicio");
            if (hi != null) ap.setHoraInicio(hi.toString());
        } catch (SQLException ignored) {}
        try {
            java.sql.Time hf = rs.getTime("horaFin");
            if (hf != null) ap.setHoraFin(hf.toString());
        } catch (SQLException ignored) {}
        try { ap.setEspacio(rs.getString("espacio")); } catch (SQLException ignored) {}
        try { ap.setOficina(rs.getString("oficina")); } catch (SQLException ignored) {}
        try { ap.setIdEspacio(rs.getInt("idEspacio")); } catch (SQLException ignored) {}
        try { ap.setIdOrganizador(rs.getInt("idOrganizador")); } catch (SQLException ignored) {}
        try { ap.setOrganizador(rs.getString("organizador")); } catch (SQLException ignored) {}
        try { ap.setCategoria(rs.getString("categoria")); } catch (SQLException ignored) {}
        try { ap.setNivelPrioridad(rs.getInt("nivelPrioridad")); } catch (SQLException ignored) {}
        try { ap.setRatingOrganizador(rs.getDouble("ratingOrganizador")); } catch (SQLException ignored) {}
        try { ap.setActasEvaluadasOrganizador(rs.getInt("actasEvaluadasOrganizador")); } catch (SQLException ignored) {}
        try { ap.setTieneOportunidad(rs.getBoolean("tieneOportunidad")); } catch (SQLException ignored) {}
        try { ap.setResponsable(rs.getString("responsable")); } catch (SQLException ignored) {}
        try { ap.setTieneConflicto(rs.getBoolean("tieneConflicto")); } catch (SQLException ignored) {}
        try { ap.setAforoEsperado(rs.getInt("aforoEsperado")); } catch (SQLException ignored) {}
        try { ap.setDescripcionEvento(rs.getString("descripcionEvento")); } catch (SQLException ignored) {}
        return ap;
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos.");
        }
        return con;
    }
}