package pe.edu.pucp.eventia.rest.dto.reporte;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ReporteVolumenDTO implements Serializable {
    private List<EvolucionMesDTO> evolucionMensual = new ArrayList<>();
    private List<VolumenFacultadDTO> volumenFacultades = new ArrayList<>();

    public ReporteVolumenDTO() {}

    public List<EvolucionMesDTO> getEvolucionMensual() { return evolucionMensual; }
    public void setEvolucionMensual(List<EvolucionMesDTO> evolucionMensual) { this.evolucionMensual = evolucionMensual; }

    public List<VolumenFacultadDTO> getVolumenFacultades() { return volumenFacultades; }
    public void setVolumenFacultades(List<VolumenFacultadDTO> volumenFacultades) { this.volumenFacultades = volumenFacultades; }

    public static class EvolucionMesDTO implements Serializable {
        private int anio;
        private int mes;
        private int eventos;
        private int inscritos;
        private int asistentes;

        public EvolucionMesDTO() {}
        public EvolucionMesDTO(int anio, int mes, int eventos, int inscritos, int asistentes) {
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

    public static class VolumenFacultadDTO implements Serializable {
        private String facultad;
        private int eventos;
        private int inscritos;
        private int asistentes;
        private double promedioPorEvento;

        public VolumenFacultadDTO() {}
        public VolumenFacultadDTO(String facultad, int eventos, int inscritos, int asistentes, double promedioPorEvento) {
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

