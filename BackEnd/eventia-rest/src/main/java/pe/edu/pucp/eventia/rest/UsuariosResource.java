package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.usuario.CuentaBLImpl;
import pe.edu.pucp.eventia.bl.usuario.CuentaBL;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;
import pe.edu.pucp.eventia.rest.dto.EstadoDTO;
import pe.edu.pucp.eventia.rest.dto.UsuarioDTO;
import pe.edu.pucp.eventia.rest.mapper.CuentaMapper;

import java.net.URI;

/** RF-02: gestion de usuarios. La baja es logica (PATCH /{id}/estado), nunca DELETE. */
@Path("/usuarios")
@Produces("application/json")
@Consumes("application/json")
public class UsuariosResource {

    private final CuentaBL cuentaBL;

    @Context
    private UriInfo uriInfo;

    public UsuariosResource() {
        cuentaBL = new CuentaBLImpl();
    }

    @GET
    public Response listar(@QueryParam("texto") String texto, @QueryParam("rol") String rol) throws BLException {
        return Response.ok(CuentaMapper.toUsuarioDTOs(cuentaBL.listar(texto, rol))).build();
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") int id) throws BLException {
        return Response.ok(CuentaMapper.toUsuarioDTO(cuentaBL.obtener(id))).build();
    }

    @POST
    public Response registrar(UsuarioDTO dto) throws BLException {
        CuentaEventia creada = cuentaBL.registrar(CuentaMapper.toAsistente(dto));
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creada.idAsistente())).build();
        return Response.created(uri).entity(CuentaMapper.toUsuarioDTO(creada)).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, UsuarioDTO dto) throws BLException {
        if (dto.getIdAsistente() != id) {
            throw new ValidacionException("El id de la ruta y el del cuerpo no coinciden.");
        }
        return Response.ok(CuentaMapper.toUsuarioDTO(cuentaBL.actualizar(CuentaMapper.toAsistente(dto)))).build();
    }

    @PATCH
    @Path("/{id}/estado")
    public Response cambiarEstado(@PathParam("id") int id, EstadoDTO estado) throws BLException {
        return Response.ok(CuentaMapper.toUsuarioDTO(cuentaBL.cambiarEstado(id, estado.isActivo()))).build();
    }
}