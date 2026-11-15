package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.SolicitudReservaBL;
import pe.edu.pucp.eventia.bl.impl.evento.SolicitudReservaBLImpl;
import pe.edu.pucp.eventia.model.evento.ResultadoSolicitud;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;
import pe.edu.pucp.eventia.rest.dto.SolicitudDTO;
import pe.edu.pucp.eventia.rest.mapper.SolicitudMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;

import java.net.URI;
import java.time.LocalDate;

/**
 * Integrante 3 - Solicitudes de reserva (RF-05).
 *
 *   GET  /solicitudes/espacios?fecha=2026-11-20   espacios para el paso 1
 *   POST /solicitudes                             registrar (201)
 *   PUT  /solicitudes/{idEvento}                  editar (solo PENDIENTE)
 *   GET  /solicitudes/mias?organizador=           "Mis eventos"
 *   GET  /solicitudes/{idEvento}/seguimiento      detalle, linea de tiempo y actas
 *
 * Los errores los traduce ManejadorErrores: ValidacionException -> 400, NoEncontradoException -> 404.
 */
@Path("/solicitudes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SolicitudesResource {

    private final SolicitudReservaBL solicitudBL = new SolicitudReservaBLImpl();

    @Context
    private ContainerRequestContext peticion;

    @GET
    @Path("/espacios")
    public Response listarEspacios(@QueryParam("fecha") String fecha) throws BLException {
        LocalDate dia = fecha == null || fecha.isBlank() ? null : SolicitudMapper.fecha(fecha, "fecha");
        return Response.ok(SolicitudMapper.toEspacioDTOs(solicitudBL.listarEspacios(dia))).build();
    }

    @POST
    public Response registrar(SolicitudDTO dto) throws BLException {
        // La solicitud se registra a nombre de la cuenta autenticada, no de quien diga el cuerpo.
        dto.organizador = Identidad.propio(Identidad.cuenta(peticion), dto.organizador);
        ResultadoSolicitud resultado = solicitudBL.registrar(SolicitudMapper.toModel(dto, null));
        return Response.created(URI.create("/api/v1/solicitudes/" + resultado.idEvento() + "/seguimiento"))
                .entity(SolicitudMapper.toDTO(resultado))
                .build();
    }

    @PUT
    @Path("/{idEvento}")
    public Response actualizar(@PathParam("idEvento") String idEvento, SolicitudDTO dto) throws BLException {
        // Solo su organizador la modifica (el procedimiento ademas comprueba que el evento sea suyo).
        dto.organizador = Identidad.propio(Identidad.cuenta(peticion), dto.organizador);
        return Response.ok(SolicitudMapper.toDTO(solicitudBL.actualizar(SolicitudMapper.toModel(dto, idEvento)))).build();
    }

    @GET
    @Path("/mias")
    public Response listarMias(@QueryParam("organizador") String organizador) throws BLException {
        String propio = Identidad.propio(Identidad.cuenta(peticion), organizador);
        return Response.ok(SolicitudMapper.toResumenDTOs(solicitudBL.listarMias(propio))).build();
    }

    @GET
    @Path("/{idEvento}/seguimiento")
    public Response seguimiento(@PathParam("idEvento") String idEvento) throws BLException {
        CuentaEventia cuenta = Identidad.cuenta(peticion);
        SolicitudDetalle detalle = solicitudBL.obtener(idEvento);
        // El seguimiento lo ve su organizador y quienes evaluan (Autoridad y Administrador).
        if (detalle.idOrganizador() != cuenta.idAsistente() && Identidad.nivel(cuenta) < 2) {
            throw new AccesoDenegadoException("No tiene acceso al seguimiento de esta solicitud.");
        }
        return Response.ok(SolicitudMapper.toDTO(detalle)).build();
    }
}
