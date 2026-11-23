package pe.edu.pucp.eventia.dao.impl.usuario;

import pe.edu.pucp.eventia.DBManager.DBManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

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

    public Set<String> eventosDeAdministrador(int idAdministrador) {
        return ids("SELECT ev.idEvento FROM EVENTO ev JOIN ESPACIO e ON e.idEspacio = ev.idEspacio"
                + " JOIN ADMINISTRADOR ad ON ad.idOficina = e.idOficina AND ad.idAsistente = ?", idAdministrador);
    }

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
            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) resultado.add(rs.getString(1));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo verificar el alcance del usuario por un problema con la base de datos.", ex);
        }
        return resultado;
    }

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
