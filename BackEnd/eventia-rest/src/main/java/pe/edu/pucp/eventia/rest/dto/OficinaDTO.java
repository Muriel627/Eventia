package pe.edu.pucp.eventia.rest.dto;

/** Oficina (RF-02). idDireccion e idAdministrador solo se eligen al registrar: al editar son fijos. */
public class OficinaDTO {
    private int idOficina;
    private String nombre;
    private String telefonoAnexo;
    private String correoElectronico;
    private String sitioWebUrl;
    private String estado;
    private int idDireccion;
    private String direccion;
    private Integer idAdministrador;
    private String administrador;
    private String cargoAdministrador;
    private int cantidadEspacios;

    public OficinaDTO() {
    }

    public int getIdOficina() {
        return idOficina;
    }

    public void setIdOficina(int idOficina) {
        this.idOficina = idOficina;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefonoAnexo() {
        return telefonoAnexo;
    }

    public void setTelefonoAnexo(String telefonoAnexo) {
        this.telefonoAnexo = telefonoAnexo;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public String getSitioWebUrl() {
        return sitioWebUrl;
    }

    public void setSitioWebUrl(String sitioWebUrl) {
        this.sitioWebUrl = sitioWebUrl;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIdDireccion() {
        return idDireccion;
    }

    public void setIdDireccion(int idDireccion) {
        this.idDireccion = idDireccion;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Integer getIdAdministrador() {
        return idAdministrador;
    }

    public void setIdAdministrador(Integer idAdministrador) {
        this.idAdministrador = idAdministrador;
    }

    public String getAdministrador() {
        return administrador;
    }

    public void setAdministrador(String administrador) {
        this.administrador = administrador;
    }

    public String getCargoAdministrador() {
        return cargoAdministrador;
    }

    public void setCargoAdministrador(String cargoAdministrador) {
        this.cargoAdministrador = cargoAdministrador;
    }

    public int getCantidadEspacios() {
        return cantidadEspacios;
    }

    public void setCantidadEspacios(int cantidadEspacios) {
        this.cantidadEspacios = cantidadEspacios;
    }
}