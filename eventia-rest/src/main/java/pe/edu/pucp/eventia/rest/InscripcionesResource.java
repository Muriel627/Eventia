package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.AsistenciaBL;
import pe.edu.pucp.eventia.bl.evento.InscripcionBL;
import pe.edu.pucp.eventia.bl.impl.evento.AsistenciaBLImpl;
import pe.edu.pucp.eventia.bl.impl.evento.InscripcionBLImpl;
import pe.edu.pucp.eventia.model.evento.InscripcionResumen;
import pe.edu.pucp.eventia.model.evento.ResultadoInscripcion;
import pe.edu.pucp.eventia.rest.dto.InscripcionDTO;
import pe.edu.pucp.eventia.rest.dto.InscripcionRegistroDTO;
import pe.edu.pucp.eventia.rest.dto.RespuestaInscripcionDTO;
import pe.edu.pucp.eventia.rest.mapper.InscripcionMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Path("/inscripciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InscripcionesResource {

    private final InscripcionBL inscripcionBL = new InscripcionBLImpl();
    private final AsistenciaBL asistenciaBL = new AsistenciaBLImpl();

    @Context
    private ContainerRequestContext peticion;

    @POST
    public Response inscribir(InscripcionRegistroDTO dto) throws BLException {
        if (dto == null) {
            throw new ValidacionException("Los datos de la inscripcion son requeridos.");
        }
        // Solo se inscribe la propia cuenta autenticada (403 si el cuerpo trae a otra persona).
        var cuenta = Identidad.cuenta(peticion);
        if (!cuenta.puedeAsistir()) {
            throw new pe.edu.pucp.eventia.bl.error.AccesoDenegadoException(
                    "Las organizaciones estudiantiles solo organizan eventos: no se inscriben como asistentes.");
        }
        String usuario = Identidad.propio(cuenta, dto.getUsuario());
        ResultadoInscripcion res = inscripcionBL.inscribir(usuario, dto.getIdEvento());
        // Con el evento lleno la persona queda EN_ESPERA: se informa el estado real.
        String estado = "CONFIRMADA";
        for (InscripcionResumen mia : inscripcionBL.listarMisInscripciones(usuario)) {
            if (mia.getIdInscripcion() == res.getIdInscripcion()) {
                estado = mia.getEstado();
                break;
            }
        }
        RespuestaInscripcionDTO resp = new RespuestaInscripcionDTO(
                res.getIdInscripcion(),
                res.getIdEvento(),
                res.getMensajeAviso(),
                estado
        );
        return Response.created(URI.create("/api/v1/inscripciones/" + res.getIdInscripcion()))
                .entity(resp)
                .build();
    }

    @PATCH
    @Path("/{id}/anular")
    public Response anular(@PathParam("id") int id, @QueryParam("usuario") String usuario) throws BLException {
        inscripcionBL.anular(id, Identidad.propio(Identidad.cuenta(peticion), usuario));
        return Response.ok(Map.of("mensaje", "Inscripcion anulada correctamente.")).build();
    }

    @GET
    @Path("/mias")
    public Response listarMias(@QueryParam("usuario") String usuario) throws BLException {
        String propio = Identidad.propio(Identidad.cuenta(peticion), usuario);
        List<InscripcionResumen> lista = inscripcionBL.listarMisInscripciones(propio);
        List<InscripcionDTO> dtos = InscripcionMapper.toDTOList(lista);
        return Response.ok(dtos).build();
    }

    /** Codigo del QR de una inscripcion propia. */
    @GET
    @Path("/{id}/codigo-asistencia")
    public Response codigoAsistencia(@PathParam("id") int id) throws BLException {
        String codigo = asistenciaBL.codigoDe(id, Identidad.cuenta(peticion));
        return Response.ok(Map.of("codigo", codigo)).build();
    }

    /** El organizador del evento escanea el QR del asistente y queda registrada su asistencia. */
    @POST
    @Path("/asistencia")
    public Response registrarAsistencia(Map<String, String> cuerpo) throws BLException {
        String codigo = cuerpo == null ? null : cuerpo.get("codigo");
        AsistenciaBL.ResultadoAsistencia r = asistenciaBL.registrar(codigo, Identidad.cuenta(peticion));
        return Response.ok(Map.of(
                "asistente", r.asistente(),
                "evento", r.evento(),
                "yaRegistrada", r.yaRegistrada())).build();
    }

    @GET
    @Path("/asistidas")
    public Response listarAsistidas(@QueryParam("usuario") String usuario) throws BLException {
        String propio = Identidad.propio(Identidad.cuenta(peticion), usuario);
        List<InscripcionResumen> lista = inscripcionBL.listarEventosAsistidos(propio);
        List<InscripcionDTO> dtos = InscripcionMapper.toDTOList(lista);
        return Response.ok(dtos).build();
    }
}
