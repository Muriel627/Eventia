package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.TimeZone;

/**
 * Punto de entrada de la API REST de Eventia.
 * Todos los recursos quedan bajo http://servidor:puerto/eventia-rest/api/v1/...
 */
@ApplicationPath("/api/v1")
public class EventiaApplication extends Application {
    static {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));
    }
}