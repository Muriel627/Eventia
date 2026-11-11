package pe.edu.pucp.eventia.rest.dto;

/** Cuerpo de POST /espacios y PUT /espacios/{id}. El estado no viaja aqui. */
public class EspacioEstadoRequestDTO {
    private String nombre;
    private String tipoEspacio;
    private String ubicacion;
    private int capacidadMaxima;
    private int idOficina;
    private String estado;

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
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}