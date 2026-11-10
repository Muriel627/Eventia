package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.aprobacion.RegistroAprobacionBL;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.aprobacion.RegistroAprobacionBLImpl;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.rest.dto.AprobacionDTO;
import pe.edu.pucp.eventia.rest.dto.DecisionDTO;
import pe.edu.pucp.eventia.rest.mapper.AprobacionMapper;

import java.util.List;

@Path("/aprobaciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AprobacionesResource {

    private final RegistroAprobacionBL aprobacionBL;

    public AprobacionesResource() {
        this.aprobacionBL = new RegistroAprobacionBLImpl();
    }

    public AprobacionesResource(RegistroAprobacionBL aprobacionBL) {
        this.aprobacionBL = aprobacionBL;
    }

    @GET
    public Response listar(@QueryParam("tipo") String tipo,
                           @QueryParam("estado") String estado) throws BLException {
        List<RegistroAprobacion> lista = aprobacionBL.listarAprobaciones(tipo, estado);
        List<AprobacionDTO> dtos = AprobacionMapper.toDTOs(lista);
        return Response.ok(dtos).build();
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
        RegistroAprobacion resultado = aprobacionBL.registrarDecision(
                id,
                decision.getDecision(),
                decision.getMotivo(),
                decision.getIdResponsable()
        );
        return Response.ok(AprobacionMapper.toDTO(resultado)).build();
    }
}

