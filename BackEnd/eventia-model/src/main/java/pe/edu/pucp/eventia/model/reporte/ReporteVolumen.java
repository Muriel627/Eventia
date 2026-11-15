package pe.edu.pucp.eventia.model.reporte;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ReporteVolumen implements Serializable {
    private List<EvolucionMes> evolucionMensual = new ArrayList<>();
    private List<VolumenFacultad> volumenFacultades = new ArrayList<>();

    public ReporteVolumen() {}

    public List<EvolucionMes> getEvolucionMensual() { return evolucionMensual; }
    public void setEvolucionMensual(List<EvolucionMes> evolucionMensual) { this.evolucionMensual = evolucionMensual; }

    public List<VolumenFacultad> getVolumenFacultades() { return volumenFacultades; }
    public void setVolumenFacultades(List<VolumenFacultad> volumenFacultades) { this.volumenFacultades = volumenFacultades; }

    public static class EvolucionMes implements Serializable {
        private int anio;
        private int mes;
        private int eventos;
        private int inscritos;
        private int asistentes;

        public EvolucionMes() {}
        public EvolucionMes(int anio, int mes, int eventos, int inscritos, int asistentes) {
            this.anio = anio;
            this.mes = mes;
            this.eventos = eventos;
            this.inscritos = inscritos;
            this.asistentes = asistentes;
        }

        public int getAnio() { return anio; }
        public void setAnio(int anio) { this.anio = anio; }

        public int getMes() { return mes; }
        public void setMes(int mes) { this.mes = mes; }

        public int getEventos() { return eventos; }
        public void setEventos(int eventos) { this.eventos = eventos; }

        public int getInscritos() { return inscritos; }
        public void setInscritos(int inscritos) { this.inscritos = inscritos; }

        public int getAsistentes() { return asistentes; }
        public void setAsistentes(int asistentes) { this.asistentes = asistentes; }
    }

    public static class VolumenFacultad implements Serializable {
        private String facultad;
        private int eventos;
        private int inscritos;
        private int asistentes;
        private double promedioPorEvento;

        public VolumenFacultad() {}
        public VolumenFacultad(String facultad, int eventos, int inscritos, int asistentes, double promedioPorEvento) {
            this.facultad = facultad;
            this.eventos = eventos;
            this.inscritos = inscritos;
            this.asistentes = asistentes;
            this.promedioPorEvento = promedioPorEvento;
        }

        public String getFacultad() { return facultad; }
        public void setFacultad(String facultad) { this.facultad = facultad; }

        public int getEventos() { return eventos; }
        public void setEventos(int eventos) { this.eventos = eventos; }

        public int getInscritos() { return inscritos; }
        public void setInscritos(int inscritos) { this.inscritos = inscritos; }

        public int getAsistentes() { return asistentes; }
        public void setAsistentes(int asistentes) { this.asistentes = asistentes; }

        public double getPromedioPorEvento() { return promedioPorEvento; }
        public void setPromedioPorEvento(double promedioPorEvento) { this.promedioPorEvento = promedioPorEvento; }
    }
}

