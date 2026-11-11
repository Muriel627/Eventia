package pe.edu.pucp.eventia.rest.dto;

/** Respuesta de GET /espacios y GET /espacios/{id}. */
public class EspacioDTO {
    private int idEspacio;
    private String nombre;
    private String tipoEspacio;
    private String ubicacion;
    private int capacidadMaxima;
    private int idOficina;
    private String nombreOficina;
    private String estado;

    public int getIdEspacio() { return idEspacio; }
    public void setIdEspacio(int idEspacio) { this.idEspacio = idEspacio; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoEspacio() { return tipoEspacio; }
    public void setTipoEspacio(String tipoEspacio) { this.tipoEspacio = tipoEspacio; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public int getCapacidadMaxima() { return capacidadMaxima; }
    public void setCapacidadMaxima(int capacidadMaxima) { this.capacidadMaxima = capacidadMaxima; }
    public int getIdOficina() { return idOficina; }
    public void setIdOficina(int idOficina) { this.idOficina = idOficina; }
    public String getNombreOficina() { return nombreOficina; }
    public void setNombreOficina(String nombreOficina) { this.nombreOficina = nombreOficina; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}