package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 * Alcance de cada rol sobre la estructura institucional:
 *   Direccion 1--1 Autoridad (una Autoridad puede tener varias direcciones)
 *   Direccion 1--N Oficinas, Oficina 1--1 Administrador (un Administrador puede tener varias oficinas),
 *   Oficina 1--N Espacios.
 * Una direccion que todavia no tiene autoridad asignada la puede gestionar cualquier Autoridad
 * (si no, nadie podria asignarla); lo mismo una oficina que no esta en ninguna direccion.
 * Si la consulta falla se lanza IllegalStateException: jamas se concede ni se niega por un error.
 */
public class AlcanceDAOImpl {

    public boolean autoridadGestionaDireccion(int idAutoridad, int idDireccion) {
        return existe("SELECT 1 FROM DIRECCION WHERE idDireccion = ? AND (idAutoridad = ? OR idAutoridad IS NULL)",
                idDireccion, idAutoridad);
    }

    public boolean autoridadGestionaOficina(int idAutoridad, int idOficina) {
        return existe("SELECT 1 FROM OFICINA o WHERE o.idOficina = ? AND ("
                + " NOT EXISTS (SELECT 1 FROM DIRECCION_OFICINA x WHERE x.idOficina = o.idOficina)"
                + " OR EXISTS (SELECT 1 FROM DIRECCION_OFICINA dof JOIN DIRECCION d ON d.idDireccion = dof.idDireccion"
                + "             WHERE dof.idOficina = o.idOficina AND (d.idAutoridad = ? OR d.idAutoridad IS NULL)))",
                idOficina, idAutoridad);
    }

    /** Estricto: la oficina esta en una direccion que tiene a esta autoridad a cargo (no vale "direccion sin asignar"). */
    public boolean autoridadDeOficina(int idAutoridad, int idOficina) {
        return existe("SELECT 1 FROM DIRECCION_OFICINA dof JOIN DIRECCION d ON d.idDireccion = dof.idDireccion"
                + " WHERE dof.idOficina = ? AND d.idAutoridad = ?", idOficina, idAutoridad);
    }

    public boolean administraOficina(int idAdministrador, int idOficina) {
        return existe("SELECT 1 FROM ADMINISTRADOR WHERE idAsistente = ? AND idOficina = ?", idAdministrador, idOficina);
    }

    public Set<Integer> oficinasDeAdministrador(int idAdministrador) {
        Set<Integer> set = new HashSet<>();
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement("SELECT idOficina FROM ADMINISTRADOR WHERE idAsistente = ?")) {
            ps.setInt(1, idAdministrador);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(rs.getInt(1));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo verificar el alcance del usuario por un problema con la base de datos.", ex);
        }
        return set;
    }

    public Set<Integer> oficinasDeAutoridad(int idAutoridad) {
        Set<Integer> set = new HashSet<>();
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT dof.idOficina FROM DIRECCION_OFICINA dof JOIN DIRECCION d ON d.idDireccion = dof.idDireccion WHERE d.idAutoridad = ?")) {
            ps.setInt(1, idAutoridad);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(rs.getInt(1));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo verificar el alcance del usuario por un problema con la base de datos.", ex);
        }
        return set;
    }

    /**
     * Eventos cuyo espacio es de una oficina que administra esta persona (mismo criterio que
     * sp_administrador_puede_aprobar). Una sola consulta: cada conexion a la RDS tarda, no se puede consultar fila por fila.
     */
    public Set<String> eventosDeAdministrador(int idAdministrador) {
        return ids("SELECT ev.idEvento FROM EVENTO ev JOIN ESPACIO e ON e.idEspacio = ev.idEspacio"
                + " JOIN ADMINISTRADOR ad ON ad.idOficina = e.idOficina AND ad.idAsistente = ?", idAdministrador);
    }

    /**
     * Eventos cuyo espacio esta en una direccion de esta autoridad; si la direccion no tiene autoridad asignada,
     * de cualquiera (mismo criterio que sp_autoridad_puede_aprobar).
     */
    public Set<String> eventosDeAutoridad(int idAutoridad) {
        String dir = " FROM DIRECCION_OFICINA dof JOIN DIRECCION d ON d.idDireccion = dof.idDireccion"
                + " WHERE dof.idOficina = e.idOficina";
        return ids("SELECT ev.idEvento FROM EVENTO ev JOIN ESPACIO e ON e.idEspacio = ev.idEspacio"
                + " WHERE NOT EXISTS (SELECT 1" + dir + " AND d.idAutoridad IS NOT NULL)"
                + " OR EXISTS (SELECT 1" + dir + " AND d.idAutoridad = ?)", idAutoridad);
    }

    private Set<String> ids(String sql, int parametro) {
        Set<String> resultado = new HashSet<>();
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            // La consulta de autoridad tiene un solo "?"; la de administrador, tambien.
            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultado.add(rs.getString(1));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo verificar el alcance del usuario por un problema con la base de datos.", ex);
        }
        return resultado;
    }

    /** Oficina duena del espacio, o -1 si el espacio no existe. */
    public int oficinaDelEspacio(int idEspacio) {
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement("SELECT idOficina FROM ESPACIO WHERE idEspacio = ?")) {
            ps.setInt(1, idEspacio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo verificar el alcance del usuario por un problema con la base de datos.", ex);
        }
    }

    /** Espacio al que pertenece el bloqueo de mantenimiento, o -1 si el bloqueo no existe. */
    public int espacioDelBloqueo(int idBloqueo) {
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement("SELECT idEspacio FROM BLOQUEO_MANTENIMIENTO WHERE idBloqueo = ?")) {
            ps.setInt(1, idBloqueo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo verificar el alcance del usuario por un problema con la base de datos.", ex);
        }
    }

    private boolean existe(String sql, int a, int b) {
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a);
            ps.setInt(2, b);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo verificar el alcance del usuario por un problema con la base de datos.", ex);
        }
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos.");
        }
        return con;
    }
}
