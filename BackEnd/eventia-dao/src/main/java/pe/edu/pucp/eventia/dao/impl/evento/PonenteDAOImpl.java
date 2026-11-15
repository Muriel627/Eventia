package pe.edu.pucp.eventia.dao.impl.evento;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.evento.PonenteDAO;
import pe.edu.pucp.eventia.model.evento.Ponente;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PonenteDAOImpl implements PonenteDAO {

    @Override
    public List<Ponente> listarPorEvento(String idEvento) throws SQLException {
        List<Ponente> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_listar_ponentes_evento(?)}")) {
            cs.setString(1, idEvento);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public Ponente obtener(int idPonente) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_obtener_ponente(?)}")) {
            cs.setInt(1, idPonente);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public int insertar(Ponente p) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_insertar_ponente(?, ?, ?, ?, ?, ?)}")) {
            cs.setString(1, p.idEvento());
            cs.setString(2, p.nombre());
            cs.setString(3, p.afiliacion());
            cs.setString(4, p.biografia());
            if (p.foto() == null) cs.setNull(5, Types.BLOB); else cs.setBytes(5, p.foto());
            cs.setString(6, p.fotoTipo());
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? rs.getInt("idPonente") : 0;
            }
        }
    }

    @Override
    public void actualizar(Ponente p, boolean quitarFoto) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_actualizar_ponente(?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, p.idPonente());
            cs.setString(2, p.nombre());
            cs.setString(3, p.afiliacion());
            cs.setString(4, p.biografia());
            if (p.foto() == null) cs.setNull(5, Types.BLOB); else cs.setBytes(5, p.foto());
            cs.setString(6, p.fotoTipo());
            cs.setBoolean(7, quitarFoto);
            cs.execute();
        }
    }

    @Override
    public void eliminar(int idPonente) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_eliminar_ponente(?)}")) {
            cs.setInt(1, idPonente);
            cs.execute();
        }
    }

    private static Ponente mapear(ResultSet rs) throws SQLException {
        return new Ponente(
                rs.getInt("idPonente"),
                rs.getString("idEvento"),
                rs.getString("nombre"),
                rs.getString("afiliacion"),
                rs.getString("biografia"),
                rs.getBytes("foto"),
                rs.getString("fotoTipo"));
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y los datos de db.properties.");
        }
        return con;
    }
}
