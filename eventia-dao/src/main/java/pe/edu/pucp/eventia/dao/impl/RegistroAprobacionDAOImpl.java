package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.RegistroAprobacionDAO;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;
import pe.edu.pucp.eventia.model.enums.TipoAprobacion;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegistroAprobacionDAOImpl implements RegistroAprobacionDAO {

    // Almacenamiento en memoria para modo fallback/offline
    private static final Map<Integer, RegistroAprobacion> memoria = new HashMap<>();
    private static int secuenciaId = 100;

    @Override
    public RegistroAprobacion save(RegistroAprobacion aprobacion) {
        if (aprobacion == null) return null;

        if (aprobacion.getIdAprobacion() <= 0) {
            aprobacion.setIdAprobacion(++secuenciaId);
        }
        memoria.put(aprobacion.getIdAprobacion(), aprobacion);

        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return aprobacion;
        }

        String sql = "{call sp_insertar_aprobacion(?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, aprobacion.getEventoRelacionado() != null ? aprobacion.getEventoRelacionado().getIdEvento() : null);
            cs.setString(3, aprobacion.getEstadoAprobacion() != null ? aprobacion.getEstadoAprobacion().name() : EstadoAprobacion.PENDIENTE.name());
            cs.setTimestamp(4, aprobacion.getFechaEmision() != null ? Timestamp.valueOf(aprobacion.getFechaEmision()) : Timestamp.valueOf(java.time.LocalDateTime.now()));
            cs.setBoolean(5, aprobacion.getEsObligatoria() != null ? aprobacion.getEsObligatoria() : true);
            cs.setString(6, aprobacion.getTipoAprobacion() != null ? aprobacion.getTipoAprobacion().name() : TipoAprobacion.ADMINISTRADOR_ESPACIO.name());

            cs.executeUpdate();
            int idGenerado = cs.getInt(1);
            if (idGenerado > 0) {
                aprobacion.setIdAprobacion(idGenerado);
                memoria.put(idGenerado, aprobacion);
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar sp_insertar_aprobacion: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
        return aprobacion;
    }

    @Override
    public RegistroAprobacion update(RegistroAprobacion aprobacion) {
        if (aprobacion == null) return null;
        memoria.put(aprobacion.getIdAprobacion(), aprobacion);

        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return aprobacion;
        }

        String sql = "{call sp_actualizar_estado_aprobacion(?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, aprobacion.getIdAprobacion());
            cs.setString(2, aprobacion.getEstadoAprobacion() != null ? aprobacion.getEstadoAprobacion().name() : EstadoAprobacion.PENDIENTE.name());
            cs.setString(3, aprobacion.getMotivoRechazo());
            cs.setTimestamp(4, aprobacion.getFechaRespuesta() != null ? Timestamp.valueOf(aprobacion.getFechaRespuesta()) : Timestamp.valueOf(java.time.LocalDateTime.now()));

            cs.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al ejecutar sp_actualizar_estado_aprobacion: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
        return aprobacion;
    }

    @Override
    public boolean remove(Integer idAprobacion) {
        memoria.remove(idAprobacion);
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return true;
        }

        String sql = "UPDATE registro_aprobacion SET activo = 0 WHERE id_aprobacion = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAprobacion);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al desactivar aprobación: " + e.getMessage());
            return false;
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    @Override
    public RegistroAprobacion load(Integer idAprobacion) {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return memoria.get(idAprobacion);
        }

        String sql = "{call sp_obtener_aprobacion_por_id(?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idAprobacion);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    RegistroAprobacion aprobacion = mapearResultSet(rs);
                    memoria.put(aprobacion.getIdAprobacion(), aprobacion);
                    return aprobacion;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar sp_obtener_aprobacion_por_id: " + e.getMessage());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
        return memoria.get(idAprobacion);
    }

    @Override
    public List<RegistroAprobacion> listAll() {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return new ArrayList<>(memoria.values());
        }

        List<RegistroAprobacion> lista = new ArrayList<>();
        String sql = "SELECT id_aprobacion, id_evento, estado_aprobacion, fecha_emision, fecha_respuesta, motivo_rechazo, es_obligatoria, tipo_aprobacion FROM registro_aprobacion WHERE activo = 1 ORDER BY fecha_emision ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RegistroAprobacion aprobacion = mapearResultSet(rs);
                lista.add(aprobacion);
                memoria.put(aprobacion.getIdAprobacion(), aprobacion);
            }
            return lista;
        } catch (SQLException e) {
            System.err.println("Error al listar aprobaciones: " + e.getMessage());
            return new ArrayList<>(memoria.values());
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    @Override
    public boolean actualizarEstadoAprobacion(int idAprobacion, EstadoAprobacion nuevoEstado, String motivo) {
        RegistroAprobacion ap = memoria.get(idAprobacion);
        if (ap != null) {
            ap.setEstadoAprobacion(nuevoEstado);
            ap.setMotivoRechazo(motivo);
            ap.setFechaRespuesta(java.time.LocalDateTime.now());
        }

        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            return true;
        }

        String sql = "{call sp_actualizar_estado_aprobacion(?, ?, ?, ?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idAprobacion);
            cs.setString(2, nuevoEstado != null ? nuevoEstado.name() : EstadoAprobacion.APROBADO.name());
            cs.setString(3, motivo);
            cs.setTimestamp(4, Timestamp.valueOf(java.time.LocalDateTime.now()));
            return cs.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al ejecutar sp_actualizar_estado_aprobacion: " + e.getMessage());
            return ap != null;
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    @Override
    public List<RegistroAprobacion> listarAprobacionesPorEvento(String idEvento) {
        Connection conn = DBManager.getInstance().getConnection();
        if (conn == null) {
            List<RegistroAprobacion> lista = new ArrayList<>();
            for (RegistroAprobacion a : memoria.values()) {
                if (a.getEventoRelacionado() != null && idEvento.equals(a.getEventoRelacionado().getIdEvento())) {
                    lista.add(a);
                }
            }
            return lista;
        }

        List<RegistroAprobacion> lista = new ArrayList<>();
        String sql = "{call sp_listar_aprobaciones_por_evento(?)}";
        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    RegistroAprobacion aprobacion = mapearResultSet(rs);
                    lista.add(aprobacion);
                    memoria.put(aprobacion.getIdAprobacion(), aprobacion);
                }
            }
            return lista;
        } catch (SQLException e) {
            System.err.println("Error al consultar sp_listar_aprobaciones_por_evento: " + e.getMessage());
            for (RegistroAprobacion a : memoria.values()) {
                if (a.getEventoRelacionado() != null && idEvento.equals(a.getEventoRelacionado().getIdEvento())) {
                    lista.add(a);
                }
            }
            return lista;
        } finally {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }

    @Override
    public List<RegistroAprobacion> listarPorEvento(String idEvento) {
        return listarAprobacionesPorEvento(idEvento);
    }

    private RegistroAprobacion mapearResultSet(ResultSet rs) throws SQLException {
        RegistroAprobacion ap = new RegistroAprobacion();
        ap.setIdAprobacion(rs.getInt("id_aprobacion"));
        String idEvento = rs.getString("id_evento");
        if (idEvento != null) {
            Evento evt = new Evento(idEvento, "Evento " + idEvento, "", null, null, null, null, null, 0, new ArrayList<>(), null, null);
            ap.setEventoRelacionado(evt);
        }
        String estado = rs.getString("estado_aprobacion");
        if (estado != null) {
            try { ap.setEstadoAprobacion(EstadoAprobacion.valueOf(estado)); } catch (Exception ignored) {}
        }
        Timestamp emision = rs.getTimestamp("fecha_emision");
        if (emision != null) ap.setFechaEmision(emision.toLocalDateTime());
        Timestamp respuesta = rs.getTimestamp("fecha_respuesta");
        if (respuesta != null) ap.setFechaRespuesta(respuesta.toLocalDateTime());
        ap.setMotivoRechazo(rs.getString("motivo_rechazo"));
        ap.setEsObligatoria(rs.getBoolean("es_obligatoria"));
        String tipo = rs.getString("tipo_aprobacion");
        if (tipo != null) {
            try { ap.setTipoAprobacion(TipoAprobacion.valueOf(tipo)); } catch (Exception ignored) {}
        }
        return ap;
    }
}
