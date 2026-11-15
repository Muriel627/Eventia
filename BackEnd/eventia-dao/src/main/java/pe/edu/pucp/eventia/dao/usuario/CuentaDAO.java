package pe.edu.pucp.eventia.dao.usuario;

import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.sql.SQLException;
import java.util.List;

/**
 * Consultas sobre la vista vw_cuenta: una persona con su categoria y sus
 * roles en Eventia. La usan el inicio de sesion (RF-01) y la gestion de
 * usuarios (RF-02).
 */
public interface CuentaDAO {

    /** Busca por codigo PUCP o por correo (las organizaciones entran con su correo). */
    CuentaEventia buscarPorIdentificador(String identificador) throws SQLException;

    CuentaEventia buscarPorId(int idAsistente) throws SQLException;

    List<CuentaEventia> listar() throws SQLException;

    /** Personas activas que aun no administran ninguna oficina. */
    List<CuentaEventia> listarCandidatosAdministrador() throws SQLException;

    /**
     * Crea las filas de AUTORIDAD u ORGANIZADOR que correspondan a la
     * categoria de la persona (sp_sincronizar_roles_asistente).
     */
    void sincronizarRoles(int idAsistente) throws SQLException;

    /** La direccion pasa a tener a esta Autoridad (una sola por direccion): sp_asignar_autoridad_direccion. */
    void asignarAutoridadDireccion(int idDireccion, int idAutoridad) throws SQLException;

    /** Registra el ultimo acceso en USUARIO (la crea en el primer ingreso). */
    void registrarAcceso(int idAsistente) throws SQLException;

    /** Guarda el rol que informo la API de la PUCP en el ultimo login (sp_actualizar_rol_externo). */
    void actualizarRolExterno(int idAsistente, String rolExterno) throws SQLException;
}