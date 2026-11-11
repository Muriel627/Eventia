package pe.edu.pucp.eventia.rest.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * I3 - Cuerpo de POST /solicitudes y PUT /solicitudes/{idEvento}.
 * Fechas como texto: fecha "2026-11-20", horas "15:00".
 * organizador: Sesion.Identificador (codigo PUCP o correo, contrato C6).
 */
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
