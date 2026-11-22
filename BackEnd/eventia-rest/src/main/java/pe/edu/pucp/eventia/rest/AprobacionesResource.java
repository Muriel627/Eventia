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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.aprobacion.RegistroAprobacionBL;
import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.aprobacion.RegistroAprobacionBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.EstadoAprobacion;
import pe.edu.pucp.eventia.model.enums.TipoAprobacion;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;
import pe.edu.pucp.eventia.rest.dto.AprobacionDTO;
import pe.edu.pucp.eventia.rest.dto.DecisionDTO;
import pe.edu.pucp.eventia.rest.mapper.AprobacionMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;

import java.util.List;
import java.util.Set;

@Path("/aprobaciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AprobacionesResource {

    private final RegistroAprobacionBL aprobacionBL;

    @Context
    private ContainerRequestContext peticion;

    public AprobacionesResource() {
        this.aprobacionBL = new RegistroAprobacionBLImpl();
    }

    public AprobacionesResource(RegistroAprobacionBL aprobacionBL) {
        this.aprobacionBL = aprobacionBL;
    }

    @GET
    public Response listar(@QueryParam("tipo") String tipo,
                           @QueryParam("estado") String estado) throws BLException {
        // Cada quien ve solo lo de su alcance: el administrador, las solicitudes de los espacios de SUS oficinas;
        // la autoridad, las de los espacios de SUS direcciones.
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        List<RegistroAprobacion> todas = aprobacionBL.listarAprobaciones(tipo, estado);
        // Un solo viaje a la BD por tipo (no una consulta por fila: cada conexion a la RDS tarda).
        Set<String> comoAutoridad = todas.stream().anyMatch(ap -> ap.getTipoAprobacion() == TipoAprobacion.AUTORIDAD)
                ? AlcanceBL.eventosQueSupervisa(cuenta) : Set.of();
        Set<String> comoAdministrador = todas.stream().anyMatch(ap -> ap.getTipoAprobacion() == TipoAprobacion.ADMINISTRADOR_ESPACIO)
                ? AlcanceBL.eventosQueAdministra(cuenta) : Set.of();
        List<RegistroAprobacion> lista = todas.stream()
                .filter(ap -> esDeSuAlcance(ap, comoAutoridad, comoAdministrador))
                .toList();
        List<AprobacionDTO> dtos = AprobacionMapper.toDTOs(lista);
        return Response.ok(dtos).build();
    }

    private static boolean esDeSuAlcance(RegistroAprobacion ap, Set<String> comoAutoridad, Set<String> comoAdministrador) {
        if (ap.getEventoRelacionado() == null || ap.getTipoAprobacion() == null) return false;
        String idEvento = ap.getEventoRelacionado().getIdEvento();
        return switch (ap.getTipoAprobacion()) {
            case AUTORIDAD -> comoAutoridad.contains(idEvento);
            case ADMINISTRADOR_ESPACIO -> comoAdministrador.contains(idEvento);
        };
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") int id) throws BLException {
        RegistroAprobacion ap = aprobacionBL.obtenerDetalle(id);
        return Response.ok(AprobacionMapper.toDTO(ap)).build();
    }

    @POST
    @Path("/{id}/decision")
    public Response registrarDecision(@PathParam("id") int id, DecisionDTO decision) throws BLException {
        if (decision == null) {
            throw new ValidacionException("Debe enviar el cuerpo con la decision.");
        }
        // El responsable es SIEMPRE la cuenta de la sesion. Lo que el cuerpo diga en 'idResponsable' se ignora:
        // antes cualquiera podia aprobar o rechazar "a nombre de" otra persona.
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        exigirResponsable(cuenta, aprobacionBL.obtenerDetalle(id));
        String motivoFinal = (decision.getMotivo() != null && !decision.getMotivo().isBlank())
                ? decision.getMotivo().trim()
                : (decision.getObservacion() != null && !decision.getObservacion().isBlank() ? decision.getObservacion().trim() : null);
        RegistroAprobacion resultado = aprobacionBL.registrarDecision(
                id,
                decision.getDecision(),
                motivoFinal,
                cuenta.idAsistente()
        );
        return Response.ok(AprobacionMapper.toDTO(resultado)).build();
    }

    /**
     * Quien puede decidir sobre esta aprobacion:
     *   - nunca el propio organizador del evento (no se auto-evalua);
     *   - la ya evaluada no se vuelve a decidir (400);
     *   - AUTORIDAD (visto bueno) ........... una Autoridad (el procedimiento exige ademas que sea la de la
     *                                         direccion del espacio); un Administrador NO da este visto bueno;
     *   - ADMINISTRADOR_ESPACIO ............. un Administrador; si administra una oficina, debe ser la del espacio.
     */
    private static void exigirResponsable(CuentaEventia cuenta, RegistroAprobacion ap) throws BLException {
        if (ap.getIdOrganizador() == cuenta.idAsistente()) {
            throw new AccesoDenegadoException("No puede evaluar su propia solicitud.");
        }
        if (ap.getEstadoAprobacion() != null && ap.getEstadoAprobacion() != EstadoAprobacion.PENDIENTE) {
            throw new ValidacionException("La solicitud ya fue evaluada previamente.");
        }
        TipoAprobacion tipo = ap.getTipoAprobacion();
        if (tipo == TipoAprobacion.AUTORIDAD) {
            if (!cuenta.tieneRolAutoridad()) {
                throw new AccesoDenegadoException("Solo una autoridad puede dar el visto bueno.");
            }
        } else if (tipo == TipoAprobacion.ADMINISTRADOR_ESPACIO) {
            if (!cuenta.tieneRolAdministrador()) {
                throw new AccesoDenegadoException("Solo un administrador puede aprobar el uso del espacio.");
            }
            // Que sea el administrador de la oficina duena del espacio lo verifica sp_registrar_decision.
        } else {
            throw new AccesoDenegadoException("La aprobacion no tiene un tipo valido para evaluar.");
        }
    }
}
