package pe.edu.pucp.eventia.rest.dto;

/** I3 - Fila de GET /solicitudes/mias?organizador= ("Mis eventos"). */
public class SolicitudResumenDTO {
    public String idEvento;
    public String nombre;
    public String tipoEvento;
    public String tipoModalidad;
    public String estado;
    public String fecha;
    public String horaInicio;
    public String horaFin;
    public int capacidad;
    public int idEspacio;
    public String espacio;
    public String ubicacion;
    public String fechaSolicitud;
    public int inscritos;
    public int enConflicto;

    public SolicitudResumenDTO() {
    }
}
