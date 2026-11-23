package pe.edu.pucp.eventia.rest.dto.usuario;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HistorialOrganizadorDTO implements Serializable {
    private int idOrganizador;
    private String nombre;
    private String cargo;
    private String correo;
    private String descripcion;
    private String categoria;
    private int nivelPrioridad;
    private boolean tieneOportunidad = true;
    private int eventosOrganizados;
    private int eventosTerminados;
    private int actasEvaluadas;
    private int incidentesRegistrados;
    private double ratingTotal = 5.0;
    private List<EventoHistorialDTO> eventos = new ArrayList<>();

    public HistorialOrganizadorDTO() {}

    public int getIdOrganizador() { return idOrganizador; }
    public void setIdOrganizador(int idOrganizador) { this.idOrganizador = idOrganizador; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getNivelPrioridad() { return nivelPrioridad; }
    public void setNivelPrioridad(int nivelPrioridad) { this.nivelPrioridad = nivelPrioridad; }

    public boolean isTieneOportunidad() { return tieneOportunidad; }
    public void setTieneOportunidad(boolean tieneOportunidad) { this.tieneOportunidad = tieneOportunidad; }

    public int getEventosOrganizados() { return eventosOrganizados; }
    public void setEventosOrganizados(int eventosOrganizados) { this.eventosOrganizados = eventosOrganizados; }

    public int getEventosTerminados() { return eventosTerminados; }
    public void setEventosTerminados(int eventosTerminados) { this.eventosTerminados = eventosTerminados; }

    public int getActasEvaluadas() { return actasEvaluadas; }
    public void setActasEvaluadas(int actasEvaluadas) { this.actasEvaluadas = actasEvaluadas; }

    public int getIncidentesRegistrados() { return incidentesRegistrados; }
    public void setIncidentesRegistrados(int incidentesRegistrados) { this.incidentesRegistrados = incidentesRegistrados; }

    public double getRatingTotal() { return ratingTotal; }
    public void setRatingTotal(double ratingTotal) { this.ratingTotal = ratingTotal; }

    public List<EventoHistorialDTO> getEventos() { return eventos; }
    public void setEventos(List<EventoHistorialDTO> eventos) { this.eventos = eventos; }

    public static class EventoHistorialDTO implements Serializable {
        private String idEvento;
        private String nombreEvento;
        private String tipoEvento;
        private String tipoModalidad;
        private String estado;
        private String fecha;
        private String horaInicio;
        private String horaFin;
        private String horario;
        private String espacio;
        private String idActa;
        private int puntaje;
        private boolean huboDanios;
        private String detalleDanios;
        private String estadoEquipamientoFinal;
        private String comentarios;

        public EventoHistorialDTO() {}

        public String getIdEvento() { return idEvento; }
        public void setIdEvento(String idEvento) { this.idEvento = idEvento; }

        public String getNombreEvento() { return nombreEvento; }
        public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }

        public String getTipoEvento() { return tipoEvento; }
        public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

        public String getTipoModalidad() { return tipoModalidad; }
        public void setTipoModalidad(String tipoModalidad) { this.tipoModalidad = tipoModalidad; }

        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }

        public String getFecha() { return fecha; }
        public void setFecha(String fecha) { this.fecha = fecha; }

        public String getHoraInicio() { return horaInicio; }
        public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

        public String getHoraFin() { return horaFin; }
        public void setHoraFin(String horaFin) { this.horaFin = horaFin; }

        public String getHorario() { return horario; }
        public void setHorario(String horario) { this.horario = horario; }

        public String getEspacio() { return espacio; }
        public void setEspacio(String espacio) { this.espacio = espacio; }

        public String getIdActa() { return idActa; }
        public void setIdActa(String idActa) { this.idActa = idActa; }

        public int getPuntaje() { return puntaje; }
        public void setPuntaje(int puntaje) { this.puntaje = puntaje; }

        public boolean isHuboDanios() { return huboDanios; }
        public void setHuboDanios(boolean huboDanios) { this.huboDanios = huboDanios; }

        public String getDetalleDanios() { return detalleDanios; }
        public void setDetalleDanios(String detalleDanios) { this.detalleDanios = detalleDanios; }

        public String getEstadoEquipamientoFinal() { return estadoEquipamientoFinal; }
        public void setEstadoEquipamientoFinal(String estadoEquipamientoFinal) { this.estadoEquipamientoFinal = estadoEquipamientoFinal; }

        public String getComentarios() { return comentarios; }
        public void setComentarios(String comentarios) { this.comentarios = comentarios; }
    }
}

