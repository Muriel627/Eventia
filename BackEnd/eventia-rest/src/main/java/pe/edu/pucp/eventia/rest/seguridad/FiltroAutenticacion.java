package pe.edu.pucp.eventia.rest.seguridad;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import pe.edu.pucp.eventia.bl.error.NoAutenticadoException;
import pe.edu.pucp.eventia.bl.impl.usuario.CuentaBLImpl;
import pe.edu.pucp.eventia.bl.usuario.CuentaBL;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;
import pe.edu.pucp.eventia.rest.error.ManejadorErrores;

import java.io.IOException;
import java.security.Principal;
import java.util.Set;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class FiltroAutenticacion implements ContainerRequestFilter {


    public static final String PROP_CUENTA = "eventia.cuenta";
    public static final String PROP_TOKEN = "eventia.token";


    private static final Set<String> PROTEGIDOS = Set.of(
            "usuarios", "notificaciones", "inscripciones", "encuestas", "actas", "aprobaciones",
            "espacios", "oficinas", "direcciones", "articulos", "solicitudes", "organizadores",
            "eventos", "reportes");

    private final CuentaBL cuentaBL;

    public FiltroAutenticacion() {
        this(new CuentaBLImpl());
    }


    protected FiltroAutenticacion(CuentaBL cuentaBL) {
        this.cuentaBL = cuentaBL;
    }

    @Override
    public void filter(ContainerRequestContext contexto) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(contexto.getMethod())) {
            return;
        }
        String[] segmentos = segmentos(contexto.getUriInfo().getPath());
        if (!esProtegido(contexto.getMethod(), segmentos)) {
            return;
        }

        String token = extraerToken(contexto.getHeaderString(HttpHeaders.AUTHORIZATION));
        if (token == null) {
            contexto.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                    .type("application/json")
                    .entity(java.util.Map.of("error", "Debe iniciar sesion para realizar esta operacion."))
                    .build());
            return;
        }

        CuentaEventia cuenta;
        try {
            cuenta = cuentaBL.autenticarToken(token);
        } catch (NoAutenticadoException ex) {
            contexto.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                    .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                    .type("application/json")
                    .entity(java.util.Map.of("error", ex.getMessage()))
                    .build());
            return;
        }

        if (!tienePermiso(contexto.getMethod(), segmentos, cuenta)) {
            contexto.abortWith(ManejadorErrores.error(Response.Status.FORBIDDEN,
                    "No tiene permisos para realizar esta operacion."));
            return;
        }

        contexto.setProperty(PROP_CUENTA, cuenta);
        contexto.setProperty(PROP_TOKEN, token);
        contexto.setSecurityContext(new ContextoSeguridad(cuenta, contexto.getSecurityContext()));
    }

    static boolean tienePermiso(String metodo, String[] segmentos, CuentaEventia cuenta) {
        if (segmentos.length == 0) {
            return false;
        }
        int nivel = Identidad.nivel(cuenta);
        boolean administrador = cuenta.tieneRolAdministrador();
        boolean autoridad = cuenta.tieneRolAutoridad();
        boolean lectura = "GET".equalsIgnoreCase(metodo) || "HEAD".equalsIgnoreCase(metodo);
        switch (segmentos[0].toLowerCase()) {
            case "usuarios":

                return (lectura && segmentos.length == 2
                        && segmentos[1].equals(String.valueOf(cuenta.idAsistente())));
            case "espacios":

                if (lectura) return nivel >= 1;
                boolean registrarEspacio = "POST".equalsIgnoreCase(metodo) && segmentos.length == 1;
                return administrador && !registrarEspacio;
            case "articulos":

                return lectura ? nivel >= 1 : administrador;
            case "oficinas":
                if (lectura) {

                    boolean candidatos = segmentos.length >= 2 && "candidatos-administrador".equalsIgnoreCase(segmentos[1]);
                    return candidatos ? autoridad : (autoridad || administrador);
                }

                return administrador && segmentos.length == 2 && "PUT".equalsIgnoreCase(metodo);
            case "direcciones":

                if (lectura) return autoridad || administrador;
                return autoridad && segmentos.length == 2 && "PUT".equalsIgnoreCase(metodo);
            case "reportes":
                return administrador;
            case "auditoria":

                return "POST".equalsIgnoreCase(metodo) || administrador;
            case "aprobaciones":
                return autoridad || administrador;
            case "solicitudes":
            case "actas":
                return nivel >= 1;
            case "eventos":

                if (lectura && segmentos.length >= 2 && "panel".equalsIgnoreCase(segmentos[1])) return administrador;
                return lectura || nivel >= 1;
            default:
                return true;
        }
    }

    private static boolean esProtegido(String metodo, String[] segmentos) {
        if (segmentos.length == 0) {
            return false;
        }
        String primero = segmentos[0].toLowerCase();
        if ("login".equals(primero)) {
            return segmentos.length >= 2 && "cerrar".equalsIgnoreCase(segmentos[1]);
        }
        if ("auditoria".equals(primero)) {
            return true;
        }
        return PROTEGIDOS.contains(primero);
    }

    private static String[] segmentos(String path) {
        String limpio = path == null ? "" : path.replaceAll("^/+|/+$", "");
        return limpio.isEmpty() ? new String[0] : limpio.split("/+");
    }

    static String extraerToken(String cabecera) {
        if (cabecera == null) {
            return null;
        }
        String valor = cabecera.trim();
        if (valor.length() < 8 || !valor.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return null;
        }
        String token = valor.substring(7).trim();
        return token.isEmpty() ? null : token;
    }

    private static final class ContextoSeguridad implements jakarta.ws.rs.core.SecurityContext {
        private final CuentaEventia cuenta;
        private final jakarta.ws.rs.core.SecurityContext original;

        ContextoSeguridad(CuentaEventia cuenta, jakarta.ws.rs.core.SecurityContext original) {
            this.cuenta = cuenta;
            this.original = original;
        }

        @Override
        public Principal getUserPrincipal() {
            return () -> String.valueOf(cuenta.idAsistente());
        }

        @Override
        public boolean isUserInRole(String rol) {
            return rol != null && rol.equalsIgnoreCase(cuenta.rolMasAlto());
        }

        @Override
        public boolean isSecure() {
            return original != null && original.isSecure();
        }

        @Override
        public String getAuthenticationScheme() {
            return "Bearer";
        }
    }
}
