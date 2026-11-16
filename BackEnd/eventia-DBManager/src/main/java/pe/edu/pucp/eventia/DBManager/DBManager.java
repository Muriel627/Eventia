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
        // Se añade sslMode=DISABLED para que GlassFish no bloquee la conexión con su keystore
        String url = "jdbc:mysql://" + host + ":" + port + "/" + esquema
                + "?connectTimeout=10000&socketTimeout=60000"
                + "&useSSL=false&sslMode=DISABLED&allowPublicKeyRetrieval=true"
                + "&serverTimezone=America/Lima&characterEncoding=UTF-8"
                // El servidor (RDS) esta en UTC: sin esto NOW() y CURDATE() devuelven la hora UTC y, desde las
                // 19:00 de Lima, las fechas (p. ej. la de llegada de una notificacion) salen un dia adelantadas.
                // Peru no tiene horario de verano, por eso basta el desfase fijo.
                + "&sessionVariables=time_zone='-05:00'";
        try {
            // LÍNEA OBLIGATORIA EN GLASSFISH: Carga el driver en memoria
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