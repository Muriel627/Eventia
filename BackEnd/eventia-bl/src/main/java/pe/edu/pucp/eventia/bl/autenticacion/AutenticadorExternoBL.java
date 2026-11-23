package pe.edu.pucp.eventia.bl.autenticacion;

import pe.edu.pucp.eventia.bl.error.BLException;

public interface AutenticadorExternoBL {

    record CuentaExterna(String codigo, String correo, String nombres, String apellidoPaterno,
                         String apellidoMaterno, String categoria, String descripcion) { }

    CuentaExterna autenticar(String usuario, String contrasena) throws BLException;
}
