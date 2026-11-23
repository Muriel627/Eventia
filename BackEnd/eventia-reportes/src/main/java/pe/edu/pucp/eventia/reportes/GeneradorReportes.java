package pe.edu.pucp.eventia.reportes;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.util.JRLoader;
import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class GeneradorReportes {

    private static final String RUTA = "/reportes/";
    private static final DateTimeFormatter FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Hallazgos.ES);
    private static final Map<String, JasperReport> COMPILADOS = new ConcurrentHashMap<>();

    private GeneradorReportes() {
    }

    public static byte[] asistenciaPdf(ReporteAsistencia datos, FiltroReporte filtro) {
        return aPdf(llenarAsistencia(datos, filtro));
    }

    public static byte[] ocupacionPdf(ReporteOcupacion datos, FiltroReporte filtro) {
        return aPdf(llenarOcupacion(datos, filtro));
    }

    public static byte[] volumenPdf(ReporteVolumen datos, FiltroReporte filtro) {
        return aPdf(llenarVolumen(datos, filtro));
    }

    public static JasperPrint llenarAsistencia(ReporteAsistencia d, FiltroReporte f) {
        Map<String, Object> p = base("Reporte de asistencia a eventos", f);
        p.put("KPI_EVENTOS", d.getTotalEventos());
        p.put("KPI_INSCRITOS", d.getTotalInscritos());
        p.put("KPI_ASISTENTES", d.getTotalAsistentes());
        p.put("KPI_TASA", Hallazgos.porcentaje(d.getTotalAsistentes(), d.getTotalInscritos()));
        p.put("KPI_AFORO", d.getAforoPromedio());
        p.put("HALLAZGOS", Hallazgos.asistencia(d));
        p.put("SUB_TIPOS", plantilla("Sub_Asistencia_Tipos"));
        p.put("SUB_DETALLE", plantilla("Sub_Asistencia_Detalle"));
        p.put("DATOS_TIPOS", d.getGrupos());
        p.put("DATOS_DETALLE", d.getDetalle());
        return llenar("Reporte_Asistencia", p);
    }

    public static JasperPrint llenarOcupacion(ReporteOcupacion d, FiltroReporte f) {
        Map<String, Object> p = base("Reporte de ocupación de espacios", f);
        int usos = d.getUsoEspacios().stream().mapToInt(ReporteOcupacion.UsoEspacio::getUsos).sum();
        long sinUso = d.getUsoEspacios().stream().filter(e -> e.getUsos() == 0).count();
        double aforo = d.getUsoEspacios().stream().filter(e -> e.getUsos() > 0)
                .mapToDouble(ReporteOcupacion.UsoEspacio::getAforoPromedio).average().orElse(0);
        p.put("KPI_OFICINAS", d.getUsoOficinas().size());
        p.put("KPI_ESPACIOS", d.getUsoEspacios().size());
        p.put("KPI_USOS", usos);
        p.put("KPI_SIN_USO", (int) sinUso);
        p.put("KPI_AFORO", aforo);
        p.put("HALLAZGOS", Hallazgos.ocupacion(d));
        p.put("SUB_OFICINAS", plantilla("Sub_Ocupacion_Oficinas"));
        p.put("SUB_ESPACIOS", plantilla("Sub_Ocupacion_Espacios"));
        p.put("DATOS_OFICINAS", d.getUsoOficinas());
        p.put("DATOS_ESPACIOS", d.getUsoEspacios());
        return llenar("Reporte_Ocupacion", p);
    }

    public static JasperPrint llenarVolumen(ReporteVolumen d, FiltroReporte f) {
        Map<String, Object> p = base("Reporte de volumen de eventos", f);
        int eventos = d.getEvolucionMensual().stream().mapToInt(ReporteVolumen.EvolucionMes::getEventos).sum();
        int inscritos = d.getEvolucionMensual().stream().mapToInt(ReporteVolumen.EvolucionMes::getInscritos).sum();
        int asistentes = d.getEvolucionMensual().stream().mapToInt(ReporteVolumen.EvolucionMes::getAsistentes).sum();
        int meses = d.getEvolucionMensual().size();
        p.put("KPI_EVENTOS", eventos);
        p.put("KPI_INSCRITOS", inscritos);
        p.put("KPI_ASISTENTES", asistentes);
        p.put("KPI_TASA", Hallazgos.porcentaje(asistentes, inscritos));
        p.put("KPI_PROMEDIO_MES", meses == 0 ? 0.0 : (double) eventos / meses);
        p.put("HALLAZGOS", Hallazgos.volumen(d));
        p.put("SUB_MESES", plantilla("Sub_Volumen_Meses"));
        p.put("SUB_FACULTADES", plantilla("Sub_Volumen_Facultades"));
        p.put("DATOS_MESES", d.getEvolucionMensual());
        p.put("DATOS_FACULTADES", d.getVolumenFacultades());
        return llenar("Reporte_Volumen", p);
    }

    public static byte[] aPdf(JasperPrint impresion) {
        try {
            return JasperExportManager.exportReportToPdf(impresion);
        } catch (JRException ex) {
            throw new ReporteException("No se pudo exportar el reporte a PDF.", ex);
        }
    }

    private static Map<String, Object> base(String titulo, FiltroReporte f) {
        Map<String, Object> p = new HashMap<>();
        p.put("TITULO", titulo);
        p.put("PERIODO", f.periodoTexto());
        p.put("OFICINA", f.oficinaTexto());
        p.put("GENERADO_POR", f.generadoPorTexto());
        p.put("FECHA_GENERACION", FECHA_HORA.format(LocalDateTime.now()));
        p.put(JRParameter.REPORT_LOCALE, Hallazgos.ES);
        return p;
    }

    private static JasperPrint llenar(String nombre, Map<String, Object> parametros) {
        try {
            return JasperFillManager.fillReport(plantilla(nombre), parametros, new JREmptyDataSource(1));
        } catch (JRException ex) {
            throw new ReporteException("No se pudo generar el reporte.", ex);
        }
    }

    private static JasperReport plantilla(String nombre) {
        return COMPILADOS.computeIfAbsent(nombre, n -> {
            try (InputStream compilado = GeneradorReportes.class.getResourceAsStream(RUTA + n + ".jasper")) {
                if (compilado != null) {
                    return (JasperReport) JRLoader.loadObject(compilado);
                }
            } catch (IOException | JRException ex) {
                throw new ReporteException("No se pudo cargar la plantilla del reporte: " + n, ex);
            }
            try (InputStream fuente = GeneradorReportes.class.getResourceAsStream(RUTA + n + ".jrxml")) {
                if (fuente == null) {
                    throw new ReporteException("No se encontró la plantilla del reporte: " + n, null);
                }
                return JasperCompileManager.compileReport(fuente);
            } catch (IOException | JRException ex) {
                throw new ReporteException("No se pudo compilar la plantilla del reporte: " + n, ex);
            }
        });
    }
}
