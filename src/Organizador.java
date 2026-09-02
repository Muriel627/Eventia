import java.util.ArrayList;

public class Organizador extends Usuario{

    private String cargo;

    public Organizador(String documentoIdentidad, String codigoPUCP, String nombres,String apellidoPaterno,String apellidoMaterno,
                       String correoElectronico,TipoEstado esActivo, TipoUsuario tipoUsuario,String cargo){
        super(documentoIdentidad,codigoPUCP, nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo, tipoUsuario);
        this.cargo=cargo;
    }
    public String getCargo() {
        return cargo;
    }

    public Organizador setCargo(String cargo) {
        this.cargo = cargo;
        return this;
    }

    public String getAreaOCargo() {
        return cargo;
    }

    public Organizador setAreaOCargo(String cargo) {
        this.cargo = cargo;
        return this;
    }
}
