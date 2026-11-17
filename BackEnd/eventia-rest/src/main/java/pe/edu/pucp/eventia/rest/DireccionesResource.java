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
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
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

    @Context
    private jakarta.ws.rs.container.ContainerRequestContext peticion;

    public DireccionesResource() {
        direccionBL = new DireccionBLImpl();
    }

    @GET
    public Response listar() throws BLException {
        var cuenta = pe.edu.pucp.eventia.rest.seguridad.Identidad.cuenta(peticion);
        List<DireccionDTO> dtos = new ArrayList<>();
        // La Autoridad solo ve las direcciones que tiene a cargo; el Administrador las consulta todas.
        boolean soloLasSuyas = cuenta.tieneRolAutoridad() && !cuenta.tieneRolAdministrador();
        for (Direccion d : direccionBL.listAll()) {
            if (soloLasSuyas && !pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.puedeGestionarDireccion(cuenta, d.getIdDireccion())) {
                continue;
            }
            DireccionDTO dto = DireccionMapper.toDTO(d, contarOficinasActivas(d.getIdDireccion()));
            dto.setGestionable(pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.puedeGestionarDireccion(cuenta, d.getIdDireccion()));
            dtos.add(dto);
        }
        return Response.ok(dtos).build();
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") int id) throws BLException {
        Direccion d = direccionBL.load(id);
        if (d == null) {
            throw new NoEncontradoException("No existe la direccion con ID " + id + ".");
        }
        DireccionDTO dto = DireccionMapper.toDTO(d, contarOficinasActivas(id));
        dto.setGestionable(pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.puedeGestionarDireccion(
                pe.edu.pucp.eventia.rest.seguridad.Identidad.cuenta(peticion), id));
        return Response.ok(dto).build();
    }

    @POST
    public Response registrar(DireccionDTO dto) throws BLException {
        var cuenta = pe.edu.pucp.eventia.rest.seguridad.Identidad.cuenta(peticion);
        Direccion creada = direccionBL.save(DireccionMapper.toModelo(dto, TipoEstado.ACTIVO));
        // Una direccion tiene UNA autoridad: quien la crea queda a cargo (puede tener varias direcciones).
        new pe.edu.pucp.eventia.bl.impl.usuario.CuentaBLImpl().asignarDireccion(cuenta.idAsistente(), creada.getIdDireccion());
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creada.getIdDireccion())).build();
        return Response.created(uri).entity(DireccionMapper.toDTO(creada, 0)).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, DireccionDTO dto) throws BLException {
        if (dto.getIdDireccion() != id) {
            throw new ValidacionException("El id de la ruta y el del cuerpo no coinciden.");
        }
        pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.exigirDireccion(
                pe.edu.pucp.eventia.rest.seguridad.Identidad.cuenta(peticion), id);
        Direccion actual = direccionBL.load(id);
        if (actual == null) {
            throw new NoEncontradoException("No existe la direccion con ID " + id + ".");
        }
        // La Autoridad solo edita: no puede dar de baja una direccion (ni por el formulario ni con DELETE).
        if ("INACTIVO".equals(dto.getEstado()) && actual.getTipoEstado() != TipoEstado.INACTIVO) {
            throw new ValidacionException("No se puede dar de baja una direccion: solo se puede editar.");
        }
        // Sin 'estado' en el cuerpo se conserva el actual (antes se reactivaba la direccion).
        Direccion actualizada = direccionBL.update(DireccionMapper.toModelo(dto, actual.getTipoEstado()));
        return Response.ok(DireccionMapper.toDTO(actualizada, contarOficinasActivas(id))).build();
    }

    private int contarOficinasActivas(int idDireccion) {
        int total = 0;
        for (Oficina o : direccionBL.listarOficinasPorDireccion(idDireccion)) {
            if (o.estaActiva()) total++;
        }
        return total;
    }
}