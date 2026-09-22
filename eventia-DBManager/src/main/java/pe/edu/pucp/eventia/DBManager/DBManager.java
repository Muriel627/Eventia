package pe.edu.pucp.eventia.DBManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DBManager {
    private String host;
    private int port;
    private String esquema;
    private String usuario;
    private String password;

    private static DBManager instancia;

    // El constructor lee el archivo properties (tu mismo código)
    private DBManager() {
        ResourceBundle db = ResourceBundle.getBundle("db");
        this.host = db.getString("db.host");
        this.port = Integer.parseInt(db.getString("db.puerto"));
        this.esquema = db.getString("db.esquema");
        this.usuario = db.getString("db.usuario");
        this.password = db.getString("db.password");
    }

    public static DBManager getInstance() {
        if (instancia == null) {
            instancia = new DBManager();
        }
        return instancia;
    }

    public Connection getConnection() {
        Connection connection = null;
        String url = "jdbc:mysql://" + host + ":" + port + "/" + esquema;

        try {
            connection = DriverManager.getConnection(url, usuario, password);
        } catch (SQLException e) {
            System.err.println("Error de conectividad JDBC:");
        }
        return connection;
    }
}