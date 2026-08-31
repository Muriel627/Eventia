
public abstract class Usuario {
    private String documentoIdentidad;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correoElectronico;
    private Boolean esActivo;

    public Usuario(String documentoIdentidad,String nombres,String apellidoPaterno,String apellidoMaterno,
                   String correoElectronico,Boolean esActivo){
        this.documentoIdentidad=documentoIdentidad;
        this.nombres=nombres;
        this.apellidoPaterno=apellidoPaterno;
        this.apellidoMaterno=apellidoMaterno;
        this.correoElectronico=correoElectronico;
        this.esActivo=esActivo;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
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

    public Boolean getEsActivo() {
        return esActivo;
    }

    public Usuario setEsActivo(Boolean esActivo) {
        this.esActivo = esActivo;
        return this;
    }

}
