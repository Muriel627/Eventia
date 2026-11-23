package pe.edu.pucp.eventia.rest.dto.espacio;

public class ArticuloDTO {
    private int idArticulo;
    private String nombre;
    private String categoria;
    private String estado;
    private int espaciosQueLoUsan;

    public int getIdArticulo() { return idArticulo; }
    public void setIdArticulo(int idArticulo) { this.idArticulo = idArticulo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getEspaciosQueLoUsan() { return espaciosQueLoUsan; }
    public void setEspaciosQueLoUsan(int espaciosQueLoUsan) { this.espaciosQueLoUsan = espaciosQueLoUsan; }
}