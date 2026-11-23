package pe.edu.pucp.eventia.dao.usuario;

import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.sql.SQLException;
import java.util.List;


public interface CuentaDAO {

    CuentaEventia buscarPorIdentificador(String identificador) throws SQLException;

    CuentaEventia buscarPorId(int idAsistente) throws SQLException;

    List<CuentaEventia> listar() throws SQLException;

    List<CuentaEventia> listarCandidatosAdministrador() throws SQLException;


    void sincronizarRoles(int idAsistente) throws SQLException;

    void asignarAutoridadDireccion(int idDireccion, int idAutoridad) throws SQLException;

    void registrarAcceso(int idAsistente) throws SQLException;

    void actualizarRolExterno(int idAsistente, String rolExterno) throws SQLException;
}