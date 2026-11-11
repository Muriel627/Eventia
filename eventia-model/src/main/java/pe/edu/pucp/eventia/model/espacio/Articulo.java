package pe.edu.pucp.eventia.model.espacio;

public class Articulo {
    private int idArticulo;
    private String nombre;

    public Articulo() {
    }

    public Articulo(int idArticulo, String nombre) {
        this.idArticulo = idArticulo;
        this.nombre = nombre;
    }

    public int getIdArticulo() {
        return idArticulo;
    }

    public void setIdArticulo(int idArticulo) {
        this.idArticulo = idArticulo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}