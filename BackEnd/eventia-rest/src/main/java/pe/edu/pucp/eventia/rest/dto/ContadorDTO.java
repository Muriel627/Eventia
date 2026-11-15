package pe.edu.pucp.eventia.rest.dto;

/** Respuesta numerica simple (no leidas, marcadas, etc.). */
public class ContadorDTO {
    private int cantidad;

    public ContadorDTO() {
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
