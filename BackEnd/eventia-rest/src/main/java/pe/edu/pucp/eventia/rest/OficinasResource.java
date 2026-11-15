package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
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
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.espacio.OficinaBL;
import pe.edu.pucp.eventia.bl.impl.espacio.OficinaBLImpl;
import pe.edu.pucp.eventia.bl.impl.usuario.CuentaBLImpl;
import pe.edu.pucp.eventia.bl.usuario.CuentaBL;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.model.espacio.OficinaDetalle;
import pe.edu.pucp.eventia.rest.dto.OficinaDTO;
import pe.edu.pucp.eventia.rest.mapper.CuentaMapper;
import pe.edu.pucp.eventia.rest.mapper.OficinaMapper;

import java.net.URI;
import java.util.Objects;

/**
 * RF-02: oficinas. Regla de negocio: la direccion padre y el administrador
 * se eligen SOLO al registrar; al editar son fijos (el PUT los rechaza).
 */
@Path("/oficinas")
@Produces("application/json")
@Consumes("application/json")
public class OficinasResource {

    private final OficinaBL oficinaBL;
    private final CuentaBL cuentaBL;

    @Context
    private UriInfo uriInfo;

    @Context
    private jakarta.ws.rs.container.ContainerRequestContext peticion;

    public OficinasResource() {
        oficinaBL = new OficinaBLImpl();
        cuentaBL = new CuentaBLImpl();
    }

    @GET
    public Response listar(@QueryParam("direccion") Integer idDireccion) throws BLException {
        var oficinas = oficinaBL.listarDetalle().stream()
                .filter(o -> idDireccion == null || Objects.equals(o.idDireccion(), idDireccion))
                .toList();
        return Response.ok(OficinaMapper.toDTOs(oficinas)).build();
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") int id) throws BLException {
        return Response.ok(OficinaMapper.toDTO(oficinaBL.obtenerDetalle(id))).build();
    }

    /** Personas que pueden quedar a cargo de una oficina nueva. */
    @GET
    @Path("/candidatos-administrador")
    public Response candidatosAdministrador() throws BLException {
        return Response.ok(CuentaMapper.toUsuarioDTOs(cuentaBL.listarCandidatosAdministrador())).build();
    }

    @POST
    public Response registrar(OficinaDTO dto) throws BLException {
        // La oficina nace dentro de una direccion: debe ser una que gestiona quien la crea.
        pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.exigirDireccion(
                pe.edu.pucp.eventia.rest.seguridad.Identidad.cuenta(peticion), dto.getIdDireccion());
        OficinaDetalle creada = oficinaBL.registrarCompleta(OficinaMapper.toModelo(dto, TipoEstado.ACTIVO), dto.getIdDireccion(),
                dto.getIdAdministrador(), dto.getCargoAdministrador());
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creada.idOficina())).build();
        return Response.created(uri).entity(OficinaMapper.toDTO(creada)).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, OficinaDTO dto) throws BLException {
        if (dto.getIdOficina() != id) {
            throw new ValidacionException("El id de la ruta y el del cuerpo no coinciden.");
        }
        // Autoridad de la direccion de la oficina o Administrador de ESA oficina (no de otra).
        pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.exigirOficina(
                pe.edu.pucp.eventia.rest.seguridad.Identidad.cuenta(peticion), id, true);
        OficinaDetalle actual = oficinaBL.obtenerDetalle(id);

        // Direccion padre y administrador son FIJOS al editar.
        if (dto.getIdDireccion() != 0 && !Objects.equals(dto.getIdDireccion(), actual.idDireccion())) {
            throw new ValidacionException("La direccion padre no se puede cambiar al editar una oficina.");
        }
        if (dto.getIdAdministrador() != null && !Objects.equals(dto.getIdAdministrador(), actual.idAdministrador())) {
            throw new ValidacionException("El administrador asignado no se puede cambiar al editar una oficina.");
        }
        if ("INACTIVO".equals(dto.getEstado()) && actual.cantidadEspacios() > 0) {
            throw new ValidacionException("No se puede inactivar: la oficina tiene " + actual.cantidadEspacios()
                    + " espacio(s) activo(s) a su cargo.");
        }

        // Sin 'estado' en el cuerpo se conserva el actual (antes se reactivaba la oficina).
        Oficina oficina = OficinaMapper.toModelo(dto, "INACTIVO".equals(actual.estado()) ? TipoEstado.INACTIVO : TipoEstado.ACTIVO);
        oficinaBL.update(oficina);           // sp_modificar_oficina: no toca direccion ni administrador
        return Response.ok(OficinaMapper.toDTO(oficinaBL.obtenerDetalle(id))).build();
    }

    @DELETE
    @Path("/{id}")
    public Response darDeBaja(@PathParam("id") int id) throws BLException {
        pe.edu.pucp.eventia.bl.impl.usuario.AlcanceBL.exigirOficina(
                pe.edu.pucp.eventia.rest.seguridad.Identidad.cuenta(peticion), id, false);
        oficinaBL.remove(id);
        return Response.noContent().build();
    }
}