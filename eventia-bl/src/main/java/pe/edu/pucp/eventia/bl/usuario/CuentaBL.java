package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.util.List;

/**
 * Inicio de sesion (RF-01) y gestion de usuarios (RF-02).
 * Trabaja con CuentaEventia: la persona con su categoria y sus roles.
 */
public interface CuentaBL {

    /** Valida credenciales con el autenticador PUCP y devuelve la cuenta en Eventia. */
    CuentaEventia iniciarSesion(String identificador, String contrasena) throws BLException;

    List<CuentaEventia> listar(String texto, String rol) throws BLException;

    CuentaEventia obtener(int idAsistente) throws BLException;

    List<CuentaEventia> listarCandidatosAdministrador() throws BLException;

    CuentaEventia registrar(Asistente asistente) throws BLException;

    CuentaEventia actualizar(Asistente asistente) throws BLException;

    /** Baja logica (INACTIVO) o reactivacion (ACTIVO). */
    CuentaEventia cambiarEstado(int idAsistente, boolean activo) throws BLException;
}