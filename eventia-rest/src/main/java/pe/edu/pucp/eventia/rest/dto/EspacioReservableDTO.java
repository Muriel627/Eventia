package pe.edu.pucp.eventia.rest.dto;

import java.util.ArrayList;
import java.util.List;

/** I3 - Espacio para el paso 1 de la solicitud: GET /solicitudes/espacios?fecha=. */
public class EspacioReservableDTO {
    public int idEspacio;
    public String nombre;
    public String tipoEspacio;
    public String ubicacion;
    public int capacidadMaxima;
    public String estado;
    public String oficina;
    public boolean enMantenimiento;
    /** Ej. "Proyector multimedia x1". */
    public List<String> inventario = new ArrayList<>();

    public EspacioReservableDTO() {
    }
}
