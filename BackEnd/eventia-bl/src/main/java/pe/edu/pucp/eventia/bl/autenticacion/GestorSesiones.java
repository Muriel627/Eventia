package pe.edu.pucp.eventia.bl.autenticacion;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;

public final class GestorSesiones {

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

    public static void cerrarTodasDe(int idAsistente) {
        SESIONES.values().removeIf(s -> s.idAsistente() == idAsistente);
    }

    private static void purgarVencidas() {
        Instant ahora = Instant.now();
        SESIONES.values().removeIf(s -> ahora.isAfter(s.expira()));
    }
}
