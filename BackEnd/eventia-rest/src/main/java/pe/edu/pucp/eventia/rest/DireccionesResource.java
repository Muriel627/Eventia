package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.espacio.DireccionBL;
import pe.edu.pucp.eventia.bl.impl.espacio.DireccionBLImpl;
import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.rest.dto.DireccionDTO;
import pe.edu.pucp.eventia.rest.mapper.DireccionMapper;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/**
 * RF-02: direcciones universitarias. DELETE es baja LOGICA (INACTIVO) y se
 * rechaza si la direccion todavia tiene oficinas activas.
 */
@Path("/direcciones")
@Produces("application/json")
@Consumes("application/json")
public class DireccionesResource {

    private final DireccionBL direccionBL;

    @Context
    private UriInfo uriInfo;

    public DireccionesResource() {
        direccionBL = new DireccionBLImpl();
    }

    @GET
    public Response listar() {
        List<DireccionDTO> dtos = new ArrayList<>();
        for (Direccion d : direccionBL.listAll()) {
            dtos.add(DireccionMapper.toDTO(d, contarOficinasActivas(d.getIdDireccion())));
        }
        return Response.ok(dtos).build();
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") int id) throws NoEncontradoException {
        Direccion d = direccionBL.load(id);
        if (d == null) {
            throw new NoEncontradoException("No existe la direccion con ID " + id + ".");
        }
        return Response.ok(DireccionMapper.toDTO(d, contarOficinasActivas(id))).build();
    }

    @POST
    public Response registrar(DireccionDTO dto) {
        Direccion creada = direccionBL.save(DireccionMapper.toModelo(dto));
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creada.getIdDireccion())).build();
        return Response.created(uri).entity(DireccionMapper.toDTO(creada, 0)).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, DireccionDTO dto) throws ValidacionException {
        if (dto.getIdDireccion() != id) {
            throw new ValidacionException("El id de la ruta y el del cuerpo no coinciden.");
        }
        // Inactivar desde el formulario sigue la misma regla que dar de baja.
        if ("INACTIVO".equals(dto.getEstado()) && contarOficinasActivas(id) > 0) {
            throw new ValidacionException("No se puede inactivar: la direccion todavia tiene oficinas activas.");
        }
        Direccion actualizada = direccionBL.update(DireccionMapper.toModelo(dto));
        return Response.ok(DireccionMapper.toDTO(actualizada, contarOficinasActivas(id))).build();
    }

    @DELETE
    @Path("/{id}")
    public Response darDeBaja(@PathParam("id") int id) {
        direccionBL.remove(id);
        return Response.noContent().build();
    }

    private int contarOficinasActivas(int idDireccion) {
        int total = 0;
        for (Oficina o : direccionBL.listarOficinasPorDireccion(idDireccion)) {
            if (o.estaActiva()) total++;
        }
        return total;
    }
}