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

    private DBManager() {
        ResourceBundle db = ResourceBundle.getBundle("db");
        this.host = db.getString("db.host").trim();
        this.port = Integer.parseInt(db.getString("db.puerto").trim());
        this.esquema = db.getString("db.esquema").trim();
        this.usuario = db.getString("db.usuario").trim();
        this.password = db.getString("db.password").trim();
    }

    public static DBManager getInstance() {
        if (instancia == null) {
            instancia = new DBManager();
        }
        return instancia;
    }

    public Connection getConnection() {
        String url = "jdbc:mysql://" + host + ":" + port + "/" + esquema
                + "?connectTimeout=10000&socketTimeout=60000"
                + "&useSSL=false&sslMode=DISABLED&allowPublicKeyRetrieval=true"
                + "&serverTimezone=America/Lima&characterEncoding=UTF-8"
                + "&sessionVariables=time_zone='-05:00'";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(url, usuario, password);
        } catch (ClassNotFoundException e) {
            System.err.println("[DBManager] Error: No se encontró el driver de MySQL -> " + e.getMessage());
            throw new RuntimeException(e);
        } catch (SQLException e) {
            System.err.println("[DBManager] No se pudo conectar a " + host + ":" + port + "/" + esquema
                    + " -> " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}