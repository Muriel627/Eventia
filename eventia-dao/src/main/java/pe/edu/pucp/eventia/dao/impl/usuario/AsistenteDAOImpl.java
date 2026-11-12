package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.usuario.AsistenteDAO;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoCuenta;
import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AsistenteDAOImpl implements AsistenteDAO {

    private static final Logger LOG = Logger.getLogger(AsistenteDAOImpl.class.getName());

    /**
     * Ninguna operacion devuelve "vacio/null/false" para ocultar un fallo de la base:
     *  - dato invalido o duplicado (SQLSTATE 45000 de los SP, 23000 UNIQUE/FK) -> IllegalArgumentException
     *    con el motivo (la API responde 400);
     *  - cualquier otra falla (base caida, SQL roto) -> IllegalStateException (la API responde 500).
     * "No existe" se reserva para cuando la consulta SI funciono y no hubo fila.
     */
    private static RuntimeException fallo(String accion, SQLException e) {
        LOG.log(Level.SEVERE, "Error al " + accion + " (SQLState " + e.getSQLState() + ")", e);
        String estado = e.getSQLState();
        if ("45000".equals(estado)) {
            return new IllegalArgumentException(e.getMessage(), e);
        }
        if ("23000".equals(estado)) {
            return new IllegalArgumentException("Ya existe un usuario con ese documento, codigo PUCP o correo.", e);
        }
        return new IllegalStateException("No se pudo " + accion + " por un problema con la base de datos. Intente nuevamente.", e);
    }

    @Override
    public Asistente save(Asistente entidad) {
        String sql = "{CALL sp_insertar_asistente(?,?,?,?,?,?,?,?,?,?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, entidad.getDocumentoIdentidad());
            stmt.setString(2, entidad.getCodigoPUCP());
            stmt.setString(3, entidad.getNombres());
            stmt.setString(4, entidad.getApellidoPaterno());
            stmt.setString(5, entidad.getApellidoMaterno());
            stmt.setString(6, entidad.getCorreoElectronico());
            stmt.setString(7, entidad.getEsActivo().name());
            stmt.setString(8, entidad.getCategoriaUsuario().name());
            stmt.setString(9, entidad.getTipoCuenta() == null ? null : entidad.getTipoCuenta().name());
            if (entidad.getFemenino() == null) stmt.setNull(10, java.sql.Types.TINYINT);
            else stmt.setBoolean(10, entidad.getFemenino());

            boolean exitoso = stmt.execute();
            if (exitoso) {
                try (ResultSet rs = stmt.getResultSet()) {
                    if (rs.next()) {
                        entidad.setIdAsistente(rs.getInt("idAsistente"));
                    }
                }
            }
        } catch (SQLException e) {
            throw fallo("registrar al asistente", e);
        }
        return entidad;
    }

    @Override
    public Asistente update(Asistente entidad) {
        String sql = "{CALL sp_modificar_asistente(?,?,?,?,?,?,?,?,?,?,?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, entidad.getIdAsistente());
            stmt.setString(2, entidad.getDocumentoIdentidad());
            stmt.setString(3, entidad.getCodigoPUCP());
            stmt.setString(4, entidad.getNombres());
            stmt.setString(5, entidad.getApellidoPaterno());
            stmt.setString(6, entidad.getApellidoMaterno());
            stmt.setString(7, entidad.getCorreoElectronico());
            stmt.setString(8, entidad.getEsActivo().name());
            stmt.setString(9, entidad.getCategoriaUsuario().name());
            stmt.setString(10, entidad.getTipoCuenta() == null ? null : entidad.getTipoCuenta().name());
            if (entidad.getFemenino() == null) stmt.setNull(11, java.sql.Types.TINYINT);
            else stmt.setBoolean(11, entidad.getFemenino());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw fallo("guardar los cambios del usuario", e);
        }
        return entidad;
    }

    @Override
    public boolean remove(Integer id) {
        String sql = "{CALL sp_eliminar_asistente(?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, id);
            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            throw fallo("dar de baja al asistente", e);
        }
    }

    @Override
    public Asistente load(Integer id) {
        String sql = "{CALL sp_obtener_asistente_por_id(?)}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            throw fallo("consultar al asistente", e);
        }
    }

    @Override
    public List<Asistente> listAll() {
        List<Asistente> lista = new ArrayList<>();
        String sql = "{CALL sp_listar_asistentes()}";
        try (Connection conexion = DBManager.getInstance().getConnection();
             CallableStatement stmt = conexion.prepareCall(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            throw fallo("listar a los asistentes", e);
        }
        return lista;
    }

    // Reutilizado por load() y listAll().
    // OJO: CategoriaUsuario.valueOf(...) requiere que la columna "nombre"
    // de CATEGORIA_USUARIO coincida EXACTO con las constantes del enum.
    private Asistente mapearFila(ResultSet rs) throws SQLException {
        Asistente a = new Asistente(
                rs.getInt("idAsistente"),
                rs.getString("documentoIdentidad"),
                rs.getString("codigoPUCP"),
                rs.getString("nombres"),
                rs.getString("apellidoPaterno"),
                rs.getString("apellidoMaterno"),
                rs.getString("correoElectronico"),
                TipoEstado.valueOf(rs.getString("esActivo")),
                CategoriaUsuario.valueOf(rs.getString("categoriaUsuario"))
        );
        String tipo = columnaOpcional(rs, "tipoCuenta");
        if (tipo != null) a.setTipoCuenta(TipoCuenta.valueOf(tipo));
        String fem = columnaOpcional(rs, "femenino");
        if (fem != null) a.setFemenino("1".equals(fem) || "true".equalsIgnoreCase(fem));
        return a;
    }

    // Tolerante: si el procedimiento aun no devuelve la columna (script SQL sin actualizar), devuelve null.
    private static String columnaOpcional(ResultSet rs, String columna) {
        try {
            return rs.getString(columna);
        } catch (SQLException ex) {
            return null;
        }
    }
}