package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.usuario.OrganizadorDAO;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Organizador;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrganizadorDAOImpl implements OrganizadorDAO {

    @Override
    public Organizador save(Organizador entidad) {
        // El idAsistente ya debe existir en ASISTENTE (creado antes con
        // AsistenteDAO.save()); aquí solo se agrega la fila en ORGANIZADOR.
        String sql = "{CALL sp_insertar_organizador(?,?,?,?)}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, entidad.getIdAsistente());
            stmt.setString(2, entidad.getCargo());
            stmt.setString(3, String.valueOf(entidad.getTelefonoContacto()));
            stmt.setString(4, entidad.getDescripcion());
            stmt.executeUpdate();
            return entidad;

        } catch (SQLException e) {
            System.err.println("Error al insertar organizador: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Organizador update(Organizador entidad) {
        // Solo actualiza los datos propios del rol. Los datos personales se
        // modifican con AsistenteDAO.update().
        String sql = "{CALL sp_modificar_organizador(?,?,?,?,?)}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, entidad.getIdAsistente());
            stmt.setString(2, entidad.getCargo());
            stmt.setString(3, String.valueOf(entidad.getTelefonoContacto()));
            stmt.setString(4, entidad.getDescripcion());
            stmt.setBoolean(5, entidad.isTieneOportunidad());
            stmt.executeUpdate();
            return entidad;

        } catch (SQLException e) {
            System.err.println("Error al modificar organizador: " + e.getMessage());
            return null;
        }
    }

    /** Solo quita el rol de organizador; el Asistente base se conserva. */
    @Override
    public boolean remove(Integer id) {
        String sql = "{CALL sp_eliminar_organizador(?)}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar organizador: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Organizador load(Integer id) {
        String sql = "{CALL sp_obtener_organizador_por_id(?)}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar organizador: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Organizador> listAll() {
        List<Organizador> lista = new ArrayList<>();
        String sql = "{CALL sp_listar_organizadores()}";
        try (Connection conexion = conectar();
             CallableStatement stmt = conexion.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar organizadores: " + e.getMessage());
        }
        return lista;
    }

    private Organizador mapearFila(ResultSet rs) throws SQLException {
        Organizador organizador = new Organizador(
                rs.getInt("idAsistente"),
                rs.getString("documentoIdentidad"),
                rs.getString("codigoPUCP"),
                rs.getString("nombres"),
                rs.getString("apellidoPaterno"),
                rs.getString("apellidoMaterno"),
                rs.getString("correoElectronico"),
                TipoEstado.valueOf(rs.getString("esActivo")),
                CategoriaUsuario.valueOf(rs.getString("categoriaUsuario")),
                rs.getString("cargo"),
                parsearTelefono(rs.getString("telefonoContacto")),
                rs.getString("descripcion")
        );
        organizador.setTieneOportunidad(rs.getBoolean("tieneOportunidad"));
        return organizador;
    }

    @Override
    public pe.edu.pucp.eventia.model.usuario.HistorialOrganizador obtenerHistorial(int idOrganizador) {
        pe.edu.pucp.eventia.model.usuario.HistorialOrganizador historial = new pe.edu.pucp.eventia.model.usuario.HistorialOrganizador();
        String sql = "{CALL sp_historial_organizador(?)}";
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idOrganizador);
            boolean tieneResultados = cs.execute();
            if (tieneResultados) {
                try (ResultSet rs1 = cs.getResultSet()) {
                    if (rs1.next()) {
                        historial.setIdOrganizador(rs1.getInt("idOrganizador"));
                        historial.setNombre(rs1.getString("nombre"));
                        historial.setCargo(rs1.getString("cargo"));
                        historial.setCorreo(rs1.getString("correo"));
                        historial.setDescripcion(rs1.getString("descripcion"));
                        historial.setCategoria(rs1.getString("categoria"));
                        historial.setNivelPrioridad(rs1.getInt("nivelPrioridad"));
                        historial.setTieneOportunidad(rs1.getBoolean("tieneOportunidad"));
                        historial.setEventosOrganizados(rs1.getInt("eventosOrganizados"));
                        historial.setEventosTerminados(rs1.getInt("eventosTerminados"));
                        historial.setActasEvaluadas(rs1.getInt("actasEvaluadas"));
                        historial.setIncidentesRegistrados(rs1.getInt("incidentesRegistrados"));
                        historial.setRatingTotal(rs1.getDouble("ratingTotal"));
                    } else {
                        return null;
                    }
                }
            }
            if (cs.getMoreResults()) {
                try (ResultSet rs2 = cs.getResultSet()) {
                    while (rs2.next()) {
                        pe.edu.pucp.eventia.model.usuario.HistorialOrganizador.EventoHistorial ev =
                                new pe.edu.pucp.eventia.model.usuario.HistorialOrganizador.EventoHistorial();
                        ev.setIdEvento(rs2.getString("idEvento"));
                        ev.setNombreEvento(rs2.getString("nombreEvento"));
                        ev.setTipoEvento(rs2.getString("tipoEvento"));
                        ev.setTipoModalidad(rs2.getString("tipoModalidad"));
                        ev.setEstado(rs2.getString("estado"));
                        java.sql.Date d = rs2.getDate("fecha");
                        if (d != null) ev.setFecha(d.toString());
                        java.sql.Time hi = rs2.getTime("horaInicio");
                        if (hi != null) ev.setHoraInicio(hi.toString());
                        java.sql.Time hf = rs2.getTime("horaFin");
                        if (hf != null) ev.setHoraFin(hf.toString());
                        ev.setEspacio(rs2.getString("espacio"));
                        ev.setIdActa(rs2.getString("idActa"));
                        ev.setPuntaje(rs2.getInt("puntaje"));
                        ev.setHuboDanios(rs2.getBoolean("huboDanios"));
                        ev.setDetalleDanios(rs2.getString("detalleDanios"));
                        ev.setEstadoEquipamientoFinal(rs2.getString("estadoEquipamientoFinal"));
                        ev.setComentarios(rs2.getString("comentarios"));
                        historial.getEventos().add(ev);
                    }
                }
            }
            return historial;
        } catch (SQLException e) {
            System.err.println("Error al obtener historial de organizador: " + e.getMessage());
            return null;
        }
    }

    @Override
    public pe.edu.pucp.eventia.model.usuario.HistorialOrganizador obtenerHistorialPorIdentificador(String identificador) {
        if (identificador == null || identificador.isBlank()) return null;
        try {
            int id = Integer.parseInt(identificador.trim());
            return obtenerHistorial(id);
        } catch (NumberFormatException ignored) {
            // Buscar por nombre, unidad, codigo o correo
            String sql = "SELECT a.idAsistente FROM ASISTENTE a " +
                         "JOIN ORGANIZADOR org ON a.idAsistente = org.idAsistente " +
                         "WHERE a.codigoPUCP = ? OR a.correoElectronico = ? OR org.unidad = ? " +
                         "OR CONCAT(a.nombres, ' ', a.apellidoPaterno) = ? " +
                         "OR a.nombres = ? LIMIT 1";
            try (Connection con = conectar();
                 java.sql.PreparedStatement ps = con.prepareStatement(sql)) {
                String val = identificador.trim();
                ps.setString(1, val);
                ps.setString(2, val);
                ps.setString(3, val);
                ps.setString(4, val);
                ps.setString(5, val);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return obtenerHistorial(rs.getInt(1));
                    }
                }
            } catch (SQLException e) {
                System.err.println("Error buscando organizador por identificador: " + e.getMessage());
            }
            return null;
        }
    }

    // telefonoContacto es NULL-able en la BD; parseInt(null) reventaría.
    private int parsearTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) return 0;
        try {
            return Integer.parseInt(telefono.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y db.properties.");
        }
        return con;
    }
}