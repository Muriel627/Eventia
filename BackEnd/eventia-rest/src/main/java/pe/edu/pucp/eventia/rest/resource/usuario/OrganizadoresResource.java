package pe.edu.pucp.eventia.rest.resource.usuario;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.impl.usuario.OrganizadorBLImpl;
import pe.edu.pucp.eventia.bl.usuario.OrganizadorBL;
import pe.edu.pucp.eventia.model.usuario.HistorialOrganizador;
import pe.edu.pucp.eventia.rest.dto.usuario.HistorialOrganizadorDTO;
import pe.edu.pucp.eventia.rest.mapper.usuario.HistorialOrganizadorMapper;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Path("/organizadores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrganizadoresResource {

    private final OrganizadorBL organizadorBL;

    public OrganizadoresResource() {
        this.organizadorBL = new OrganizadorBLImpl();
    }

    public OrganizadoresResource(OrganizadorBL organizadorBL) {
        this.organizadorBL = organizadorBL;
    }

    @GET
    @Path("/{id}/historial")
    public Response obtenerHistorial(@PathParam("id") String id) throws BLException {
        String decodificado = URLDecoder.decode(id, StandardCharsets.UTF_8);
        HistorialOrganizador historial = organizadorBL.obtenerHistorial(decodificado);
        HistorialOrganizadorDTO dto = HistorialOrganizadorMapper.toDTO(historial);
        return Response.ok(dto).build();
    }
}

