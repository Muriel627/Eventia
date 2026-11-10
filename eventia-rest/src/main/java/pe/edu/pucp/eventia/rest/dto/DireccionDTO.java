package pe.edu.pucp.eventia.rest.dto;

/** Direccion universitaria (RF-02). cantidadOficinas es de solo lectura. */
public class DireccionDTO {
    private int idDireccion;
    private String nombre;
    private String estado;
    private int cantidadOficinas;

    public DireccionDTO() {
    }

    public int getIdDireccion() {
        return idDireccion;
    }

    public void setIdDireccion(int idDireccion) {
        this.idDireccion = idDireccion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getCantidadOficinas() {
        return cantidadOficinas;
    }

    public void setCantidadOficinas(int cantidadOficinas) {
        this.cantidadOficinas = cantidadOficinas;
    }
}