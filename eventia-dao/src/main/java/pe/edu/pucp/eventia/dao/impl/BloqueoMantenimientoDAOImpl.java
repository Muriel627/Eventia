package pe.edu.pucp.eventia.dao.impl;

import pe.edu.pucp.eventia.dao.BloqueoMantenimientoDAO;
import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.DBManager.DBManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class BloqueoMantenimientoDAOImpl implements BloqueoMantenimientoDAO {

    @Override
    public BloqueoMantenimiento save(BloqueoMantenimiento bloqueo) {
        throw new UnsupportedOperationException("Usa save(BloqueoMantenimiento, idEspacio)");
    }

    public BloqueoMantenimiento save(BloqueoMantenimiento bloqueo, int idEspacio) {
        String sql = "{call sp_insertar_bloqueo_mantenimiento(?, ?, ?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            
            cs.registerOutParameter(1, Types.INTEGER);
            cs.setInt(2, idEspacio);
            cs.setString(3, bloqueo.getMotivo());
            if (bloqueo.getFechaHoraInicio() != null) {
                cs.setTimestamp(4, Timestamp.valueOf(bloqueo.getFechaHoraInicio()));
            } else {
                cs.setNull(4, Types.TIMESTAMP);
            }
            if (bloqueo.getFechaHoraFin() != null) {
                cs.setTimestamp(5, Timestamp.valueOf(bloqueo.getFechaHoraFin()));
            } else {
                cs.setNull(5, Types.TIMESTAMP);
            }
            cs.setString(6, bloqueo.getEstado() != null ? bloqueo.getEstado().name() : null);
            
            cs.executeUpdate();
            bloqueo.setIdBloqueo(cs.getInt(1));
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return bloqueo;
    }

    @Override
    public BloqueoMantenimiento update(BloqueoMantenimiento bloqueo) {
        throw new UnsupportedOperationException("No solicitado");
    }

    @Override
    public boolean remove(Integer id) {
        throw new UnsupportedOperationException("No solicitado");
    }

    @Override
    public BloqueoMantenimiento load(Integer id) {
        throw new UnsupportedOperationException("No solicitado");
    }

    @Override
    public List<BloqueoMantenimiento> listAll() {
        throw new UnsupportedOperationException("No solicitado");
    }

    @Override
    public List<BloqueoMantenimiento> listarBloqueosPorEspacio(int idEspacio) {
        String sql = "{call sp_listar_bloqueos_por_espacio(?)}";
        List<BloqueoMantenimiento> lista = new ArrayList<>();
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idEspacio);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    private BloqueoMantenimiento mapRow(ResultSet rs) throws SQLException {
        BloqueoMantenimiento bloqueo = new BloqueoMantenimiento();
        bloqueo.setIdBloqueo(rs.getInt("id_bloqueo"));
        bloqueo.setMotivo(rs.getString("motivo"));
        if (rs.getTimestamp("fecha_hora_inicio") != null) {
            bloqueo.setFechaHoraInicio(rs.getTimestamp("fecha_hora_inicio").toLocalDateTime());
        }
        if (rs.getTimestamp("fecha_hora_fin") != null) {
            bloqueo.setFechaHoraFin(rs.getTimestamp("fecha_hora_fin").toLocalDateTime());
        }
        if (rs.getString("estado") != null) {
            bloqueo.setEstado(TipoEstado.valueOf(rs.getString("estado")));
        }
        return bloqueo;
    }
}
