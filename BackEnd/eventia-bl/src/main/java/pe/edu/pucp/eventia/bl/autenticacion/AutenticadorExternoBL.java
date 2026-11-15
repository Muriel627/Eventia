package pe.edu.pucp.eventia.bl.autenticacion;

import pe.edu.pucp.eventia.bl.error.BLException;

/** Valida usuario y contrasena contra la API de autenticacion de la PUCP. */
public interface AutenticadorExternoBL {

    /** Datos que devuelve la API cuando el login es correcto. */
    record CuentaExterna(String codigo, String correo, String nombres, String apellidoPaterno,
                         String apellidoMaterno, String categoria, String descripcion) { }

    /**
     * @throws pe.edu.pucp.eventia.bl.error.ValidacionException si faltan usuario o contrasena
     * @throws pe.edu.pucp.eventia.bl.error.NoAutenticadoException si la API rechaza las credenciales
     * @throws pe.edu.pucp.eventia.bl.error.ServicioExternoException si la API no responde
     */
    CuentaExterna autenticar(String usuario, String contrasena) throws BLException;
}
