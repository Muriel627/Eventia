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

/**
 * Autenticacion y autorizacion por ruta. Sin "Authorization: Bearer <token>" valido -> 401; con sesion
 * pero sin el rol necesario -> 403. El rol NO viene del cliente: se lee de la base en cada peticion con
 * el id que guarda el servidor para ese token, asi que no se puede falsificar ni sobrevive a una baja.
 *
 * Rol minimo por recurso (Asistente 0 < Organizador 1 < Autoridad 2 < Administrador 3):
 *   /usuarios ........................ nadie lista, registra, modifica ni da de baja usuarios (solo se ve el propio perfil)
 *   /espacios ........................ lectura: Organizador+ | modificar, dar de baja, bloqueos por mantenimiento e
 *                                      inventario: solo el Administrador, en los espacios de SUS oficinas |
 *                                      registrar espacios nuevos: nadie (la Autoridad solo consulta)
 *   /articulos ....................... lectura: Organizador+ | escribir (POST/PUT/DELETE): Administrador
 *   /oficinas ........................ lectura: Autoridad y Administrador | modificar (PUT) y dar de baja (DELETE): el
 *                                      Administrador de ESA oficina | registrar: nadie
 *   /direcciones ..................... lectura: Autoridad y Administrador | modificar (PUT) y dar de baja (DELETE): la
 *                                      Autoridad de ESA direccion | registrar: nadie
 *   /reportes, GET /auditoria ........ Administrador
 *   /aprobaciones .................... Autoridad+ (ademas, la decision valida el tipo de aprobacion)
 *   /solicitudes ..................... Organizador+
 *   /actas ........................... Organizador+
 *   /eventos ......................... lectura: cualquier sesion | cancelar, reprogramar y ponentes: Organizador+
 *   /notificaciones, /inscripciones,
 *   /encuestas, /organizadores,
 *   POST /login/cerrar ............... cualquier sesion
 * Cada recurso afina despues lo que depende del dato (propiedad, identidad): ver Identidad.
 *
 * Publico: POST /login, el catalogo /eventos-publicados y /busqueda. POST /auditoria exige sesion (cualquier
 * rol): el autor del registro se toma del token, nunca del cuerpo.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class FiltroAutenticacion implements ContainerRequestFilter {

    /** Propiedad de la peticion donde queda la cuenta autenticada. */
    public static final String PROP_CUENTA = "eventia.cuenta";
    public static final String PROP_TOKEN = "eventia.token";

    /** Primer segmento de las rutas que exigen sesion (login y auditoria tienen reglas propias). */
    private static final Set<String> PROTEGIDOS = Set.of(
            "usuarios", "notificaciones", "inscripciones", "encuestas", "actas", "aprobaciones",
            "espacios", "oficinas", "direcciones", "articulos", "solicitudes", "organizadores",
            "eventos", "reportes");
    private static final String ROL_ADMINISTRADOR = "Administrador";

    private final CuentaBL cuentaBL;

    public FiltroAutenticacion() {
        this(new CuentaBLImpl());
    }

    /** Solo para pruebas: permite inyectar una CuentaBL sin base de datos. */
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
                // Ya no existe el modulo de usuarios: solo se puede ver el propio perfil.
                return (lectura && segmentos.length == 2
                        && segmentos[1].equals(String.valueOf(cuenta.idAsistente())));
            case "espacios":
                // La Autoridad solo CONSULTA los espacios. Unicamente el Administrador escribe (editar, dar de baja,
                // bloquear por mantenimiento e inventario); el recurso comprueba ademas que el espacio sea de una oficina
                // suya. Nadie registra espacios nuevos (POST /espacios); si, en cambio, POST /espacios/{id}/bloqueos o
                // /inventario.
                if (lectura) return nivel >= 1;
                boolean registrarEspacio = "POST".equalsIgnoreCase(metodo) && segmentos.length == 1;
                return administrador && !registrarEspacio;
            case "articulos":
                // Catalogo de articulos del inventario.
                // Solo el Administrador lo modifica; la Autoridad solo lo consulta (autocompletado del inventario).
                return lectura ? nivel >= 1 : administrador;
            case "oficinas":
                if (lectura) {
                    // La lista de candidatos a administrador solo la usa quien crea oficinas (Autoridad).
                    boolean candidatos = segmentos.length >= 2 && "candidatos-administrador".equalsIgnoreCase(segmentos[1]);
                    return candidatos ? autoridad : (autoridad || administrador);
                }
                // Nadie registra oficinas nuevas. El Administrador modifica (PUT) y da de baja (DELETE) SUS oficinas
                // (el recurso comprueba ademas que sea el administrador de esa oficina); la Autoridad solo consulta.
                return administrador && segmentos.length == 2
                        && ("PUT".equalsIgnoreCase(metodo) || "DELETE".equalsIgnoreCase(metodo));
            case "direcciones":
                // Nadie registra direcciones nuevas. La Autoridad modifica (PUT) y da de baja (DELETE) las SUYAS (el
                // recurso comprueba ademas que sea la autoridad de esa direccion); el Administrador solo consulta.
                if (lectura) return autoridad || administrador;
                return autoridad && segmentos.length == 2
                        && ("PUT".equalsIgnoreCase(metodo) || "DELETE".equalsIgnoreCase(metodo));
            case "reportes":
                return administrador;
            case "auditoria":
                // Registrar: cualquier sesion (el autor sale del token). Consultar la bitacora: solo Administrador.
                return "POST".equalsIgnoreCase(metodo) || administrador;
            case "aprobaciones":
                return autoridad || administrador;
            case "solicitudes":
            case "actas":
                return nivel >= 1;
            case "eventos":
                // El panel de control (todos los estados) es del Administrador.
                if (lectura && segmentos.length >= 2 && "panel".equalsIgnoreCase(segmentos[1])) return administrador;
                return lectura || nivel >= 1;
            default:
                return true;    // login/cerrar, notificaciones, inscripciones, encuestas, organizadores: basta con sesion
        }
    }

    private static boolean esProtegido(String metodo, String[] segmentos) {
        if (segmentos.length == 0) {
            return false;
        }
        String primero = segmentos[0].toLowerCase();
        if ("login".equals(primero)) {
            return segmentos.length >= 2 && "cerrar".equalsIgnoreCase(segmentos[1]);   // POST /login es publico
        }
        if ("auditoria".equals(primero)) {
            return true;   // registrar: cualquier sesion (el autor sale del token); consultar: solo Administrador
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

    /** Expone la cuenta autenticada a los recursos mediante @Context SecurityContext. */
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
