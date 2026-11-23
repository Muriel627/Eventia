package pe.edu.pucp.eventia.rest.dto.evento;

import java.util.ArrayList;
import java.util.List;

public class SolicitudDTO {
    public String idEvento;
    public String organizador;
    public int idEspacio;
    public String fecha;
    public String horaInicio;
    public String horaFin;
    public int capacidad;
    public String nombre;
    public String descripcion;
    public String tipoEvento;
    public String modalidad;
    public String urlTransmision;
    public List<String> requisitos = new ArrayList<>();
    public String justificacionConflicto;

    public SolicitudDTO() {
    }
}
