package pe.edu.pucp.eventia.rest.dto;

/** Item del inventario: respuesta y cuerpo de POST /espacios/{id}/inventario. */
public class ItemInventarioDTO {
    private int idItem;
    private String nombre;
    private int cantidad;

    public int getIdItem() { return idItem; }
    public void setIdItem(int idItem) { this.idItem = idItem; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}