package pe.edu.pucp.eventia.dao.impl.notificacion;

import pe.edu.pucp.eventia.DBManager.DBManager;
import pe.edu.pucp.eventia.dao.notificacion.BandejaNotificacionDAO;
import pe.edu.pucp.eventia.model.notificacion.NotificacionBandeja;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BandejaNotificacionDAOImpl implements BandejaNotificacionDAO {

    @Override
    public List<NotificacionBandeja> listar(String identificador, String rol) throws SQLException {
        return leer("{call sp_listar_notificaciones_de(?, ?)}", identificador, rol, null);
    }

    @Override
    public List<NotificacionBandeja> listarRecientes(String identificador, String rol, int limite) throws SQLException {
        return leer("{call sp_listar_notificaciones_recientes(?, ?, ?)}", identificador, rol, limite);
    }

    private List<NotificacionBandeja> leer(String sql, String identificador, String rol, Integer limite) throws SQLException {
        List<NotificacionBandeja> lista = new ArrayList<>();
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, identificador);
            cs.setString(2, rol);
            if (limite != null) {
                cs.setInt(3, limite);
            }
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(new NotificacionBandeja(
                            rs.getInt("idNotificacion"),
                            rs.getString("asunto"),
                            rs.getString("mensaje"),
                            fechaHora(rs.getTimestamp("fechaEnvio")),
                            rs.getString("estadoNotificacion"),
                            rs.getString("idEvento"),
                            rs.getString("enlace"),
                            rs.getString("icono"),
                            fechaHora(rs.getTimestamp("fechaLectura"))));
                }
            }
        }
        return lista;
    }

    @Override
    public int contarNoLeidas(String identificador, String rol) throws SQLException {
        return enteroDeRol("{call sp_contar_notificaciones_no_leidas(?, ?)}", "cantidad", identificador, rol);
    }

    @Override
    public boolean marcarLeida(int idNotificacion, String identificador) throws SQLException {
        return enteroDe("{call sp_marcar_notificacion_leida_de(?, ?)}", "filas", identificador, idNotificacion) > 0;
    }

    @Override
    public int marcarTodasLeidas(String identificador, String rol) throws SQLException {
        return enteroDeRol("{call sp_marcar_todas_notificaciones_leidas(?, ?)}", "filas", identificador, rol);
    }

    @Override
    public boolean eliminar(int idNotificacion, String identificador) throws SQLException {
        return enteroDe("{call sp_eliminar_notificacion_de(?, ?)}", "filas", identificador, idNotificacion) > 0;
    }

    @Override
    public void notificar(int idDestinatario, String asunto, String mensaje, String idEvento,
                          String enlace, String icono, String rol) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall("{call sp_notificar(?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, idDestinatario);
            cs.setString(2, asunto);
            cs.setString(3, mensaje);
            setTextoONull(cs, 4, idEvento);
            setTextoONull(cs, 5, enlace);
            setTextoONull(cs, 6, icono);
            setTextoONull(cs, 7, rol);
            cs.execute();
        }
    }

    /** Igual que enteroDe, para los procedimientos que reciben (identificador, rol). */
    private static int enteroDeRol(String sql, String columna, String identificador, String rol) throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, identificador);
            cs.setString(2, rol);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? rs.getInt(columna) : 0;
            }
        }
    }

    /**
     * Ejecuta un procedimiento que devuelve un unico numero. Si se pasa
     * idNotificacion, va como primer parametro y el identificador como segundo.
     */
    private static int enteroDe(String sql, String columna, String identificador, Integer idNotificacion)
            throws SQLException {
        try (Connection con = conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            if (idNotificacion == null) {
                cs.setString(1, identificador);
            } else {
                cs.setInt(1, idNotificacion);
                cs.setString(2, identificador);
            }
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? rs.getInt(columna) : 0;
            }
        }
    }

    private static java.time.LocalDateTime fechaHora(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }

    private static void setTextoONull(CallableStatement cs, int indice, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            cs.setNull(indice, Types.VARCHAR);
        } else {
            cs.setString(indice, valor.trim());
        }
    }

    private static Connection conectar() throws SQLException {
        Connection con = DBManager.getInstance().getConnection();
        if (con == null) {
            throw new SQLException("No hay conexion con la base de datos. Revise que MySQL este encendido y los datos de db.properties.");
        }
        return con;
    }
}
