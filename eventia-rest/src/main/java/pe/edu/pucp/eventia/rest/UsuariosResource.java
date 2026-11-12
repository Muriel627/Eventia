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
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoAutenticadoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.usuario.CuentaBLImpl;
import pe.edu.pucp.eventia.bl.usuario.CuentaBL;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;
import pe.edu.pucp.eventia.rest.dto.EstadoDTO;
import pe.edu.pucp.eventia.rest.dto.UsuarioDTO;
import pe.edu.pucp.eventia.rest.mapper.CuentaMapper;

import java.net.URI;

/**
 * RF-02: gestion de usuarios. La baja es logica (PATCH /{id}/estado), nunca DELETE.
 *
 * Toda la clase esta protegida por FiltroAutenticacion:
 *   sin token -> 401 | cuenta no administradora -> 403 (salvo GET de su propio perfil).
 * El rol y la categoria se cambian solo aqui y solo por un Administrador: el cuerpo del PUT no
 * puede cambiar el estado (eso es del PATCH) ni el rol (se deriva de la categoria y la oficina).
 */
@Path("/usuarios")
@Produces("application/json")
@Consumes("application/json")
public class UsuariosResource {

    private final CuentaBL cuentaBL;

    @Context
    private UriInfo uriInfo;

    @Context
    private SecurityContext seguridad;

    public UsuariosResource() {
        cuentaBL = new CuentaBLImpl();
    }

    @GET
    public Response listar(@QueryParam("texto") String texto, @QueryParam("rol") String rol,
                           @QueryParam("pagina") Integer pagina, @QueryParam("tamano") Integer tamano) throws BLException {
        var todos = CuentaMapper.toUsuarioDTOs(cuentaBL.listar(texto, rol));
        // Paginacion OPCIONAL (sin parametros devuelve todo, como hasta ahora):
        // ?pagina=1&tamano=50 (pagina desde 1, tamano 1-200). El total va en el encabezado X-Total-Count.
        if (pagina == null && tamano == null) {
            return Response.ok(todos).header("X-Total-Count", todos.size()).build();
        }
        int p = pagina == null ? 1 : pagina;
        int t = tamano == null ? 50 : tamano;
        if (p < 1 || t < 1 || t > 200) {
            throw new ValidacionException("pagina debe ser >= 1 y tamano debe estar entre 1 y 200.");
        }
        int desde = (int) Math.min((long) (p - 1) * t, todos.size());
        int hasta = Math.min(desde + t, todos.size());
        return Response.ok(todos.subList(desde, hasta)).header("X-Total-Count", todos.size()).build();
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") int id) throws BLException {
        return Response.ok(CuentaMapper.toUsuarioDTO(cuentaBL.obtener(id))).build();
    }

    @POST
    public Response registrar(UsuarioDTO dto) throws BLException {
        exigirCuerpo(dto);
        CuentaEventia creada = cuentaBL.registrar(CuentaMapper.toAsistente(dto));
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creada.idAsistente())).build();
        return Response.created(uri).entity(CuentaMapper.toUsuarioDTO(creada)).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, UsuarioDTO dto) throws BLException {
        exigirCuerpo(dto);
        if (dto.getIdAsistente() != id) {
            throw new ValidacionException("El id de la ruta y el del cuerpo no coinciden.");
        }
        return Response.ok(CuentaMapper.toUsuarioDTO(cuentaBL.actualizar(CuentaMapper.toAsistente(dto), idActor()))).build();
    }

    @PATCH
    @Path("/{id}/estado")
    public Response cambiarEstado(@PathParam("id") int id, EstadoDTO estado) throws BLException {
        exigirCuerpo(estado);
        return Response.ok(CuentaMapper.toUsuarioDTO(cuentaBL.cambiarEstado(id, estado.isActivo(), idActor()))).build();
    }

    /** Deja a la Autoridad a cargo de una direccion (define si reserva "en su propia direccion"). */
    @PATCH
    @Path("/{id}/direccion")
    public Response asignarDireccion(@PathParam("id") int id, pe.edu.pucp.eventia.rest.dto.DireccionAutoridadDTO cuerpo) throws BLException {
        exigirCuerpo(cuerpo);
        if (cuerpo.getIdDireccion() == null) {
            throw new ValidacionException("Indique la direccion (idDireccion).");
        }
        return Response.ok(CuentaMapper.toUsuarioDTO(cuentaBL.asignarDireccion(id, cuerpo.getIdDireccion()))).build();
    }

    private static void exigirCuerpo(Object cuerpo) throws ValidacionException {
        if (cuerpo == null) {
            throw new ValidacionException("Falta el cuerpo de la peticion.");
        }
    }

    /** Id de la cuenta autenticada por el filtro. */
    private int idActor() throws NoAutenticadoException {
        if (seguridad == null || seguridad.getUserPrincipal() == null) {
            throw new NoAutenticadoException("Debe iniciar sesion para realizar esta operacion.");
        }
        return Integer.parseInt(seguridad.getUserPrincipal().getName());
    }
}
