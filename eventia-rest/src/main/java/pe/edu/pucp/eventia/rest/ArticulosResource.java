package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.espacio.ArticuloBL;
import pe.edu.pucp.eventia.bl.impl.espacio.ArticuloBLImpl;
import pe.edu.pucp.eventia.model.espacio.Articulo;
import pe.edu.pucp.eventia.rest.dto.ArticuloDTO;
import pe.edu.pucp.eventia.rest.mapper.EspacioMapper;

@Path("/articulos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ArticulosResource {

    private final ArticuloBL articuloBL = new ArticuloBLImpl();

    /** Sin parametro lista todo; con ?texto= hace el autocompletado (maximo 15). */
    @GET
    public Response listar(@QueryParam("texto") String texto) {
        var lista = (texto == null || texto.isBlank())
                ? articuloBL.listAll()
                : articuloBL.buscarPorTexto(texto);
        return Response.ok(EspacioMapper.aDTOArticulos(lista)).build();
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") int id) {
        return Response.ok(EspacioMapper.aDTO(articuloBL.load(id))).build();
    }

    @POST
    public Response crear(ArticuloDTO dto) {
        Articulo creado = articuloBL.save(EspacioMapper.aModelo(dto));
        return Response.status(Response.Status.CREATED)
                .entity(EspacioMapper.aDTO(creado)).build();
    }

    @PUT
    @Path("/{id}")
    public Response modificar(@PathParam("id") int id, ArticuloDTO dto) {
        Articulo articulo = EspacioMapper.aModelo(dto);
        articulo.setIdArticulo(id);
        return Response.ok(EspacioMapper.aDTO(articuloBL.update(articulo))).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id) {
        articuloBL.remove(id);
        return Response.noContent().build();
    }
}