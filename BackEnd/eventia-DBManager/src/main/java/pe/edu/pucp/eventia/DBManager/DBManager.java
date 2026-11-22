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
        // En conexiones a AWS RDS desde redes locales de Perú, el DNS de Movistar (200.48.225.130) suele
        // sufrir pérdidas o agotar el tiempo de espera. Para evitar fallos intermitentes de UnknownHostException
        // y timeouts en el cliente, usamos directamente la IP asignada 44.221.239.120 con fallback a host.
        String targetHost = host;
        if ("eventia-db.c168e0wmy58x.us-east-1.rds.amazonaws.com".equalsIgnoreCase(host)) {
            targetHost = "44.221.239.120";
        }

        String url = "jdbc:mysql://" + targetHost + ":" + port + "/" + esquema
                + "?connectTimeout=8000&socketTimeout=60000"
                + "&useSSL=false&sslMode=DISABLED&allowPublicKeyRetrieval=true"
                + "&serverTimezone=America/Lima&characterEncoding=UTF-8"
                + "&sessionVariables=time_zone='-05:00'";
        try {
            // LÍNEA OBLIGATORIA EN GLASSFISH: Carga el driver en memoria
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(url, usuario, password);
        } catch (ClassNotFoundException e) {
            System.err.println("[DBManager] Error: No se encontró el driver de MySQL -> " + e.getMessage());
            throw new RuntimeException(e);
        } catch (SQLException e) {
            if (!targetHost.equals(host)) {
                try {
                    String fallbackUrl = "jdbc:mysql://" + host + ":" + port + "/" + esquema
                            + "?connectTimeout=8000&socketTimeout=60000"
                            + "&useSSL=false&sslMode=DISABLED&allowPublicKeyRetrieval=true"
                            + "&serverTimezone=America/Lima&characterEncoding=UTF-8"
                            + "&sessionVariables=time_zone='-05:00'";
                    return DriverManager.getConnection(fallbackUrl, usuario, password);
                } catch (SQLException ignored) {}
            }
            System.err.println("[DBManager] No se pudo conectar a " + host + ":" + port + "/" + esquema
                    + " -> " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}