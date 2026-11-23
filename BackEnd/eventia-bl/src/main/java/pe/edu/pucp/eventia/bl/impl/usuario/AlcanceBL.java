package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.dao.impl.usuario.AlcanceDAOImpl;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.util.Set;

public final class AlcanceBL {

    private static final AlcanceDAOImpl DAO = new AlcanceDAOImpl();

    private AlcanceBL() {
    }

    public static void exigirDireccion(CuentaEventia cuenta, int idDireccion) {
        if (!cuenta.tieneRolAutoridad() || !DAO.autoridadGestionaDireccion(cuenta.idAsistente(), idDireccion)) {
            throw new AccesoDenegadoException("Solo la autoridad a cargo de esta direccion puede gestionarla.");
        }
    }

    public static boolean puedeGestionarDireccion(CuentaEventia cuenta, int idDireccion) {
        return cuenta.tieneRolAutoridad() && DAO.autoridadGestionaDireccion(cuenta.idAsistente(), idDireccion);
    }

    public static boolean autoridadSupervisaOficina(CuentaEventia cuenta, int idOficina) {
        return cuenta.tieneRolAutoridad() && DAO.autoridadDeOficina(cuenta.idAsistente(), idOficina);
    }

    public static boolean administraOficina(CuentaEventia cuenta, int idOficina) {
        return cuenta.tieneRolAdministrador() && DAO.administraOficina(cuenta.idAsistente(), idOficina);
    }

    public static Set<String> eventosQueAdministra(CuentaEventia cuenta) {
        return cuenta.tieneRolAdministrador() ? DAO.eventosDeAdministrador(cuenta.idAsistente()) : Set.of();
    }

    public static Set<Integer> oficinasDeAdministrador(int idAdministrador) {
        return DAO.oficinasDeAdministrador(idAdministrador);
    }

    public static Set<Integer> oficinasDeAutoridad(int idAutoridad) {
        return DAO.oficinasDeAutoridad(idAutoridad);
    }

    public static Set<String> eventosQueSupervisa(CuentaEventia cuenta) {
        return cuenta.tieneRolAutoridad() ? DAO.eventosDeAutoridad(cuenta.idAsistente()) : Set.of();
    }

    public static void exigirAdministradorDeOficina(CuentaEventia cuenta, int idOficina) {
        if (administraOficina(cuenta, idOficina)) {
            return;
        }
        throw new AccesoDenegadoException("Solo el administrador de esta oficina puede gestionarla y gestionar sus espacios.");
    }

    public static void exigirEspacio(CuentaEventia cuenta, int idEspacio) {
        exigirAdministradorDeOficina(cuenta, oficinaDe(idEspacio));
    }

    public static void exigirBloqueo(CuentaEventia cuenta, int idBloqueo) {
        int idEspacio = DAO.espacioDelBloqueo(idBloqueo);
        if (idEspacio < 0) {
            throw new NoEncontradoException("No existe el bloqueo con ID " + idBloqueo + ".");
        }
        exigirEspacio(cuenta, idEspacio);
    }

    public static void exigirInventario(CuentaEventia cuenta, int idEspacio) {
        int idOficina = oficinaDe(idEspacio);
        if (cuenta.tieneRolAdministrador() && DAO.administraOficina(cuenta.idAsistente(), idOficina)) {
            return;
        }
        throw new AccesoDenegadoException(
                "Solo el administrador de la oficina a cargo de este espacio puede gestionar su inventario.");
    }

    private static int oficinaDe(int idEspacio) {
        int idOficina = DAO.oficinaDelEspacio(idEspacio);
        if (idOficina < 0) {
            throw new NoEncontradoException("No existe el espacio con ID " + idEspacio + ".");
        }
        return idOficina;
    }
}
