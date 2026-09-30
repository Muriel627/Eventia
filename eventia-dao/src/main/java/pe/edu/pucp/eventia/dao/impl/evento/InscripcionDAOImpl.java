package pe.edu.pucp.eventia.dao.impl.evento;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.evento.InscripcionDAO;
import pe.edu.pucp.eventia.model.enums.TipoEstadoInscripcion;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion DAO de Inscripcion contra la tabla real INSCRIPCION
 * (ver sqlEventiaCorregido.sql), columnas: idInscripcion, idAsistente,
 * idEvento, fechaInscripcion, estadoInscripcion.
 *
 * NOTA: la tabla real NO tiene columna para "asistioAlEvento". El campo
 * existe en el modelo Java (Inscripcion.asistioAlEvento) pero de momento
 * NO se persiste; queda en memoria y siempre se carga en false al leer
 * desde BD. Si el equipo agrega la columna, actualizar save/update/map.
 */
public class InscripcionDAOImpl implements InscripcionDAO {

    @Override
    public Inscripcion save(Inscripcion inscripcion) {
        String sql = "{call sp_insertar_inscripcion(?, ?, ?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setTimestamp(1, Timestamp.valueOf(
                    inscripcion.getFechaInscripcion().toInstant()
                            .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime()));
            cs.setString(2, inscripcion.getEstadoInscripcion().name());
            cs.setInt(3, inscripcion.getAsistente().getIdAsistente());
            cs.setString(4, inscripcion.getEvento().getIdEvento());

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearInscripcion(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar inscripcion: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Inscripcion update(Inscripcion inscripcion) {
        String sql = "{call sp_modificar_inscripcion(?, ?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, inscripcion.getIdInscripcion());
            cs.setString(2, inscripcion.getEstadoInscripcion().name());

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearInscripcion(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al modificar inscripcion: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean remove(Integer idInscripcion) {
        String sql = "{call sp_eliminar_inscripcion(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar inscripcion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Inscripcion load(Integer idInscripcion) {
        String sql = "{call sp_obtener_inscripcion_por_id(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearInscripcion(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener inscripcion por id: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Inscripcion> listAll() {
        List<Inscripcion> inscripciones = new ArrayList<>();
        String sql = "{call sp_listar_inscripciones()}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                inscripciones.add(mapearInscripcion(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar inscripciones: " + e.getMessage());
        }
        return inscripciones;
    }

    @Override
    public boolean cancelar(int idInscripcion) {
        String sql = "{call sp_cancelar_inscripcion(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al cancelar inscripcion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean marcarAsistencia(int idInscripcion) {
        String sql = "{call sp_marcar_asistencia_evento(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al marcar asistencia: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Inscripcion> listarPorEvento(String idEvento) {
        List<Inscripcion> inscripciones = new ArrayList<>();
        String sql = "{call sp_listar_inscripciones_por_evento(?)}";
        try (Connection con = DBManager.getInstance().getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    inscripciones.add(mapearInscripcion(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar inscripciones por evento: " + e.getMessage());
        }
        return inscripciones;
    }

    /**
     * Reconstruye un objeto Inscripcion a partir de una fila del ResultSet
     * de la tabla real INSCRIPCION (columnas camelCase).
     * Asistente y Evento se reconstruyen como "shell" (solo con su ID),
     * ya que sus DAOs completos son responsabilidad de Persona 3 y Persona 4
     * respectivamente. La capa BL/superior debe rehidratarlos si necesita
     * el objeto completo.
     */
    private Inscripcion mapearInscripcion(ResultSet rs) throws SQLException {
        Asistente asistenteShell = new Asistente(rs.getInt("idAsistente"));
        Evento eventoShell = new Evento(rs.getString("idEvento"));

        Inscripcion inscripcion = new Inscripcion(
                rs.getTimestamp("fechaInscripcion"),
                asistenteShell,
                eventoShell
        );
        inscripcion.setIdInscripcion(rs.getInt("idInscripcion"));
        inscripcion.setEstadoInscripcion(TipoEstadoInscripcion.valueOf(rs.getString("estadoInscripcion")));
        // asistioAlEvento no existe en la tabla real; queda en su default (false)
        return inscripcion;
    }
}
