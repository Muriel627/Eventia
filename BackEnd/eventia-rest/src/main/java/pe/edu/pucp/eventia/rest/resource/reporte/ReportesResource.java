package pe.edu.pucp.eventia.rest.resource.reporte;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.impl.reporte.ReporteBLImpl;
import pe.edu.pucp.eventia.bl.reporte.ReporteBL;
import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;
import pe.edu.pucp.eventia.reportes.FiltroReporte;
import pe.edu.pucp.eventia.reportes.GeneradorReportes;
import pe.edu.pucp.eventia.rest.dto.reporte.ReporteAsistenciaDTO;
import pe.edu.pucp.eventia.rest.dto.reporte.ReporteOcupacionDTO;
import pe.edu.pucp.eventia.rest.dto.reporte.ReporteVolumenDTO;
import pe.edu.pucp.eventia.rest.mapper.reporte.ReporteMapper;
import pe.edu.pucp.eventia.rest.seguridad.Identidad;
import pe.edu.pucp.eventia.rest.util.Parametros;

import java.time.LocalDate;

@Path("/reportes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReportesResource {

    private static final String PDF = "application/pdf";

    private final ReporteBL reporteBL;

    @Context
    private ContainerRequestContext peticion;

    public ReportesResource() {
        this.reporteBL = new ReporteBLImpl();
    }

    public ReportesResource(ReporteBL reporteBL) {
        this.reporteBL = reporteBL;
    }

    private static LocalDate[] rango(String desde, String hasta) throws BLException {
        LocalDate d = Parametros.fecha("desde", desde);
        LocalDate h = Parametros.fecha("hasta", hasta);
        Parametros.rango(d, h);
        return new LocalDate[]{d, h};
    }

    @GET
    @Path("/asistencia")
    public Response reporteAsistencia(@QueryParam("desde") String desde,
                                      @QueryParam("hasta") String hasta,
                                      @QueryParam("oficina") String oficina) throws BLException {
        LocalDate[] f = rango(desde, hasta);
        ReporteAsistencia r = reporteBL.obtenerReporteAsistencia(f[0], f[1], oficina);
        ReporteAsistenciaDTO dto = ReporteMapper.toDTO(r);
        return Response.ok(dto).build();
    }

    @GET
    @Path("/ocupacion")
    public Response reporteOcupacion(@QueryParam("desde") String desde,
                                     @QueryParam("hasta") String hasta,
                                     @QueryParam("oficina") String oficina) throws BLException {
        LocalDate[] f = rango(desde, hasta);
        ReporteOcupacion r = reporteBL.obtenerReporteOcupacion(f[0], f[1], oficina);
        ReporteOcupacionDTO dto = ReporteMapper.toDTO(r);
        return Response.ok(dto).build();
    }

    @GET
    @Path("/volumen")
    public Response reporteVolumen(@QueryParam("desde") String desde,
                                   @QueryParam("hasta") String hasta,
                                   @QueryParam("oficina") String oficina) throws BLException {
        LocalDate[] f = rango(desde, hasta);
        ReporteVolumen r = reporteBL.obtenerReporteVolumen(f[0], f[1], oficina);
        ReporteVolumenDTO dto = ReporteMapper.toDTO(r);
        return Response.ok(dto).build();
    }

    private FiltroReporte filtro(LocalDate[] f, String oficina) throws BLException {
        return new FiltroReporte(f[0], f[1], oficina, Identidad.cuenta(peticion).nombreCompleto());
    }

    private static Response pdf(byte[] contenido, String nombre, LocalDate[] f) {
        String periodo = (f[0] == null ? "inicio" : f[0].toString()) + "_" + (f[1] == null ? "hoy" : f[1].toString());
        return Response.ok(contenido, PDF)
                .header("Content-Disposition", "attachment; filename=\"" + nombre + "-" + periodo + ".pdf\"")
                .build();
    }

    @GET
    @Path("/asistencia/pdf")
    @Produces(PDF)
    public Response reporteAsistenciaPdf(@QueryParam("desde") String desde,
                                         @QueryParam("hasta") String hasta,
                                         @QueryParam("oficina") String oficina) throws BLException {
        LocalDate[] f = rango(desde, hasta);
        ReporteAsistencia r = reporteBL.obtenerReporteAsistencia(f[0], f[1], oficina);
        return pdf(GeneradorReportes.asistenciaPdf(r, filtro(f, oficina)), "reporte-asistencia", f);
    }

    @GET
    @Path("/ocupacion/pdf")
    @Produces(PDF)
    public Response reporteOcupacionPdf(@QueryParam("desde") String desde,
                                        @QueryParam("hasta") String hasta,
                                        @QueryParam("oficina") String oficina) throws BLException {
        LocalDate[] f = rango(desde, hasta);
        ReporteOcupacion r = reporteBL.obtenerReporteOcupacion(f[0], f[1], oficina);
        return pdf(GeneradorReportes.ocupacionPdf(r, filtro(f, oficina)), "reporte-ocupacion", f);
    }

    @GET
    @Path("/volumen/pdf")
    @Produces(PDF)
    public Response reporteVolumenPdf(@QueryParam("desde") String desde,
                                      @QueryParam("hasta") String hasta,
                                      @QueryParam("oficina") String oficina) throws BLException {
        LocalDate[] f = rango(desde, hasta);
        ReporteVolumen r = reporteBL.obtenerReporteVolumen(f[0], f[1], oficina);
        return pdf(GeneradorReportes.volumenPdf(r, filtro(f, oficina)), "reporte-volumen", f);
    }
}
