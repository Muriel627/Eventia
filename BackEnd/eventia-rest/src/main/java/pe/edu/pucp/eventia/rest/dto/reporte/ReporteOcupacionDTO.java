package pe.edu.pucp.eventia.rest.dto.reporte;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ReporteOcupacionDTO implements Serializable {
    private List<UsoOficinaDTO> usoOficinas = new ArrayList<>();
    private List<UsoEspacioDTO> usoEspacios = new ArrayList<>();

    public ReporteOcupacionDTO() {}

    public List<UsoOficinaDTO> getUsoOficinas() { return usoOficinas; }
    public void setUsoOficinas(List<UsoOficinaDTO> usoOficinas) { this.usoOficinas = usoOficinas; }

    public List<UsoEspacioDTO> getUsoEspacios() { return usoEspacios; }
    public void setUsoEspacios(List<UsoEspacioDTO> usoEspacios) { this.usoEspacios = usoEspacios; }

    public static class UsoOficinaDTO implements Serializable {
        private int idOficina;
        private String oficina;
        private int espacios;
        private int eventos;
        private double aforoPromedio;

        public UsoOficinaDTO() {}

        public UsoOficinaDTO(int idOficina, String oficina, int espacios, int eventos, double aforoPromedio) {
            this.idOficina = idOficina;
            this.oficina = oficina;
            this.espacios = espacios;
            this.eventos = eventos;
            this.aforoPromedio = aforoPromedio;
        }

        public int getIdOficina() { return idOficina; }
        public void setIdOficina(int idOficina) { this.idOficina = idOficina; }

        public String getOficina() { return oficina; }
        public void setOficina(String oficina) { this.oficina = oficina; }

        public int getEspacios() { return espacios; }
        public void setEspacios(int espacios) { this.espacios = espacios; }

        public int getEventos() { return eventos; }
        public void setEventos(int eventos) { this.eventos = eventos; }

        public double getAforoPromedio() { return aforoPromedio; }
        public void setAforoPromedio(double aforoPromedio) { this.aforoPromedio = aforoPromedio; }
    }

    public static class UsoEspacioDTO implements Serializable {
        private int idEspacio;
        private String espacio;
        private String tipoEspacio;
        private String oficina;
        private int capacidadMaxima;
        private int usos;
        private int asistentes;
        private double aforoPromedio;

        public UsoEspacioDTO() {}

        public UsoEspacioDTO(int idEspacio, String espacio, String tipoEspacio, String oficina,
                             int capacidadMaxima, int usos, int asistentes, double aforoPromedio) {
            this.idEspacio = idEspacio;
            this.espacio = espacio;
            this.tipoEspacio = tipoEspacio;
            this.oficina = oficina;
            this.capacidadMaxima = capacidadMaxima;
            this.usos = usos;
            this.asistentes = asistentes;
            this.aforoPromedio = aforoPromedio;
        }

        public int getIdEspacio() { return idEspacio; }
        public void setIdEspacio(int idEspacio) { this.idEspacio = idEspacio; }

        public String getEspacio() { return espacio; }
        public void setEspacio(String espacio) { this.espacio = espacio; }

        public String getTipoEspacio() { return tipoEspacio; }
        public void setTipoEspacio(String tipoEspacio) { this.tipoEspacio = tipoEspacio; }

        public String getOficina() { return oficina; }
        public void setOficina(String oficina) { this.oficina = oficina; }

        public int getCapacidadMaxima() { return capacidadMaxima; }
        public void setCapacidadMaxima(int capacidadMaxima) { this.capacidadMaxima = capacidadMaxima; }

        public int getUsos() { return usos; }
        public void setUsos(int usos) { this.usos = usos; }

        public int getAsistentes() { return asistentes; }
        public void setAsistentes(int asistentes) { this.asistentes = asistentes; }

        public double getAforoPromedio() { return aforoPromedio; }
        public void setAforoPromedio(double aforoPromedio) { this.aforoPromedio = aforoPromedio; }
    }
}
