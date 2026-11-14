package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.dao.impl.usuario.AlcanceDAOImpl;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

/**
 * Hasta donde llega cada rol (403 si se sale de su alcance):
 *   Autoridad ........ gestiona las direcciones a su cargo, sus oficinas y los espacios de ellas.
 *   Administrador .... edita SUS oficinas y gestiona el inventario de los espacios de SUS oficinas;
 *                      no crea ni modifica direcciones ni espacios.
 */
public final class AlcanceBL {

    private static final AlcanceDAOImpl DAO = new AlcanceDAOImpl();

    private AlcanceBL() {
    }

    public static void exigirDireccion(CuentaEventia cuenta, int idDireccion) {
        if (!cuenta.tieneRolAutoridad() || !DAO.autoridadGestionaDireccion(cuenta.idAsistente(), idDireccion)) {
            throw new AccesoDenegadoException("Solo la autoridad a cargo de esta direccion puede gestionarla.");
        }
    }

    /** Autoridad de la direccion de la oficina o, si se permite, el Administrador de esa oficina. */
    public static void exigirOficina(CuentaEventia cuenta, int idOficina, boolean permitirAdministrador) {
        if (cuenta.tieneRolAutoridad() && DAO.autoridadGestionaOficina(cuenta.idAsistente(), idOficina)) {
            return;
        }
        if (permitirAdministrador && cuenta.tieneRolAdministrador() && DAO.administraOficina(cuenta.idAsistente(), idOficina)) {
            return;
        }
        throw new AccesoDenegadoException(permitirAdministrador
                ? "Solo la autoridad de la direccion o el administrador de esta oficina pueden modificarla."
                : "Solo la autoridad a cargo de la direccion de esta oficina puede gestionarla.");
    }

    /** Supervisión (solo lectura): ¿esta cuenta es Autoridad de la dirección a la que pertenece la oficina? */
    public static boolean autoridadSupervisaOficina(CuentaEventia cuenta, int idOficina) {
        return cuenta.tieneRolAutoridad() && DAO.autoridadGestionaOficina(cuenta.idAsistente(), idOficina);
    }

    /** Crear, editar, dar de baja o bloquear un espacio: la Autoridad de la direccion de su oficina. */
    public static void exigirEspacio(CuentaEventia cuenta, int idEspacio) {
        exigirOficina(cuenta, oficinaDe(idEspacio), false);
    }

    /** Inventario: la Autoridad de la direccion o el Administrador de la oficina duena del espacio. */
    public static void exigirInventario(CuentaEventia cuenta, int idEspacio) {
        int idOficina = oficinaDe(idEspacio);
        if (cuenta.tieneRolAutoridad() && DAO.autoridadGestionaOficina(cuenta.idAsistente(), idOficina)) {
            return;
        }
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
