package pe.edu.pucp.eventia.rest.dto.usuario;

public class CuentaDTO {
    private int idAsistente;
    private String codigo;
    private String correo;
    private String nombre;
    private String nombreCorto;
    private String tipoCuenta;
    private String cargo;
    private String categoria;
    private String organizacion;
    private boolean administraOficina;
    private String oficina;
    private String rolMasAlto;
    private String token;
    private java.util.List<String> roles = new java.util.ArrayList<>();

    public CuentaDTO() {
    }

    public int getIdAsistente() {
        return idAsistente;
    }

    public void setIdAsistente(int idAsistente) {
        this.idAsistente = idAsistente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombreCorto() {
        return nombreCorto;
    }

    public void setNombreCorto(String nombreCorto) {
        this.nombreCorto = nombreCorto;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(String tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(String organizacion) {
        this.organizacion = organizacion;
    }

    public boolean isAdministraOficina() {
        return administraOficina;
    }

    public void setAdministraOficina(boolean administraOficina) {
        this.administraOficina = administraOficina;
    }

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRolMasAlto() {
        return rolMasAlto;
    }

    public void setRolMasAlto(String rolMasAlto) {
        this.rolMasAlto = rolMasAlto;
    }

    public java.util.List<String> getRoles() {
        return roles;
    }

    public void setRoles(java.util.List<String> roles) {
        this.roles = roles;
    }

}
