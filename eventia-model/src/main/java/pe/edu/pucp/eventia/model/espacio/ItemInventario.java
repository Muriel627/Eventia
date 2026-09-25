package pe.edu.pucp.eventia.model.espacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;

public class ItemInventario {
    private int idItem;
    private String nombre;
    private int cantidad;
    private TipoEstadoRecurso estado;

    public ItemInventario(int idItem, String nombre, int cantidad) {
        this.idItem = idItem;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.estado = TipoEstadoRecurso.DISPONIBLE;
    }
    public ItemInventario(int idItem, String nombre, int cantidad, TipoEstadoRecurso estado) {
        this.idItem = idItem;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.estado = estado;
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
    public TipoEstadoRecurso getEstado() {
        return estado;
    }

    public ItemInventario setEstado(TipoEstadoRecurso estado) {
        this.estado = estado;
        return this;
    }
}
