import java.util.ArrayList;

public class Organizador{

    private String cargo;
    private Usuario usuarioOrganizador;
    private double rating;
    private ArrayList<Evento>listaEvento;
    private int telefonoContacto;
    private String descripcion;
    public Organizador(String cargo,Usuario usuarioOrganizador,double rating,int telefonoContacto,
                       String descripcion){
        this.cargo=cargo;
        this.usuarioOrganizador=usuarioOrganizador;
        this.rating=rating;
        this.telefonoContacto=telefonoContacto;
        this.descripcion=descripcion;
        this.listaEvento=new ArrayList<>();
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

    public Usuario getUsuarioOrganizador() {
        return usuarioOrganizador;
    }

    public Organizador setUsuarioOrganizador(Usuario usuarioOrganizador) {
        this.usuarioOrganizador = usuarioOrganizador;
        return this;
    }
}
