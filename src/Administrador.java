public class Administrador extends Usuario {
    private String cargo;
    private Facultad facultadRelacionada;
    private UnidadAcademica unidadRelacionada;

    public Administrador(String documentoIdentidad, String codigoPUCP, String nombres, String apellidoPaterno, String apellidoMaterno,
                         String correoElectronico, TipoEstado esActivo, TipoUsuario tipoUsuario, String cargo, Facultad facultadRelacionada,
                         UnidadAcademica unidadRelacionada) {
        super(documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno, correoElectronico, esActivo, tipoUsuario);
        this.cargo = cargo;
        this.facultadRelacionada = facultadRelacionada;
        this.unidadRelacionada = unidadRelacionada;
    }

    public String getCargo() {
        return cargo;
    }

    public Administrador setCargo(String cargo) {
        this.cargo = cargo;
        return this;
    }

    public Facultad getFacultadRelacionada() {
        return facultadRelacionada;
    }

    public Facultad getFacultadRelacionado() {
        return facultadRelacionada;
    }

    public Administrador setFacultadRelacionada(Facultad facultadRelacionada) {
        this.facultadRelacionada = facultadRelacionada;
        return this;
    }

    public Administrador setFacultadRelacionado(Facultad facultadRelacionado) {
        this.facultadRelacionada = facultadRelacionado;
        return this;
    }

    public UnidadAcademica getUnidadRelacionada() {
        return unidadRelacionada;
    }

    public UnidadAcademica getUnidadAcademica() {
        return unidadRelacionada;
    }

    public void setUnidadRelacionada(UnidadAcademica unidadRelacionada) {
        this.unidadRelacionada = unidadRelacionada;
    }

    public void setUnidadAcademica(UnidadAcademica unidadAcademica) {
        this.unidadRelacionada = unidadAcademica;
    }
}
