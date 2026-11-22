package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import pe.edu.pucp.eventia.bl.acta.GestionActaBL;
import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.impl.acta.GestionActaBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL;
import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.model.acta.EventoParaActa;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;
import pe.edu.pucp.eventia.rest.dto.FirmaSolicitudDTO;
import pe.edu.pucp.eventia.rest.dto.NuevaActaDTO;
import pe.edu.pucp.eventia.rest.mapper.ActaMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;

import java.net.URI;
import java.util.List;
import java.util.Set;

/**
 * RF-11: actas de entrega y devolucion de espacios.
 * Las reglas (quien registra, quien firma, en que orden) viven en GestionActaBL
 * y en los procedimientos; aqui se traduce HTTP <-> negocio y se protege el acceso:
 *
 *   - Todo el recurso exige sesion (401) y rol Organizador o superior (403) -> FiltroAutenticacion.
 *   - El Administrador ve todas las actas y eventos; la Autoridad, las de las oficinas de sus direcciones
 *     (solo lectura); los demas, solo los suyos (organizador = la cuenta).
 *   - Registrar entrada/salida solo lo hace un Administrador, y el "usuario" del cuerpo debe ser el
 *     propio (la BL ademas exige que administre la oficina del espacio).
 *   - Firmar: el "usuario" del cuerpo debe ser el propio (la BL exige que sea el organizador del evento).
 */
@Path("/actas")
@Produces("application/json")
@Consumes("application/json")
public class ActasResource {

    private final GestionActaBL actaBL;

    @Context
    private UriInfo uriInfo;

    @Context
    private ContainerRequestContext peticion;

    public ActasResource() {
        actaBL = new GestionActaBLImpl();
    }

    @GET
    public Response listar(@QueryParam("evento") String evento, @QueryParam("rol") String rol) throws BLException {
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        List<ActaResumen> actas = (evento != null && !evento.isBlank())
                ? actaBL.listarPorEvento(evento)
                : actaBL.listar();
        return Response.ok(ActaMapper.toDTOs(soloVisibles(cuenta, rol, actas))).build();
    }

    @GET
    @Path("/pendientes-firma")
    public Response pendientesFirma(@QueryParam("organizador") String organizador) throws BLException {
        String propio = Identidad.propio(Identidad.cuenta(peticion), organizador);
        return Response.ok(ActaMapper.toDTOs(actaBL.pendientesDeFirma(propio))).build();
    }

    @GET
    @Path("/{idActa}")
    public Response obtener(@PathParam("idActa") String idActa) throws BLException {
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        ActaResumen acta = actaBL.obtener(idActa);
        // Un borrador (sin la firma del administrador) lo crea el sistema y solo lo ve el administrador de esa oficina.
        if (esBorrador(acta) && !AlcanceBL.administraOficina(cuenta, acta.idOficina())) {
            throw new pe.edu.pucp.eventia.bl.error.NoEncontradoException("No existe el acta " + idActa + ".");
        }
        if (!puedeVer(cuenta, acta.idOrganizador(), acta.idOficina())) {
            throw new AccesoDenegadoException("No tiene acceso a esta acta.");
        }
        return Response.ok(ActaMapper.toDTO(acta)).build();
    }

    @GET
    @Path("/eventos")
    public Response eventos(@QueryParam("rol") String rol) throws BLException {
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        Set<Integer> oficinasAdmin = cuenta.tieneRolAdministrador() ? AlcanceBL.oficinasDeAdministrador(cuenta.idAsistente()) : Set.of();
        Set<Integer> oficinasAut = cuenta.tieneRolAutoridad() ? AlcanceBL.oficinasDeAutoridad(cuenta.idAsistente()) : Set.of();
        String r = rol == null ? "" : rol.trim().toUpperCase(java.util.Locale.ROOT);
        List<EventoParaActa> eventos = actaBL.listarEventosParaActa().stream()
                .filter(e -> {
                    return switch (r) {
                        case "ADMINISTRADOR" -> oficinasAdmin.contains(e.idOficina());
                        case "AUTORIDAD" -> oficinasAut.contains(e.idOficina());
                        case "ORGANIZADOR" -> e.idOrganizador() == cuenta.idAsistente();
                        default -> e.idOrganizador() == cuenta.idAsistente() || oficinasAdmin.contains(e.idOficina()) || oficinasAut.contains(e.idOficina());
                    };
                })
                .toList();
        return Response.ok(ActaMapper.toEventoDTOs(eventos)).build();
    }

    @GET
    @Path("/eventos/{idEvento}")
    public Response evento(@PathParam("idEvento") String idEvento) throws BLException {
        return Response.ok(ActaMapper.toDTO(eventoVisible(idEvento))).build();
    }

    @GET
    @Path("/eventos/{idEvento}/inventario")
    public Response inventario(@PathParam("idEvento") String idEvento) throws BLException {
        eventoVisible(idEvento);     // 404 si no existe, 403 si no es suyo
        return Response.ok(ActaMapper.toItemDTOs(actaBL.inventarioDeEvento(idEvento))).build();
    }

    @POST
    @Path("/recepcion")
    public Response registrarRecepcion(NuevaActaDTO dto) throws BLException {
        exigir(dto != null, "Envie los datos del acta en el cuerpo de la peticion.");
        exigir(dto.getMobiliarioCompleto() != null, "Indique si el mobiliario esta completo (mobiliarioCompleto).");
        String administrador = identificarAdministrador(dto.getUsuario());
        ActaResumen acta = actaBL.registrarRecepcion(ActaMapper.toModelo(dto), administrador);
        return creada(acta);
    }

    @POST
    @Path("/salida")
    public Response registrarSalida(NuevaActaDTO dto) throws BLException {
        // Estos tres decisiones no pueden tener un valor "por defecto": omitirlos antes equivalia a 0 estrellas,
        // "sin danos" o, peor, vistado = false (el organizador quedaba sin poder reservar sin que nadie lo decidiera).
        exigir(dto != null, "Envie los datos del acta en el cuerpo de la peticion.");
        exigir(dto.getHuboDanios() != null, "Indique si hubo danios (huboDanios).");
        exigir(dto.getPuntaje() != null, "Indique el puntaje del organizador (puntaje, de 0 a 5).");
        exigir(dto.getVistado() != null, "Indique si concede el visto bueno (vistado).");
        String administrador = identificarAdministrador(dto.getUsuario());
        ActaResumen acta = actaBL.registrarSalida(ActaMapper.toModelo(dto), administrador);
        return creada(acta);
    }

    @POST
    @Path("/{idActa}/firmas")
    public Response firmar(@PathParam("idActa") String idActa, FirmaSolicitudDTO firma) throws BLException {
        String firmante = Identidad.propio(Identidad.cuenta(peticion), firma.getUsuario());
        ActaResumen acta = actaBL.firmarComoOrganizador(idActa, firmante, firma.getObservacion(),
                firma.getCodigoConfirmacion());
        return Response.ok(ActaMapper.toDTO(acta)).build();
    }

    // ------------------------------------------------------------------
    // Acceso
    // ------------------------------------------------------------------

    private static void exigir(boolean condicion, String mensaje) throws BLException {
        if (!condicion) {
            throw new pe.edu.pucp.eventia.bl.error.ValidacionException(mensaje);
        }
    }

    /** Solo un Administrador registra actas, y solo a su nombre. */
    private String identificarAdministrador(String declarado) throws BLException {
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        if (!Identidad.esAdministrador(cuenta)) {
            throw new AccesoDenegadoException("Solo un administrador puede registrar actas.");
        }
        return Identidad.propio(cuenta, declarado);
    }

    private EventoParaActa eventoVisible(String idEvento) throws BLException {
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        EventoParaActa evento = actaBL.obtenerEventoParaActa(idEvento);
        if (!puedeVer(cuenta, evento.idOrganizador(), evento.idOficina())) {
            throw new AccesoDenegadoException("No tiene acceso a este evento.");
        }
        return evento;
    }

    private static List<ActaResumen> soloVisibles(CuentaEventia cuenta, String rol, List<ActaResumen> actas) {
        Set<Integer> oficinasAdmin = cuenta.tieneRolAdministrador() ? AlcanceBL.oficinasDeAdministrador(cuenta.idAsistente()) : Set.of();
        Set<Integer> oficinasAut = cuenta.tieneRolAutoridad() ? AlcanceBL.oficinasDeAutoridad(cuenta.idAsistente()) : Set.of();
        String r = rol == null ? "" : rol.trim().toUpperCase(java.util.Locale.ROOT);
        return actas.stream()
                .filter(a -> !esBorrador(a) || oficinasAdmin.contains(a.idOficina()))
                .filter(a -> {
                    return switch (r) {
                        case "ADMINISTRADOR" -> oficinasAdmin.contains(a.idOficina());
                        case "AUTORIDAD" -> oficinasAut.contains(a.idOficina());
                        case "ORGANIZADOR" -> a.idOrganizador() == cuenta.idAsistente();
                        default -> a.idOrganizador() == cuenta.idAsistente() || oficinasAdmin.contains(a.idOficina()) || oficinasAut.contains(a.idOficina());
                    };
                })
                .toList();
    }

    /**
     * Los listados dependen del rol con el que se navega: como Administrador solo salen las actas de SUS oficinas;
     * como Autoridad, las de las oficinas de SUS direcciones (solo lectura); como Organizador, las de sus eventos.
     * Sin rol se aplica la regla general (puedeVer).
     */
    private static boolean visibleParaRol(CuentaEventia cuenta, String rol, int idOrganizador, int idOficina) {
        String r = rol == null ? "" : rol.trim().toUpperCase(java.util.Locale.ROOT);
        return switch (r) {
            case "ADMINISTRADOR" -> AlcanceBL.administraOficina(cuenta, idOficina);
            case "AUTORIDAD" -> AlcanceBL.autoridadSupervisaOficina(cuenta, idOficina);
            case "ORGANIZADOR" -> idOrganizador == cuenta.idAsistente();
            default -> puedeVer(cuenta, idOrganizador, idOficina);
        };
    }

    private static boolean esBorrador(ActaResumen acta) {
        return acta.firmaAdministrador() == null;
    }

    /**
     * El administrador ve solo las actas de SUS oficinas (no las de otro administrador); la Autoridad supervisa
     * (solo lectura) las actas de las oficinas de sus direcciones; ademas, cualquiera ve lo que organiza.
     */
    private static boolean puedeVer(CuentaEventia cuenta, int idOrganizador, int idOficina) {
        return AlcanceBL.administraOficina(cuenta, idOficina)
                || idOrganizador == cuenta.idAsistente()
                || AlcanceBL.autoridadSupervisaOficina(cuenta, idOficina);
    }

    private Response creada(ActaResumen acta) {
        URI uri = uriInfo.getBaseUriBuilder().path("actas").path(acta.idActa()).build();
        return Response.created(uri).entity(ActaMapper.toDTO(acta)).build();
    }
}
