package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.impl.reporte.ReporteBLImpl;
import pe.edu.pucp.eventia.bl.reporte.ReporteBL;
import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;
import pe.edu.pucp.eventia.rest.dto.ReporteAsistenciaDTO;
import pe.edu.pucp.eventia.rest.dto.ReporteOcupacionDTO;
import pe.edu.pucp.eventia.rest.dto.ReporteVolumenDTO;
import pe.edu.pucp.eventia.rest.mapper.ReporteMapper;

import java.time.LocalDate;

@Path("/reportes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReportesResource {

    private final ReporteBL reporteBL;

    public ReportesResource() {
        this.reporteBL = new ReporteBLImpl();
    }

    public ReportesResource(ReporteBL reporteBL) {
        this.reporteBL = reporteBL;
    }

    private LocalDate parsearFecha(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    @GET
    @Path("/asistencia")
    public Response reporteAsistencia(@QueryParam("desde") String desde,
                                      @QueryParam("hasta") String hasta,
                                      @QueryParam("oficina") String oficina) throws BLException {
        ReporteAsistencia r = reporteBL.obtenerReporteAsistencia(parsearFecha(desde), parsearFecha(hasta), oficina);
        ReporteAsistenciaDTO dto = ReporteMapper.toDTO(r);
        return Response.ok(dto).build();
    }

    @GET
    @Path("/ocupacion")
    public Response reporteOcupacion(@QueryParam("desde") String desde,
                                     @QueryParam("hasta") String hasta,
                                     @QueryParam("oficina") String oficina) throws BLException {
        ReporteOcupacion r = reporteBL.obtenerReporteOcupacion(parsearFecha(desde), parsearFecha(hasta), oficina);
        ReporteOcupacionDTO dto = ReporteMapper.toDTO(r);
        return Response.ok(dto).build();
    }

    @GET
    @Path("/volumen")
    public Response reporteVolumen(@QueryParam("desde") String desde,
                                   @QueryParam("hasta") String hasta,
                                   @QueryParam("oficina") String oficina) throws BLException {
        ReporteVolumen r = reporteBL.obtenerReporteVolumen(parsearFecha(desde), parsearFecha(hasta), oficina);
        ReporteVolumenDTO dto = ReporteMapper.toDTO(r);
        return Response.ok(dto).build();
    }
}

