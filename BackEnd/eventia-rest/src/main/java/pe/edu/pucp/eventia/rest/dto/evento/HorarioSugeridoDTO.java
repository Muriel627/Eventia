package pe.edu.pucp.eventia.rest.dto.evento;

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