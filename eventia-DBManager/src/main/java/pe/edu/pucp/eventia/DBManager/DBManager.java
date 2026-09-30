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

    // Lee los datos de conexion de db.properties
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
        // Tiempos pensados para una BD remota (AWS RDS): 10 s para conectar, 60 s por consulta.
        // allowPublicKeyRetrieval evita el error "Public Key Retrieval is not allowed" de MySQL 8.
        String url = "jdbc:mysql://" + host + ":" + port + "/" + esquema
                + "?connectTimeout=10000&socketTimeout=60000"
                + "&useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=America/Lima&characterEncoding=UTF-8";
        try {
            return DriverManager.getConnection(url, usuario, password);
        } catch (SQLException e) {
            // Se muestra el motivo REAL (clave incorrecta, esquema inexistente, timeout, etc.)
            System.err.println("[DBManager] No se pudo conectar a " + host + ":" + port + "/" + esquema
                    + " -> " + e.getMessage());
            return null;
        }
    }
}