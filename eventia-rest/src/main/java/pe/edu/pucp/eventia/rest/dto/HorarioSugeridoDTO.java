package pe.edu.pucp.eventia.rest.dto;

/** Contrato C1: respuesta de /horario-sugerido. */
public class HorarioSugeridoDTO {
    private String horaInicio;

    public HorarioSugeridoDTO() {
    }

    public HorarioSugeridoDTO(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }
}