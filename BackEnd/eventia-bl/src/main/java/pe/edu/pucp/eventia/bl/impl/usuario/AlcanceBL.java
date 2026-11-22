package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.dao.impl.usuario.AlcanceDAOImpl;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.util.Set;

/**
 * Hasta donde llega cada rol (403 si se sale de su alcance):
 *   Autoridad ........ modifica y da de baja las direcciones a su cargo; sus oficinas y los espacios de ellas solo los
 *                      consulta.
 *   Administrador .... modifica y da de baja SUS oficinas y gestiona los espacios de ellas (crear, editar, dar de baja,
 *                      bloquear e inventario).
 *   Nadie registra direcciones ni oficinas nuevas.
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

    /** ¿Esta cuenta puede modificar o dar de baja la direccion? (la muestra la pantalla para habilitar las acciones). */
    public static boolean puedeGestionarDireccion(CuentaEventia cuenta, int idDireccion) {
        return cuenta.tieneRolAutoridad() && DAO.autoridadGestionaDireccion(cuenta.idAsistente(), idDireccion);
    }

    /** Supervisión (solo lectura): ¿esta cuenta es la Autoridad de la dirección a la que pertenece la oficina? */
    public static boolean autoridadSupervisaOficina(CuentaEventia cuenta, int idOficina) {
        return cuenta.tieneRolAutoridad() && DAO.autoridadDeOficina(cuenta.idAsistente(), idOficina);
    }

    /** ¿Es el Administrador de esa oficina? (un administrador puede tener varias oficinas). */
    public static boolean administraOficina(CuentaEventia cuenta, int idOficina) {
        return cuenta.tieneRolAdministrador() && DAO.administraOficina(cuenta.idAsistente(), idOficina);
    }

    /** Eventos de los espacios que administra la cuenta (bandeja "Aprobacion de espacios"); vacio si no es administrador. */
    public static Set<String> eventosQueAdministra(CuentaEventia cuenta) {
        return cuenta.tieneRolAdministrador() ? DAO.eventosDeAdministrador(cuenta.idAsistente()) : Set.of();
    }

    public static Set<Integer> oficinasDeAdministrador(int idAdministrador) {
        return DAO.oficinasDeAdministrador(idAdministrador);
    }

    public static Set<Integer> oficinasDeAutoridad(int idAutoridad) {
        return DAO.oficinasDeAutoridad(idAutoridad);
    }

    /** Eventos de los espacios de las direcciones de la cuenta (bandeja "Visto bueno"); vacio si no es autoridad. */
    public static Set<String> eventosQueSupervisa(CuentaEventia cuenta) {
        return cuenta.tieneRolAutoridad() ? DAO.eventosDeAutoridad(cuenta.idAsistente()) : Set.of();
    }

    /** Oficina y sus espacios: solo el Administrador de esa oficina (la Autoridad solo consulta). */
    public static void exigirAdministradorDeOficina(CuentaEventia cuenta, int idOficina) {
        if (administraOficina(cuenta, idOficina)) {
            return;
        }
        throw new AccesoDenegadoException("Solo el administrador de esta oficina puede gestionarla y gestionar sus espacios.");
    }

    /** Editar, dar de baja o bloquear un espacio: el Administrador de su oficina. */
    public static void exigirEspacio(CuentaEventia cuenta, int idEspacio) {
        exigirAdministradorDeOficina(cuenta, oficinaDe(idEspacio));
    }

    /** Modificar o cancelar un bloqueo de mantenimiento: el Administrador de la oficina del espacio bloqueado. */
    public static void exigirBloqueo(CuentaEventia cuenta, int idBloqueo) {
        int idEspacio = DAO.espacioDelBloqueo(idBloqueo);
        if (idEspacio < 0) {
            throw new NoEncontradoException("No existe el bloqueo con ID " + idBloqueo + ".");
        }
        exigirEspacio(cuenta, idEspacio);
    }

    /** Inventario: solo el Administrador de la oficina duena del espacio (la Autoridad solo consulta). */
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
