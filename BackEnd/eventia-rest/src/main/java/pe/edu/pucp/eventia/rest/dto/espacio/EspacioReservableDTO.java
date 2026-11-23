package pe.edu.pucp.eventia.rest.dto.espacio;

import java.util.ArrayList;
import java.util.List;

public class EspacioReservableDTO {
    public int idEspacio;
    public String nombre;
    public String tipoEspacio;
    public String ubicacion;
    public int capacidadMaxima;
    public String estado;
    public String oficina;
    public boolean enMantenimiento;
    public List<String> inventario = new ArrayList<>();

    public EspacioReservableDTO() {
    }
}
