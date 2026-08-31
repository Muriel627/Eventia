import java.util.ArrayList;

public class Organizador extends Usuario{
    private TipoOrganizador tipo;
    private String areaOCargo;
    private ArrayList<Usuario> listaUsuarioOrganizacion;

    public Organizador(String documentoIdentidad,String nombres,String apellidoPaterno,String apellidoMaterno,
                       String correoElectronico,Boolean esActivo,TipoOrganizador tipo,String areaOCargo){
        super(documentoIdentidad,nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo);
        this.tipo=tipo;
        this.areaOCargo=areaOCargo;
        this.listaUsuarioOrganizacion=new ArrayList<>();
    }
    public TipoOrganizador getTipo() {
        return tipo;
    }

    public Organizador setTipo(TipoOrganizador tipo) {
        this.tipo = tipo;
        return this;
    }

    public String getAreaOCargo() {
        return areaOCargo;
    }

    public Organizador setAreaOCargo(String areaOCargo) {
        this.areaOCargo = areaOCargo;
        return this;
    }

    public ArrayList<Usuario> getListaUsuarioOrganizacion() {
        return listaUsuarioOrganizacion;
    }

    public void addUsuarioOrganizacion(Usuario usuario){
        if (this.tipo == TipoOrganizador.AGRUPACION_ESTUDIANTIL) {
            if (!this.listaUsuarioOrganizacion.contains(usuario)) {
                this.listaUsuarioOrganizacion.add(usuario);
                System.out.println("Usuario añadido con éxito a la organización.");
            } else {
                System.out.println("Error: El usuario ya pertenece a esta organización.");
            }
        } else {
            System.out.println("Error: Solo las Agrupaciones Estudiantiles pueden tener miembros.");
        }
    }

    public void eliminarUsuarioOrganizacion(Usuario usuario){
        boolean eliminado = this.listaUsuarioOrganizacion.remove(usuario);
        if (eliminado) {
            System.out.println("Usuario eliminado de la organización.");
        } else {
            System.out.println("Error: El usuario no se encontró en esta organización.");
        }
    }

}
