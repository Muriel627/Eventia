package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.util.List;

public interface CuentaBL {

    record SesionIniciada(CuentaEventia cuenta, String token) { }

    SesionIniciada iniciarSesion(String identificador, String contrasena) throws BLException;

    CuentaEventia autenticarToken(String token) throws BLException;

    void cerrarSesion(String token);

    List<CuentaEventia> listar(String texto, String rol) throws BLException;

    CuentaEventia obtener(int idAsistente) throws BLException;

    List<CuentaEventia> listarCandidatosAdministrador() throws BLException;

    CuentaEventia registrar(Asistente asistente) throws BLException;

    CuentaEventia actualizar(Asistente asistente, int idActor) throws BLException;

    CuentaEventia asignarDireccion(int idAsistente, int idDireccion) throws BLException;

    CuentaEventia cambiarEstado(int idAsistente, boolean activo, int idActor) throws BLException;
}
