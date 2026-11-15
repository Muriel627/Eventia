package pe.edu.pucp.eventia.bl.impl.autenticacion;

import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;
import pe.edu.pucp.eventia.bl.autenticacion.AutenticadorExternoBL;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoAutenticadoException;
import pe.edu.pucp.eventia.bl.error.ServicioExternoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Login real contra la API del curso: POST https://api-login.cr.net.pe/api/login
 * con {"username","password"}.
 *   200 -> {"status":"ok","data":{codigo, correo_electronico, nombres, apellido_paterno,
 *           apellido_materno, categoria, descripcion, ...}}
 *   401 -> credenciales invalidas      400 -> faltan datos
 * La contrasena solo se reenvia a la API: Eventia no la guarda ni la registra.
 */
public class AutenticadorPUCPApiBLImpl implements AutenticadorExternoBL {

    /** La URL se puede cambiar con -Deventia.login.url=... sin recompilar. */
    private static final String URL_POR_DEFECTO = "https://api-login.cr.net.pe/api/login";

    // El cliente se crea la primera vez que se necesita (no al cargar la clase) y con un SSLContext
    // propio: algunos servidores (p. ej. GlassFish) definen javax.net.ssl.keyStore sin contrasena y
    // entonces SSLContext.getDefault() falla. Aqui solo hace falta confiar en los certificados del
    // servidor (trust store), nunca presentar un certificado de cliente.
    private static volatile HttpClient http;

    private static HttpClient cliente() {
        HttpClient c = http;
        if (c == null) {
            synchronized (AutenticadorPUCPApiBLImpl.class) {
                c = http;
                if (c == null) {
                    c = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(8))
                            .sslContext(contextoSsl())
                            .build();
                    http = c;
                }
            }
        }
        return c;
    }

    private static SSLContext contextoSsl() {
        try {
            // 1) Certificados raiz de la propia JVM. GlassFish redefine javax.net.ssl.trustStore con su
            //    cacerts.jks (sin las CA publicas), por eso no se usa la propiedad del sistema.
            X509TrustManager[] confianza = null;
            for (String nombre : new String[] {"jssecacerts", "cacerts"}) {
                java.nio.file.Path ruta = java.nio.file.Path.of(System.getProperty("java.home"), "lib", "security", nombre);
                if (!java.nio.file.Files.isReadable(ruta)) continue;
                try (java.io.InputStream in = java.nio.file.Files.newInputStream(ruta)) {
                    KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
                    ks.load(in, "changeit".toCharArray());
                    X509TrustManager tm = administrador(ks);
                    if (tm != null && tm.getAcceptedIssuers().length > 0) {
                        confianza = new X509TrustManager[] {tm};
                        break;
                    }
                } catch (IOException | GeneralSecurityException ex) {
                    // se prueba el siguiente
                }
            }
            // 2) Si no se pudo, el trust store por defecto de la JVM.
            if (confianza == null) {
                X509TrustManager tm = administrador(null);
                if (tm != null) confianza = new X509TrustManager[] {tm};
            }
            SSLContext ctx = SSLContext.getInstance("TLS");
            ctx.init(null, confianza, null);   // sin KeyManagers: no se usa keyStore
            return ctx;
        } catch (GeneralSecurityException | RuntimeException ex) {
            try {
                return SSLContext.getDefault();
            } catch (GeneralSecurityException ex2) {
                throw new IllegalStateException("No se pudo inicializar TLS para el login de la PUCP.", ex2);
            }
        }
    }

    private static X509TrustManager administrador(KeyStore ks) throws GeneralSecurityException {
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(ks);
        for (javax.net.ssl.TrustManager tm : tmf.getTrustManagers()) {
            if (tm instanceof X509TrustManager x) return x;
        }
        return null;
    }

    private final URI url = URI.create(System.getProperty("eventia.login.url", URL_POR_DEFECTO));

    @Override
    public CuentaExterna autenticar(String usuario, String contrasena) throws BLException {
        if (usuario == null || usuario.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new ValidacionException("Ingrese su codigo o correo PUCP y su contrasena.");
        }
        String cuerpo = Json.createObjectBuilder()
                .add("username", usuario.trim())
                .add("password", contrasena)
                .build().toString();
        HttpRequest peticion = HttpRequest.newBuilder(url)
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo))
                .build();

        HttpResponse<String> respuesta;
        try {
            respuesta = cliente().send(peticion, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServicioExternoException("Se interrumpio la conexion con el servicio de login de la PUCP.", ex);
        } catch (IOException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de login de la PUCP. Intente nuevamente.", ex);
        }

        int estado = respuesta.statusCode();
        if (estado == 401 || estado == 403) {
            throw new NoAutenticadoException("Codigo, correo o contrasena incorrectos.");
        }
        if (estado == 400) {
            throw new ValidacionException("Ingrese su codigo o correo PUCP y su contrasena.");
        }
        if (estado != 200) {
            throw new ServicioExternoException("El servicio de login de la PUCP respondio con un error (" + estado + ").");
        }
        return leerCuenta(respuesta.body());
    }

    private static CuentaExterna leerCuenta(String json) {
        try (JsonReader lector = Json.createReader(new StringReader(json))) {
            JsonObject raiz = lector.readObject();
            JsonValue datos = raiz.get("data");
            if (!"ok".equals(raiz.getString("status", "")) || !(datos instanceof JsonObject d)) {
                throw new NoAutenticadoException("Codigo, correo o contrasena incorrectos.");
            }
            String codigo = d.getString("codigo", "").trim();
            String correo = d.getString("correo_electronico", "").trim().toLowerCase();
            if (codigo.isEmpty() || correo.isEmpty()) {
                throw new ServicioExternoException("El servicio de login de la PUCP devolvio datos incompletos.");
            }
            return new CuentaExterna(codigo, correo,
                    d.getString("nombres", "").trim(),
                    d.getString("apellido_paterno", "").trim(),
                    d.getString("apellido_materno", "").trim(),
                    d.getString("categoria", "").trim().toUpperCase(),
                    d.getString("descripcion", "").trim());
        } catch (JsonException | ClassCastException ex) {
            throw new ServicioExternoException("El servicio de login de la PUCP devolvio una respuesta no valida.", ex);
        }
    }
}
