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
import pe.edu.pucp.eventia.bl.impl.auditoria.AuditoriaBLImpl;
import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import pe.edu.pucp.eventia.rest.dto.AuditoriaDTO;
import pe.edu.pucp.eventia.rest.mapper.AuditoriaMapper;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Path("/auditoria")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuditoriaResource {

    private final AuditoriaBL auditoriaBL;

    @Context
    private UriInfo uriInfo;

    public AuditoriaResource() {
        this.auditoriaBL = new AuditoriaBLImpl();
    }

    public AuditoriaResource(AuditoriaBL auditoriaBL) {
        this.auditoriaBL = auditoriaBL;
    }

    private LocalDateTime parsearFechaHora(String s, boolean finDeDia) {
        if (s == null || s.isBlank()) return null;
        try {
            if (s.contains("T")) {
                return LocalDateTime.parse(s.trim());
            }
            LocalDate d = LocalDate.parse(s.trim());
            return finDeDia ? d.atTime(LocalTime.MAX) : d.atStartOfDay();
        } catch (Exception e) {
            return null;
        }
    }

    @GET
    public Response listar(@QueryParam("texto") String texto,
                           @QueryParam("accion") String accion,
                           @QueryParam("desde") String desde,
                           @QueryParam("hasta") String hasta) throws BLException {
        LocalDateTime fDesde = parsearFechaHora(desde, false);
        LocalDateTime fHasta = parsearFechaHora(hasta, true);
        List<RegistroAuditoria> lista = auditoriaBL.listarConFiltros(texto, accion, fDesde, fHasta);
        List<AuditoriaDTO> dtos = AuditoriaMapper.toDTOsConCadena(lista);
        return Response.ok(dtos).build();
    }

    @POST
    public Response registrar(AuditoriaDTO dto) throws BLException {
        if (dto == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Cuerpo vacio.").build();
        }
        int idUsuario = dto.getIdUsuario() != null ? dto.getIdUsuario() : 0;
        int idEntidad = 0;
        if (dto.getIdEvento() != null) {
            try {
                idEntidad = Integer.parseInt(dto.getIdEvento().replace("EV-", "").trim());
            } catch (NumberFormatException ignored) {}
        }
        RegistroAuditoria creado = auditoriaBL.registrarAccion(
                idUsuario,
                dto.getAccion() != null ? dto.getAccion() : "ACCION_REGISTRADA",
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

