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

    /** Resultado de un login correcto: la cuenta y el token de sesion que debe enviar en cada peticion. */
    record SesionIniciada(CuentaEventia cuenta, String token) { }

    /**
     * Valida las credenciales con la API de la PUCP, crea o actualiza la cuenta en Eventia
     * (sincronizacion) y abre una sesion.
     *
     * @throws pe.edu.pucp.eventia.bl.error.ValidacionException si faltan datos (400)
     * @throws pe.edu.pucp.eventia.bl.error.NoAutenticadoException si las credenciales no son validas (401)
     * @throws pe.edu.pucp.eventia.bl.error.AccesoDenegadoException si la cuenta esta desactivada (403)
     * @throws pe.edu.pucp.eventia.bl.error.ServicioExternoException si la API de la PUCP no responde (503)
     */
    SesionIniciada iniciarSesion(String identificador, String contrasena) throws BLException;

    /** Cuenta dueña del token, siempre leida de la base (asi un cambio de rol o una baja se nota al instante). */
    CuentaEventia autenticarToken(String token) throws BLException;

    void cerrarSesion(String token);

    List<CuentaEventia> listar(String texto, String rol) throws BLException;

    CuentaEventia obtener(int idAsistente) throws BLException;

    List<CuentaEventia> listarCandidatosAdministrador() throws BLException;

    /** Crea la cuenta siempre ACTIVA, sin importar el estado que venga en el cuerpo. */
    CuentaEventia registrar(Asistente asistente) throws BLException;

    /**
     * Modifica los datos personales y la categoria. El estado NO cambia aqui: se usa cambiarEstado.
     * Nadie puede cambiar su propia categoria (evita autoascensos y que un administrador se quite el acceso).
     *
     * @param idActor cuenta que hace el cambio (la autenticada)
     * @throws pe.edu.pucp.eventia.bl.error.AccesoDenegadoException si intenta cambiar su propia categoria (403)
     */
    CuentaEventia actualizar(Asistente asistente, int idActor) throws BLException;

    /**
     * Deja a esta Autoridad a cargo de la direccion (una direccion tiene una sola autoridad; una autoridad puede
     * tener varias direcciones). 400 si la persona no es Autoridad o la direccion no existe.
     */
    CuentaEventia asignarDireccion(int idAsistente, int idDireccion) throws BLException;

    /** Baja logica (INACTIVO) o reactivacion (ACTIVO). Nadie puede desactivar su propia cuenta. */
    CuentaEventia cambiarEstado(int idAsistente, boolean activo, int idActor) throws BLException;
}
