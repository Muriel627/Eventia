package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.TimeZone;


@ApplicationPath("/api/v1")
public class EventiaApplication extends Application {
    static {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));
    }
}