
public class Usuario {
    private String documentoIdentidad;
    private String codigoPUCP;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correoElectronico;
    private TipoEstado esActivo;
    private TipoUsuario tipoUsuario;
    private Organizador perfilOrganizador;
    private Administrador perfilAdministrador;

    public Usuario(String documentoIdentidad, String codigoPUCP, String nombres,String apellidoPaterno,String apellidoMaterno,
                   String correoElectronico,TipoEstado esActivo, TipoUsuario tipoUsuario){
        this.documentoIdentidad=documentoIdentidad;
        this.codigoPUCP = codigoPUCP;
        this.nombres=nombres;
        this.apellidoPaterno=apellidoPaterno;
        this.apellidoMaterno=apellidoMaterno;
        this.correoElectronico=correoElectronico;
        this.esActivo=esActivo;
        this.tipoUsuario = tipoUsuario;
        this.perfilAdministrador=null;
        this.perfilOrganizador=null;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public String getCodigoPUCP() {
        return codigoPUCP;
    }

    public void setCodigoPUCP(String codigoPUCP) {
        this.codigoPUCP = codigoPUCP;
    }

    public Usuario setDocumentoIdentidad(String documentoIdentidad) {
        this.documentoIdentidad = documentoIdentidad;
        return this;
    }

    public String getNombres() {
        return nombres;
    }

    public Usuario setNombres(String nombres) {
        this.nombres = nombres;
        return this;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public Usuario setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
        return this;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public Usuario setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
        return this;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public Usuario setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
        return this;
    }

    public TipoEstado getEsActivo() {
        return esActivo;
    }

    public void setEsActivo(TipoEstado esActivo) {
        this.esActivo = esActivo;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(TipoUsuario tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public Organizador getPerfilOrganizador() {
        return perfilOrganizador;
    }

    public Usuario setOrganizador(Organizador org) {
        this.perfilOrganizador = org;
        if (org != null && org.getUsuarioOrganizador() != this) {
            org.setUsuarioOrganizador(this);
        }
        return this;
    }

    public Administrador getPerfilAdministrador() {
        return perfilAdministrador;
    }

    public Usuario setAdministrador(Administrador admin) {
        this.perfilAdministrador = admin;
        if (admin != null && admin.getUsuarioAdministrador() != this) {
            admin.setUsuarioAdministrador(this);
        }
        return this;
    }

    public boolean esOrganizador() {
        return perfilOrganizador != null;
    }

    public boolean esAdministrador() {
        return perfilAdministrador != null;
    }
}
