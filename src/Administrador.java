public class Administrador extends Usuario{
    private String cargo;
    private Facultad facultadRelacionado;
    private UnidadAcademica unidadAcademica;

    public Administrador(String documentoIdentidad, String codigoPUCP, String nombres,String apellidoPaterno,String apellidoMaterno,
                         String correoElectronico,Estado esActivo, TipoUsuario tipoUsuario,String cargo,Facultad facultadRelacionado,
                         UnidadAcademica unidadRelacionado){
        super(documentoIdentidad,codigoPUCP, nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo, tipoUsuario);
        this.cargo=cargo;
        this.facultadRelacionado=facultadRelacionado;
        this.unidadAcademica = unidadRelacionado;
    }
    public String getCargo() {
        return cargo;
    }

    public Administrador setCargo(String cargo) {
        this.cargo = cargo;
        return this;
    }

    public Facultad getFacultadRelacionado() {
        return facultadRelacionado;
    }

    public Administrador setFacultadRelacionado(Facultad facultadRelacionado) {
        this.facultadRelacionado = facultadRelacionado;
        return this;
    }

    public UnidadAcademica getUnidadAcademica() {
        return unidadAcademica;
    }

    public void setUnidadAcademica(UnidadAcademica unidadAcademica) {
        this.unidadAcademica = unidadAcademica;
    }
}
