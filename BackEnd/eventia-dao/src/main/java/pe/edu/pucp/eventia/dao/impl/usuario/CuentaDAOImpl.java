package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.usuario.CuentaDAO;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CuentaDAOImpl implements CuentaDAO {

    @Override
    public CuentaEventia buscarPorIdentificador(String identificador) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_obtener_cuenta_por_identificador(?)}")) {
            cs.setString(1, identificador.trim());
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public CuentaEventia buscarPorId(int idAsistente) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_obtener_cuenta_por_id(?)}")) {
            cs.setInt(1, idAsistente);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<CuentaEventia> listar() throws SQLException {
        return listarCon("{call sp_listar_cuentas()}");
    }

    @Override
    public List<CuentaEventia> listarCandidatosAdministrador() throws SQLException {
        return listarCon("{call sp_listar_candidatos_administrador()}");
    }

    @Override
    public void sincronizarRoles(int idAsistente) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_sincronizar_roles_asistente(?)}")) {
            cs.setInt(1, idAsistente);
            cs.execute();
        }
    }

    @Override
    public void asignarAutoridadDireccion(int idDireccion, int idAutoridad) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_asignar_autoridad_direccion(?,?)}")) {
            cs.setInt(1, idDireccion);
            cs.setInt(2, idAutoridad);
            cs.execute();
        }
    }

    @Override
    public void registrarAcceso(int idAsistente) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_registrar_acceso(?)}")) {
            cs.setInt(1, idAsistente);
            cs.execute();
        }
    }

    @Override
    public void actualizarRolExterno(int idAsistente, String rolExterno) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_actualizar_rol_externo(?,?)}")) {
            cs.setInt(1, idAsistente);
            cs.setString(2, rolExterno);
            cs.execute();
        }
    }

    private List<CuentaEventia> listarCon(String sql) throws SQLException {
        List<CuentaEventia> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    private static CuentaEventia mapRow(ResultSet rs) throws SQLException {
        int idOficina = rs.getInt("idOficina");
        Integer oficina = rs.wasNull() ? null : idOficina;
        Timestamp acceso = rs.getTimestamp("fechaUltimoAcceso");
        return new CuentaEventia(
                rs.getInt("idAsistente"),
                rs.getString("codigoPUCP"),
                rs.getString("correoElectronico"),
                rs.getString("nombres"),
                rs.getString("apellidoPaterno"),
                rs.getString("apellidoMaterno"),
                rs.getString("documentoIdentidad"),
                rs.getString("tipoCuenta"),
                rs.getString("cargo"),
                rs.getString("categoria"),
                rs.getInt("nivelPrioridad"),
                rs.getString("esActivo"),
                rs.getString("organizacion"),
                rs.getBoolean("femenino"),
                oficina,
                rs.getString("oficina"),
                rs.getBoolean("esAutoridad"),
                rs.getBoolean("esOrganizador"),
                acceso == null ? null : acceso.toLocalDateTime(),
                rs.getString("rolExterno"));
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y los datos de db.properties.");
        }
        return con;
    }
}