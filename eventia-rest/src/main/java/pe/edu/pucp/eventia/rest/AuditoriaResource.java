package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import pe.edu.pucp.eventia.bl.auditoria.AuditoriaBL;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.auditoria.AuditoriaBLImpl;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.rest.dto.AuditoriaDTO;
import pe.edu.pucp.eventia.rest.mapper.AuditoriaMapper;
import pe.edu.pucp.eventia.rest.util.Parametros;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@Path("/auditoria")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuditoriaResource {

    private final AuditoriaBL auditoriaBL;

    @Context
    private UriInfo uriInfo;

    @Context
    private jakarta.ws.rs.container.ContainerRequestContext peticion;

    public AuditoriaResource() {
        this.auditoriaBL = new AuditoriaBLImpl();
    }

    public AuditoriaResource(AuditoriaBL auditoriaBL) {
        this.auditoriaBL = auditoriaBL;
    }

    /** Tope por defecto de registros por consulta (los mas recientes). Antes se devolvia TODA la tabla. */
    private static final int LIMITE_POR_DEFECTO = 500;
    private static final int LIMITE_MAXIMO = 5000;

    @GET
    public Response listar(@QueryParam("texto") String texto,
                           @QueryParam("accion") String accion,
                           @QueryParam("desde") String desde,
                           @QueryParam("hasta") String hasta,
                           @QueryParam("limite") Integer limite) throws BLException {
        // Fecha mal escrita o rango invertido = 400 (antes el filtro se descartaba en silencio).
        LocalDateTime fDesde = Parametros.fechaHora("desde", desde, false);
        LocalDateTime fHasta = Parametros.fechaHora("hasta", hasta, true);
        Parametros.rango(fDesde, fHasta);
        int tope = limite == null || limite <= 0 ? LIMITE_POR_DEFECTO : Math.min(limite, LIMITE_MAXIMO);
        List<RegistroAuditoria> lista = auditoriaBL.listarConFiltros(texto, accion, fDesde, fHasta, tope);
        // Cada registro trae el sello que se guardo al insertarlo; la verificacion de la cadena completa
        // es GET /auditoria/verificar (no hace falta traer toda la bitacora para cada consulta).
        return Response.ok(AuditoriaMapper.toDTOs(lista)).build();
    }

    @GET
    @Path("/verificar")
    public Response verificar() {
        pe.edu.pucp.eventia.model.auditoria.VerificacionAuditoria v = auditoriaBL.verificarIntegridad();
        if (v == null) {
            // No se pudo recalcular: NO se afirma que la bitacora este integra.
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity(java.util.Map.of("mensaje", "No se pudo verificar la bitacora de auditoria.")).build();
        }
        pe.edu.pucp.eventia.rest.dto.VerificacionAuditoriaDTO dto = new pe.edu.pucp.eventia.rest.dto.VerificacionAuditoriaDTO();
        dto.setIntegra(v.integra());
        dto.setRevisados(v.revisados());
        dto.setSinSello(v.sinSello());
        dto.setPrimerAlterado(v.primerAlterado());
        return Response.ok(dto).build();
    }

    @POST
    public Response registrar(AuditoriaDTO dto) throws BLException {
        if (dto == null) {
            throw new ValidacionException("Los datos del registro de auditoria son requeridos.");
        }
        if (dto.getAccion() == null || dto.getAccion().isBlank()) {
            throw new ValidacionException("La accion del registro de auditoria es obligatoria.");
        }
        // El autor es SIEMPRE la cuenta de la sesion: el 'idUsuario', 'usuario' y 'rol' del cuerpo se ignoran
        // (antes cualquiera podia registrar acciones a nombre de otra persona, o sin nombre alguno).
        pe.edu.pucp.eventia.model.usuario.CuentaEventia cuenta =
                pe.edu.pucp.eventia.rest.seguridad.Identidad.cuenta(peticion);
        int idEntidad = 0;
        if (dto.getIdEvento() != null) {
            try {
                idEntidad = Integer.parseInt(dto.getIdEvento().replace("EV-", "").trim());
            } catch (NumberFormatException ignored) {}
        }
        RegistroAuditoria creado = auditoriaBL.registrarAccionDeAsistente(
                cuenta.idAsistente(),
                dto.getAccion().trim(),
                "EVENTO",
                idEntidad,
                dto.getEstadoAnterior(),
                dto.getEstadoNuevo(),
                dto.getMotivo()
        );
        AuditoriaDTO resp = AuditoriaMapper.toDTO(creado);
        if (uriInfo != null) {
            URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creado.getIdRegistro())).build();
            return Response.created(uri).entity(resp).build();
        }
        return Response.ok(resp).build();
    }
}

