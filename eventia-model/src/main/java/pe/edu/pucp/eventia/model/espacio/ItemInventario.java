package pe.edu.pucp.eventia.model.espacio;

import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;

public class ItemInventario {
    private int idItem;
    private Articulo articulo;
    private int cantidad;
    private TipoEstadoRecurso estado = TipoEstadoRecurso.DISPONIBLE;

    public ItemInventario() {
    }

    public ItemInventario(int idItem, Articulo articulo, int cantidad) {
        this.idItem = idItem;
        this.articulo = articulo;
        setCantidad(cantidad);
    }

    /** Compatibilidad con el codigo existente: crea el Articulo a partir del nombre. */
    public ItemInventario(int idItem, String nombre, int cantidad) {
        this(idItem, new Articulo(0, nombre), cantidad);
    }

    public int getIdItem() {
        return idItem;
    }

    public ItemInventario setIdItem(int idItem) {
        this.idItem = idItem;
        return this;
    }

    /** El nombre es el del articulo (una sola fuente de verdad). */
    public String getNombre() {
        return articulo != null ? articulo.getNombre() : null;
    }

    public Articulo getArticulo() {
        return articulo;
    }

    public ItemInventario setArticulo(Articulo articulo) {
        this.articulo = articulo;
        return this;
    }

    public int getCantidad() {
        return cantidad;
    }

    public ItemInventario setCantidad(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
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

    /** Suma unidades (misma regla que sp_insertar_item_inventario cuando el articulo ya existe). */
    public void sumarCantidad(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("La cantidad a sumar debe ser mayor a 0");
        }
        this.cantidad += unidades;
    }

    @Override
    public String toString() {
        return "ItemInventario{id=" + idItem + ", articulo=" + getNombre()
                + ", cantidad=" + cantidad + ", estado=" + estado + "}";
    }
}