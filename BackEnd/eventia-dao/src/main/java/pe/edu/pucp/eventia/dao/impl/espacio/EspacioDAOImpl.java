package pe.edu.pucp.eventia.dao.impl.espacio;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.espacio.EspacioDAO;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.ConflictoHorario;
import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class EspacioDAOImpl implements EspacioDAO {

    @Override
    public Espacio save(Espacio espacio) {
        String sql = "{call sp_insertar_espacio(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, espacio.getNombre());
            cs.setString(3, espacio.getTipoEspacio() != null ? espacio.getTipoEspacio().name() : null);
            cs.setString(4, espacio.getUbicacion());
            cs.setInt(5, espacio.getCapacidadMaxima());
            if (espacio.getOficinaResponsable() != null) {
                cs.setInt(6, espacio.getOficinaResponsable().getIdOficina());
            } else {
                cs.setNull(6, Types.INTEGER);
            }
            cs.setString(7, espacio.getEstado() != null ? espacio.getEstado().name() : null);

            cs.executeUpdate();
            espacio.setIdEspacio(cs.getInt(1));
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return load(espacio.getIdEspacio());   // incluye nombreOficina
    }

    @Override
    public Espacio update(Espacio espacio) {
        String sql = "{call sp_modificar_espacio(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, espacio.getIdEspacio());
            cs.setString(2, espacio.getNombre());
            cs.setString(3, espacio.getTipoEspacio() != null ? espacio.getTipoEspacio().name() : null);
            cs.setString(4, espacio.getUbicacion());
            cs.setInt(5, espacio.getCapacidadMaxima());
            if (espacio.getOficinaResponsable() != null) {
                cs.setInt(6, espacio.getOficinaResponsable().getIdOficina());
            } else {
                cs.setNull(6, Types.INTEGER);
            }
            cs.setString(7, espacio.getEstado() != null ? espacio.getEstado().name() : null);

            cs.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return load(espacio.getIdEspacio());   // incluye nombreOficina
    }

    /** Baja logica; el SQL la rechaza si hay eventos futuros pendientes o aprobados. */
    @Override
    public boolean remove(Integer id) {
        String sql = "{call sp_eliminar_espacio(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.executeUpdate();
            return true;
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
    }

    @Override
    public Espacio load(Integer id) {
        String sql = "{call sp_obtener_espacio_por_id(?)}";
        Espacio espacio = null;
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    espacio = mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return espacio;
    }

    @Override
    public List<Espacio> listAll() {
        return ejecutarListado("{call sp_listar_espacios()}", null);
    }

    @Override
    public List<Espacio> listarEspaciosDisponibles() {
        return ejecutarListado("{call sp_listar_espacios_disponibles()}", null);
    }

    @Override
    public List<Espacio> listarConFiltros(String texto, TipoEspacio tipo, TipoEstadoRecurso estado,
                                          Integer idOficina, boolean incluirBaja) {
        String sql = "{call sp_listar_espacios_filtros(?, ?, ?, ?, ?)}";
        return ejecutarListado(sql, cs -> {
            cs.setString(1, texto);
            cs.setString(2, tipo != null ? tipo.name() : null);
            cs.setString(3, estado != null ? estado.name() : null);
            setIntONull(cs, 4, idOficina);
            cs.setBoolean(5, incluirBaja);
        });
    }

    @Override
    public List<Espacio> buscarDisponibles(LocalDate fecha, LocalTime inicio, LocalTime fin,
                                           Integer aforo, Integer idOficina) {
        String sql = "{call sp_buscar_espacios_disponibles(?, ?, ?, ?, ?)}";
        return ejecutarListado(sql, cs -> {
            cs.setDate(1, Date.valueOf(fecha));
            cs.setTime(2, Time.valueOf(inicio));
            cs.setTime(3, Time.valueOf(fin));
            setIntONull(cs, 4, aforo);
            setIntONull(cs, 5, idOficina);
        });
    }

    @Override
    public List<ConflictoHorario> conflictos(int idEspacio, LocalDate fecha, LocalTime inicio,
                                             LocalTime fin, String idEventoExcluir) {
        String sql = "{call sp_conflictos_espacio(?, ?, ?, ?, ?)}";
        List<ConflictoHorario> lista = new ArrayList<>();
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idEspacio);
            cs.setDate(2, Date.valueOf(fecha));
            cs.setTime(3, Time.valueOf(inicio));
            cs.setTime(4, Time.valueOf(fin));
            cs.setString(5, (idEventoExcluir == null || idEventoExcluir.isBlank()) ? null : idEventoExcluir);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ConflictoHorario(
                            rs.getString("idEvento"),
                            rs.getString("nombre"),
                            rs.getString("organizador"),
                            rs.getTime("horaInicio").toLocalTime(),
                            rs.getTime("horaFin").toLocalTime(),
                            rs.getString("estado"),
                            rs.getInt("nivelPrioridad")));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return lista;
    }

    @Override
    public LocalTime horarioSugerido(int idEspacio, LocalDate fecha, LocalTime inicio, LocalTime fin) {
        String sql = "{call sp_horario_sugerido(?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idEspacio);
            cs.setDate(2, Date.valueOf(fecha));
            cs.setTime(3, Time.valueOf(inicio));
            cs.setTime(4, Time.valueOf(fin));

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    Time t = rs.getTime("horaInicio");
                    return t != null ? t.toLocalTime() : null;
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return null;
    }

    @Override
    public void cambiarEstado(int idEspacio, TipoEstadoRecurso estado) {
        String sql = "{call sp_cambiar_estado_espacio(?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idEspacio);
            cs.setString(2, estado.name());
            cs.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
    }

    // ------------------------------------------------------------------
    // Utilitarios
    // ------------------------------------------------------------------
    @FunctionalInterface
    private interface ParamSetter {
        void set(CallableStatement cs) throws SQLException;
    }

    private List<Espacio> ejecutarListado(String sql, ParamSetter setter) {
        List<Espacio> lista = new ArrayList<>();
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            if (setter != null) {
                setter.set(cs);
            }
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return lista;
    }

    private void setIntONull(CallableStatement cs, int index, Integer valor) throws SQLException {
        if (valor != null) {
            cs.setInt(index, valor);
        } else {
            cs.setNull(index, Types.INTEGER);
        }
    }

    private boolean tieneColumna(ResultSet rs, String nombre) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            if (nombre.equalsIgnoreCase(md.getColumnLabel(i))) {
                return true;
            }
        }
        return false;
    }

    private Espacio mapRow(ResultSet rs) throws SQLException {
        Espacio espacio = new Espacio();
        espacio.setIdEspacio(rs.getInt("idEspacio"));
        espacio.setNombre(rs.getString("nombre"));
        if (rs.getString("tipoEspacio") != null) {
            espacio.setTipoEspacio(TipoEspacio.valueOf(rs.getString("tipoEspacio")));
        }
        espacio.setUbicacion(rs.getString("ubicacion"));
        espacio.setCapacidadMaxima(rs.getInt("capacidadMaxima"));

        int oficinaId = rs.getInt("idOficina");
        if (!rs.wasNull()) {
            Oficina oficina = new Oficina();
            oficina.setIdOficina(oficinaId);
            // los listados con filtros y disponibles traen el nombre de la oficina
            if (tieneColumna(rs, "nombreOficina")) {
                oficina.setNombre(rs.getString("nombreOficina"));
            }
            espacio.setOficinaResponsable(oficina);
        }

        if (rs.getString("estado") != null) {
            espacio.setEstado(TipoEstadoRecurso.valueOf(rs.getString("estado")));
        }
        return espacio;
    }
}