package pe.edu.pucp.eventia.rest.dto.reporte;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ReporteAsistenciaDTO implements Serializable {
    private int totalEventos;
    private int totalInscritos;
    private int totalAsistentes;
    private double tasaAsistencia;
    private int aforoPromedio;
    private List<GrupoTipoEventoDTO> grupos = new ArrayList<>();
    private List<DetalleEventoReporteDTO> detalle = new ArrayList<>();

    public ReporteAsistenciaDTO() {}

    public int getTotalEventos() { return totalEventos; }
    public void setTotalEventos(int totalEventos) { this.totalEventos = totalEventos; }

    public int getTotalInscritos() { return totalInscritos; }
    public void setTotalInscritos(int totalInscritos) { this.totalInscritos = totalInscritos; }

    public int getTotalAsistentes() { return totalAsistentes; }
    public void setTotalAsistentes(int totalAsistentes) { this.totalAsistentes = totalAsistentes; }

    public double getTasaAsistencia() { return tasaAsistencia; }
    public void setTasaAsistencia(double tasaAsistencia) { this.tasaAsistencia = tasaAsistencia; }

    public int getAforoPromedio() { return aforoPromedio; }
    public void setAforoPromedio(int aforoPromedio) { this.aforoPromedio = aforoPromedio; }

    public List<GrupoTipoEventoDTO> getGrupos() { return grupos; }
    public void setGrupos(List<GrupoTipoEventoDTO> grupos) { this.grupos = grupos; }

    public List<DetalleEventoReporteDTO> getDetalle() { return detalle; }
    public void setDetalle(List<DetalleEventoReporteDTO> detalle) { this.detalle = detalle; }

    public static class GrupoTipoEventoDTO implements Serializable {
        private String tipoEvento;
        private int eventos;
        private int inscritos;
        private int asistentes;
        private double tasaAsistencia;

        public GrupoTipoEventoDTO() {}

        public GrupoTipoEventoDTO(String tipoEvento, int eventos, int inscritos, int asistentes, double tasaAsistencia) {
            this.tipoEvento = tipoEvento;
            this.eventos = eventos;
            this.inscritos = inscritos;
            this.asistentes = asistentes;
            this.tasaAsistencia = tasaAsistencia;
        }

        public String getTipoEvento() { return tipoEvento; }
        public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

        public int getEventos() { return eventos; }
        public void setEventos(int eventos) { this.eventos = eventos; }

        public int getInscritos() { return inscritos; }
        public void setInscritos(int inscritos) { this.inscritos = inscritos; }

        public int getAsistentes() { return asistentes; }
        public void setAsistentes(int asistentes) { this.asistentes = asistentes; }

        public double getTasaAsistencia() { return tasaAsistencia; }
        public void setTasaAsistencia(double tasaAsistencia) { this.tasaAsistencia = tasaAsistencia; }
    }

    public static class DetalleEventoReporteDTO implements Serializable {
        private String idEvento;
        private String nombreEvento;
        private String tipoEvento;
        private String fecha;
        private String espacio;
        private String oficina;
        private int inscritos;
        private int asistentes;
        private double tasaAsistencia;

        public DetalleEventoReporteDTO() {}

        public String getIdEvento() { return idEvento; }
        public void setIdEvento(String idEvento) { this.idEvento = idEvento; }

        public String getNombreEvento() { return nombreEvento; }
        public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }

        public String getTipoEvento() { return tipoEvento; }
        public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

        public String getFecha() { return fecha; }
        public void setFecha(String fecha) { this.fecha = fecha; }

        public String getEspacio() { return espacio; }
        public void setEspacio(String espacio) { this.espacio = espacio; }

        public String getOficina() { return oficina; }
        public void setOficina(String oficina) { this.oficina = oficina; }

        public int getInscritos() { return inscritos; }
        public void setInscritos(int inscritos) { this.inscritos = inscritos; }

        public int getAsistentes() { return asistentes; }
        public void setAsistentes(int asistentes) { this.asistentes = asistentes; }

        public double getTasaAsistencia() { return tasaAsistencia; }
        public void setTasaAsistencia(double tasaAsistencia) { this.tasaAsistencia = tasaAsistencia; }
    }
}
