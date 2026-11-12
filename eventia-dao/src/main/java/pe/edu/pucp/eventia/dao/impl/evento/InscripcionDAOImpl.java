package pe.edu.pucp.eventia.dao.impl.evento;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.evento.InscripcionDAO;
import pe.edu.pucp.eventia.model.enums.TipoEstadoInscripcion;
import pe.edu.pucp.eventia.model.evento.CatalogoEvento;
import pe.edu.pucp.eventia.model.evento.Encuesta;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.evento.InscripcionResumen;
import pe.edu.pucp.eventia.model.evento.ResultadoInscripcion;
import pe.edu.pucp.eventia.model.usuario.Asistente;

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
import java.util.List;

public class InscripcionDAOImpl implements InscripcionDAO {

    private Connection conectar() throws SQLException {
        return DBManager.getInstance().getConnection();
    }

    // =========================================================================
    // Métodos tradicionales de BaseDAO / InscripcionDAO
    // =========================================================================

    @Override
    public Inscripcion save(Inscripcion inscripcion) {
        String sql = "{call sp_insertar_inscripcion(?, ?, ?, ?)}";
        try (Connection con = conectar();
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
        try (Connection con = conectar();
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
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            return cs.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar inscripcion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Inscripcion load(Integer idInscripcion) {
        String sql = "{call sp_buscar_inscripcion_por_id(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearInscripcion(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar inscripcion: " + e.getMessage());
        }
        return null;
    }

    public Inscripcion findById(Integer idInscripcion) {
        return load(idInscripcion);
    }

    @Override
    public List<Inscripcion> listAll() {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = "{call sp_listar_inscripciones()}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearInscripcion(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar inscripciones: " + e.getMessage());
        }
        return lista;
    }

    public List<Inscripcion> findAll() {
        return listAll();
    }

    @Override
    public boolean cancelar(int idInscripcion) {
        String sql = "{call sp_cancelar_inscripcion(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            return cs.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al cancelar inscripcion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean marcarAsistencia(int idInscripcion) {
        String sql = "{call sp_marcar_asistencia_evento(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            return cs.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al marcar asistencia: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Inscripcion> listarPorEvento(String idEvento) {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = "{call sp_listar_inscripciones_por_evento(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearInscripcion(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar inscripciones por evento: " + e.getMessage());
        }
        return lista;
    }

    private Inscripcion mapearInscripcion(ResultSet rs) throws SQLException {
        Inscripcion inscripcion = new Inscripcion(
                new java.util.Date(rs.getTimestamp("fechaInscripcion").getTime()),
                new Asistente(rs.getInt("idAsistente")),
                new Evento(rs.getString("idEvento"))
        );
        inscripcion.setIdInscripcion(rs.getInt("idInscripcion"));
        inscripcion.setEstadoInscripcion(TipoEstadoInscripcion.valueOf(rs.getString("estadoInscripcion")));
        inscripcion.setAsistioAlEvento(rs.getBoolean("asistioAlEvento"));
        return inscripcion;
    }

    // =========================================================================
    // Métodos de Integrante 6 (RF-06, RF-07)
    // =========================================================================

    @Override
    public List<CatalogoEvento> listarCatalogo(String organizador, String facultad, String lugar,
                                               String tipo, String modalidad, String texto) throws SQLException {
        List<CatalogoEvento> lista = new ArrayList<>();
        String sql = "{call sp_catalogo_eventos(?, ?, ?, ?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            setNullableString(cs, 1, organizador);
            setNullableString(cs, 2, facultad);
            setNullableString(cs, 3, lugar);
            setNullableString(cs, 4, tipo);
            setNullableString(cs, 5, modalidad);
            setNullableString(cs, 6, texto);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCatalogoEvento(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public List<CatalogoEvento> listarEventosPanel(String estado) throws SQLException {
        List<CatalogoEvento> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_panel_eventos(?)}")) {
            setNullableString(cs, 1, estado);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCatalogoEvento(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public CatalogoEvento obtenerCatalogoPorId(String idEvento) throws SQLException {
        String sql = "{call sp_obtener_evento_catalogo(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    return mapearCatalogoEvento(rs);
                }
            }
        }
        return null;
    }

    @Override
    public ResultadoInscripcion inscribir(String identificador, String idEvento) throws SQLException {
        String sql = "{call sp_inscribir_evento(?, ?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, identificador);
            cs.setString(2, idEvento);
            cs.registerOutParameter(3, Types.INTEGER);
            cs.registerOutParameter(4, Types.VARCHAR);

            cs.execute();

            int idInscripcion = cs.getInt(3);
            String aviso = cs.getString(4);
            return new ResultadoInscripcion(idInscripcion, idEvento, aviso);
        }
    }

    @Override
    public void anular(int idInscripcion, String identificador) throws SQLException {
        String sql = "{call sp_anular_inscripcion(?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idInscripcion);
            setNullableString(cs, 2, identificador);
            cs.execute();
        }
    }

    @Override
    public List<InscripcionResumen> listarMisInscripciones(String identificador) throws SQLException {
        List<InscripcionResumen> lista = new ArrayList<>();
        String sql = "{call sp_listar_mis_inscripciones(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, identificador);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    InscripcionResumen item = new InscripcionResumen();
                    item.setIdInscripcion(rs.getInt("idInscripcion"));
                    item.setIdEvento(rs.getString("idEvento"));
                    item.setNombreEvento(rs.getString("nombreEvento"));
                    item.setDescripcionEvento(rs.getString("descripcionEvento"));
                    item.setTipoEvento(rs.getString("tipoEvento"));
                    item.setTipoModalidad(rs.getString("tipoModalidad"));

                    Date d = rs.getDate("fecha");
                    if (d != null) item.setFecha(d.toLocalDate());

                    Time hi = rs.getTime("horaInicio");
                    if (hi != null) item.setHoraInicio(hi.toLocalTime());

                    Time hf = rs.getTime("horaFin");
                    if (hf != null) item.setHoraFin(hf.toLocalTime());

                    item.setEspacio(rs.getString("espacio"));
                    item.setUbicacion(rs.getString("ubicacion"));
                    item.setOrganizador(rs.getString("organizador"));

                    Timestamp ts = rs.getTimestamp("fechaInscripcion");
                    if (ts != null) item.setFechaInscripcion(ts.toLocalDateTime());

                    item.setEstado(rs.getString("estado"));
                    item.setAsistioAlEvento(rs.getBoolean("asistioAlEvento"));
                    lista.add(item);
                }
            }
        }
        return lista;
    }

    @Override
    public List<InscripcionResumen> listarEventosAsistidos(String identificador) throws SQLException {
        List<InscripcionResumen> lista = new ArrayList<>();
        String sql = "{call sp_listar_eventos_asistidos(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, identificador);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    InscripcionResumen item = new InscripcionResumen();
                    item.setIdInscripcion(rs.getInt("idInscripcion"));
                    item.setIdEvento(rs.getString("idEvento"));
                    item.setNombreEvento(rs.getString("nombreEvento"));
                    item.setTipoEvento(rs.getString("tipoEvento"));

                    Date d = rs.getDate("fecha");
                    if (d != null) item.setFecha(d.toLocalDate());

                    Time hi = rs.getTime("horaInicio");
                    if (hi != null) item.setHoraInicio(hi.toLocalTime());

                    Time hf = rs.getTime("horaFin");
                    if (hf != null) item.setHoraFin(hf.toLocalTime());

                    item.setEspacio(rs.getString("espacio"));
                    item.setOrganizador(rs.getString("organizador"));
                    item.setAsistioAlEvento(rs.getBoolean("asistioAlEvento"));
                    item.setEstadoEncuesta(rs.getString("estadoEncuesta"));

                    int idEnc = rs.getInt("idEncuesta");
                    if (!rs.wasNull()) item.setIdEncuesta(idEnc);

                    Timestamp fe = rs.getTimestamp("fechaEncuesta");
                    if (fe != null) item.setFechaEncuesta(fe.toLocalDateTime());

                    lista.add(item);
                }
            }
        }
        return lista;
    }

    @Override
    public int registrarEncuesta(Encuesta encuesta, String identificador) throws SQLException {
        String sql = "{call sp_registrar_encuesta(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, encuesta.getIdInscripcion());
            setNullableString(cs, 2, identificador);
            cs.setInt(3, encuesta.getPuntajeContenido());
            cs.setInt(4, encuesta.getPuntajePonentes());
            cs.setInt(5, encuesta.getPuntajeOrganizacion());
            cs.setInt(6, encuesta.getPuntajeEspacio());
            setNullableString(cs, 7, encuesta.getComentario());
            cs.registerOutParameter(8, Types.INTEGER);

            cs.execute();
            return cs.getInt(8);
        }
    }

    private CatalogoEvento mapearCatalogoEvento(ResultSet rs) throws SQLException {
        CatalogoEvento ev = new CatalogoEvento();
        ev.setIdEvento(rs.getString("idEvento"));
        ev.setNombre(rs.getString("nombre"));
        ev.setDescripcion(rs.getString("descripcion"));
        ev.setTipoEvento(rs.getString("tipoEvento"));
        ev.setTipoModalidad(rs.getString("tipoModalidad"));
        ev.setEstado(rs.getString("estado"));

        Date d = rs.getDate("fecha");
        if (d != null) ev.setFecha(d.toLocalDate());

        Time hi = rs.getTime("horaInicio");
        if (hi != null) ev.setHoraInicio(hi.toLocalTime());

        Time hf = rs.getTime("horaFin");
        if (hf != null) ev.setHoraFin(hf.toLocalTime());

        ev.setIdEspacio(rs.getInt("idEspacio"));
        ev.setEspacio(rs.getString("espacio"));
        ev.setUbicacion(rs.getString("ubicacion"));
        ev.setIdOrganizador(rs.getInt("idOrganizador"));
        ev.setOrganizador(rs.getString("organizador"));
        ev.setFacultad(rs.getString("facultad"));
        ev.setCapacidad(rs.getInt("capacidad"));
        ev.setCantidadInscritos(rs.getInt("cantidadInscritos"));
        ev.setVacantesDisponibles(rs.getInt("vacantesDisponibles"));
        return ev;
    }

    private void setNullableString(CallableStatement cs, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            cs.setNull(index, Types.VARCHAR);
        } else {
            cs.setString(index, value.trim());
        }
    }
}
