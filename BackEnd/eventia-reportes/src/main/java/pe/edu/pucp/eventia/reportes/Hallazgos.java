package pe.edu.pucp.eventia.reportes;

import pe.edu.pucp.eventia.model.reporte.ReporteAsistencia;
import pe.edu.pucp.eventia.model.reporte.ReporteOcupacion;
import pe.edu.pucp.eventia.model.reporte.ReporteVolumen;

import java.text.DateFormatSymbols;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

final class Hallazgos {

    static final Locale ES = Locale.forLanguageTag("es-PE");
    private static final double ASISTENCIA_BAJA = 50.0;
    private static final double AFORO_BAJO = 30.0;
    private static final double AFORO_ALTO = 85.0;

    private Hallazgos() {
    }

    static double porcentaje(int parte, int total) {
        return total <= 0 ? 0.0 : parte * 100.0 / total;
    }

    static String pct(double v) {
        return String.format(ES, "%.1f%%", v);
    }

    static String mes(int mes) {
        String[] meses = new DateFormatSymbols(ES).getMonths();
        if (mes < 1 || mes > 12) {
            return String.valueOf(mes);
        }
        String m = meses[mes - 1];
        return m.substring(0, 1).toUpperCase(ES) + m.substring(1);
    }

    private static String cant(int n, String singular, String plural) {
        return String.format(ES, "%,d %s", n, n == 1 ? singular : plural);
    }

    private static String unir(List<String> lineas) {
        return lineas.stream().map(l -> "– " + l).collect(Collectors.joining("\n"));
    }

    static String asistencia(ReporteAsistencia r) {
        List<String> h = new ArrayList<>();
        if (r.getTotalEventos() == 0) {
            h.add("No hay eventos realizados en el periodo seleccionado.");
            return unir(h);
        }
        double tasa = porcentaje(r.getTotalAsistentes(), r.getTotalInscritos());
        h.add(String.format(ES, "Hubo %s, con %s y %s confirmados. La tasa de asistencia fue de %s.",
                cant(r.getTotalEventos(), "evento", "eventos"), cant(r.getTotalInscritos(), "inscrito", "inscritos"),
                String.format(ES, "%,d", r.getTotalAsistentes()), pct(tasa)));

        List<ReporteAsistencia.GrupoTipoEvento> conInscritos = r.getGrupos().stream()
                .filter(g -> g.getInscritos() > 0).toList();
        if (conInscritos.size() > 1) {
            var mejor = conInscritos.stream()
                    .max(Comparator.comparingDouble(g -> porcentaje(g.getAsistentes(), g.getInscritos()))).orElseThrow();
            var peor = conInscritos.stream()
                    .min(Comparator.comparingDouble(g -> porcentaje(g.getAsistentes(), g.getInscritos()))).orElseThrow();
            if (!mejor.getTipoEvento().equals(peor.getTipoEvento())) {
                h.add(String.format(ES, "%s tiene la mejor asistencia (%s) y %s la más baja (%s).",
                        mejor.getTipoEvento(), pct(porcentaje(mejor.getAsistentes(), mejor.getInscritos())),
                        peor.getTipoEvento(), pct(porcentaje(peor.getAsistentes(), peor.getInscritos()))));
            }
        }

        long bajos = r.getDetalle().stream()
                .filter(d -> d.getInscritos() > 0 && porcentaje(d.getAsistentes(), d.getInscritos()) < ASISTENCIA_BAJA).count();
        if (bajos > 0) {
            h.add(String.format(ES, "%d de %d eventos no llegaron al 50%% de asistencia.", bajos, r.getDetalle().size()));
        } else {
            h.add("Todos los eventos superaron el 50% de asistencia.");
        }

        int aforo = r.getAforoPromedio();
        if (aforo < AFORO_BAJO) {
            h.add(String.format(ES, "El aforo ocupado promedio fue de %d%%: los espacios resultaron grandes para la asistencia real.", aforo));
        } else if (aforo > AFORO_ALTO) {
            h.add(String.format(ES, "El aforo ocupado promedio fue de %d%%: los espacios quedaron muy justos de capacidad.", aforo));
        } else {
            h.add(String.format(ES, "El aforo ocupado promedio fue de %d%%.", aforo));
        }
        return unir(h);
    }

    static String ocupacion(ReporteOcupacion r) {
        List<String> h = new ArrayList<>();
        if (r.getUsoEspacios().isEmpty() && r.getUsoOficinas().isEmpty()) {
            h.add("No hay información de uso de espacios para los filtros seleccionados.");
            return unir(h);
        }
        int totalUsos = r.getUsoOficinas().stream().mapToInt(ReporteOcupacion.UsoOficina::getEventos).sum();
        r.getUsoOficinas().stream().max(Comparator.comparingInt(ReporteOcupacion.UsoOficina::getEventos))
                .filter(o -> o.getEventos() > 0)
                .ifPresent(o -> h.add(String.format(ES, "%s es la oficina con más actividad: %s, el %s de los usos.",
                        o.getOficina(), cant(o.getEventos(), "evento", "eventos"), pct(porcentaje(o.getEventos(), totalUsos)))));

        List<String> sinUso = r.getUsoEspacios().stream().filter(e -> e.getUsos() == 0)
                .map(ReporteOcupacion.UsoEspacio::getEspacio).toList();
        if (!sinUso.isEmpty()) {
            h.add(String.format(ES, "%s no tuvo ningún evento en el periodo: %s.",
                    sinUso.size() == 1 ? "Un espacio" : sinUso.size() + " espacios", resumen(sinUso)));
        }
        List<String> saturados = r.getUsoEspacios().stream().filter(e -> e.getUsos() > 0 && e.getAforoPromedio() >= AFORO_ALTO)
                .map(ReporteOcupacion.UsoEspacio::getEspacio).toList();
        if (!saturados.isEmpty()) {
            h.add(String.format(ES, "%s llenan más del 85%% de su capacidad: %s.",
                    saturados.size() == 1 ? "Un espacio" : saturados.size() + " espacios", resumen(saturados)));
        }
        List<String> subutilizados = r.getUsoEspacios().stream().filter(e -> e.getUsos() > 0 && e.getAforoPromedio() < AFORO_BAJO)
                .map(ReporteOcupacion.UsoEspacio::getEspacio).toList();
        if (!subutilizados.isEmpty()) {
            h.add(String.format(ES, "%s se usan por debajo del 30%% de su capacidad: %s.",
                    subutilizados.size() == 1 ? "Un espacio" : subutilizados.size() + " espacios", resumen(subutilizados)));
        }
        if (sinUso.isEmpty() && saturados.isEmpty() && subutilizados.isEmpty()) {
            h.add("Todos los espacios tuvieron uso y ninguno quedó en los extremos de ocupación.");
        }
        return unir(h);
    }

    static String volumen(ReporteVolumen r) {
        List<String> h = new ArrayList<>();
        if (r.getEvolucionMensual().isEmpty()) {
            h.add("No hay eventos realizados en el periodo seleccionado.");
            return unir(h);
        }
        var meses = r.getEvolucionMensual();
        int eventos = meses.stream().mapToInt(ReporteVolumen.EvolucionMes::getEventos).sum();
        int inscritos = meses.stream().mapToInt(ReporteVolumen.EvolucionMes::getInscritos).sum();
        int asistentes = meses.stream().mapToInt(ReporteVolumen.EvolucionMes::getAsistentes).sum();
        h.add(String.format(ES, "En %s se realizaron %s, con %s y %s confirmados (asistencia de %s).",
                cant(meses.size(), "mes", "meses"), cant(eventos, "evento", "eventos"), cant(inscritos, "inscrito", "inscritos"),
                String.format(ES, "%,d", asistentes), pct(porcentaje(asistentes, inscritos))));

        var pico = meses.stream().max(Comparator.comparingInt(ReporteVolumen.EvolucionMes::getEventos)).orElseThrow();
        h.add(String.format(ES, "%s %d fue el mes con más eventos (%d).", mes(pico.getMes()), pico.getAnio(), pico.getEventos()));

        if (meses.size() >= 2) {
            var ult = meses.get(meses.size() - 1);
            var ant = meses.get(meses.size() - 2);
            int dif = ult.getEventos() - ant.getEventos();
            if (dif == 0) {
                h.add(String.format(ES, "%s tuvo los mismos eventos que %s.", mes(ult.getMes()), mes(ant.getMes())));
            } else {
                h.add(String.format(ES, "%s tuvo %d %s que %s.", mes(ult.getMes()), Math.abs(dif),
                        Math.abs(dif) == 1 ? (dif > 0 ? "evento más" : "evento menos") : (dif > 0 ? "eventos más" : "eventos menos"),
                        mes(ant.getMes())));
            }
        }

        r.getVolumenFacultades().stream().max(Comparator.comparingInt(ReporteVolumen.VolumenFacultad::getEventos))
                .ifPresent(f -> h.add(String.format(ES, "%s organizó más eventos: %d, el %s del total.",
                        f.getFacultad(), f.getEventos(), pct(porcentaje(f.getEventos(), eventos)))));
        r.getVolumenFacultades().stream().filter(f -> f.getEventos() > 0)
                .max(Comparator.comparingDouble(ReporteVolumen.VolumenFacultad::getPromedioPorEvento))
                .ifPresent(f -> h.add(String.format(ES, "%s tiene la mayor asistencia por evento, con %.0f personas en promedio.",
                        f.getFacultad(), f.getPromedioPorEvento())));
        return unir(h);
    }

    private static String resumen(List<String> nombres) {
        if (nombres.size() <= 3) {
            return String.join(", ", nombres);
        }
        return String.join(", ", nombres.subList(0, 3)) + " y " + (nombres.size() - 3) + " más";
    }
}
