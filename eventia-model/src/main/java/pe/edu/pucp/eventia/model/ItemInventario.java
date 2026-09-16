package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

public class ItemInventario {
    private int idItem;
    private String nombre;
    private int cantidad;

    public ItemInventario(int idItem, String nombre, int cantidad) {
        this.idItem = idItem;
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    public int getIdItem() {
        return idItem;
    }

    public ItemInventario setIdItem(int idItem) {
        this.idItem = idItem;
        return this;
    }

    public String getNombre() {
        return nombre;
    }

    public ItemInventario setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public int getCantidad() {
        return cantidad;
    }

    public ItemInventario setCantidad(int cantidad) {
        this.cantidad = cantidad;
        return this;
    }
}
