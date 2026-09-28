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

    private static boolean errorMostrado = false;

    public Connection getConnection() {
        Connection connection = null;
        String url = "jdbc:mysql://" + host + ":" + port + "/" + esquema + "?connectTimeout=800&socketTimeout=800";

        try {
            connection = DriverManager.getConnection(url, usuario, password);
        } catch (SQLException e) {
            if (!errorMostrado) {
                System.err.println("[DBManager] Conexión JDBC no disponible (" + host + ":" + port + "/" + esquema + "). Operando con repositorio en memoria.");
                errorMostrado = true;
            }
        }
        return connection;
    }
}