package pe.edu.pucp.eventia.bl.autenticacion;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sesiones del servidor: tras un login correcto se entrega un token aleatorio y aqui se
 * recuerda de quien es. Cada peticion protegida debe traerlo en "Authorization: Bearer ...".
 * Viven en memoria: si se reinicia el servidor hay que volver a iniciar sesion.
 */
public final class GestorSesiones {

    /** Vigencia maxima de una sesion. */
    public static final long HORAS_VIGENCIA = 8;

    private record Sesion(int idAsistente, Instant expira) { }

    private static final Map<String, Sesion> SESIONES = new ConcurrentHashMap<>();
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private GestorSesiones() {
    }

    public static String crear(int idAsistente) {
        purgarVencidas();
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        SESIONES.put(token, new Sesion(idAsistente, Instant.now().plusSeconds(HORAS_VIGENCIA * 3600)));
        return token;
    }

    /** Id del asistente dueno del token, o vacio si no existe o vencio. */
    public static OptionalInt validar(String token) {
        if (token == null || token.isBlank()) {
            return OptionalInt.empty();
        }
        Sesion sesion = SESIONES.get(token);
        if (sesion == null) {
            return OptionalInt.empty();
        }
        if (Instant.now().isAfter(sesion.expira())) {
            SESIONES.remove(token);
            return OptionalInt.empty();
        }
        return OptionalInt.of(sesion.idAsistente());
    }

    public static void cerrar(String token) {
        if (token != null) {
            SESIONES.remove(token);
        }
    }

    /** Cierra todas las sesiones de una persona (por ejemplo, al desactivarla). */
    public static void cerrarTodasDe(int idAsistente) {
        SESIONES.values().removeIf(s -> s.idAsistente() == idAsistente);
    }

    private static void purgarVencidas() {
        Instant ahora = Instant.now();
        SESIONES.values().removeIf(s -> ahora.isAfter(s.expira()));
    }
}
