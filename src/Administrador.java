public class Administrador extends Usuario{
    private String cargo;
    private Facultad facultadRelacionado;

    public Administrador(String documentoIdentidad,String nombres,String apellidoPaterno,String apellidoMaterno,
                         String correoElectronico,Boolean esActivo,String cargo,Facultad facultadRelacionado){
        super(documentoIdentidad,nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo);
        this.cargo=cargo;
        this.facultadRelacionado=facultadRelacionado;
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
}
