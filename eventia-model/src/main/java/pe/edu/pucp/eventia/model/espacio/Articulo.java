package pe.edu.pucp.eventia.model.espacio;

import pe.edu.pucp.eventia.model.enums.TipoEstado;

public class Articulo {
    private int idArticulo;
    private String nombre;
    private String categoria = "";
    private TipoEstado estado = TipoEstado.ACTIVO;
    private int espaciosQueLoUsan;   // solo lectura: en cuantos espacios esta en uso

    public Articulo() {
    }

    public Articulo(int idArticulo, String nombre) {
        this.idArticulo = idArticulo;
        this.nombre = nombre;
    }

    public Articulo(int idArticulo, String nombre, String categoria, TipoEstado estado) {
        this.idArticulo = idArticulo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.estado = estado;
    }

    public int getIdArticulo() { return idArticulo; }
    public void setIdArticulo(int idArticulo) { this.idArticulo = idArticulo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public TipoEstado getEstado() { return estado; }
    public void setEstado(TipoEstado estado) { this.estado = estado; }
    public int getEspaciosQueLoUsan() { return espaciosQueLoUsan; }
    public void setEspaciosQueLoUsan(int espaciosQueLoUsan) { this.espaciosQueLoUsan = espaciosQueLoUsan; }
}