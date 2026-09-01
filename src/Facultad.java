import java.util.ArrayList;

public class Facultad {
    private String idFacultad;
    private String nombre;
    private Administrador encargadoAprobacion;
    private ArrayList<Espacio> listaEspacios;
    private String telefonoAnexo;
    private String sitioWebURL;
    private String correoElectronico;

    public Facultad(String idFacultad, String nombre, Administrador encargadoAprobacion,
                    ArrayList<Espacio> listaEspacios, String telefonoAnexo,
                    String sitioWebURL, String correoElectronico) {
        this.idFacultad = idFacultad;
        this.nombre = nombre;
        this.encargadoAprobacion = encargadoAprobacion;
        this.listaEspacios = listaEspacios;
        this.telefonoAnexo = telefonoAnexo;
        this.sitioWebURL = sitioWebURL;
        this.correoElectronico = correoElectronico;
    }

    public String getIdFacultad() {
        return idFacultad;
    }

    public Facultad setIdFacultad(String idFacultad) {
        this.idFacultad = idFacultad;
        return this;
    }

    public String getNombre() {
        return nombre;
    }

    public Facultad setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public Administrador getEncargadoAprobacion() {
        return encargadoAprobacion;
    }

    public Facultad setEncargadoAprobacion(Administrador encargadoAprobacion) {
        this.encargadoAprobacion = encargadoAprobacion;
        return this;
    }

    public ArrayList<Espacio> getListaEspacios() {
        return listaEspacios;
    }

    public Facultad setListaEspacios(ArrayList<Espacio> listaEspacios) {
        this.listaEspacios = listaEspacios;
        return this;
    }

    public String getTelefonoAnexo() {
        return telefonoAnexo;
    }

    public Facultad setTelefonoAnexo(String telefonoAnexo) {
        this.telefonoAnexo = telefonoAnexo;
        return this;
    }

    public String getSitioWebURL() {
        return sitioWebURL;
    }

    public Facultad setSitioWebURL(String sitioWebURL) {
        this.sitioWebURL = sitioWebURL;
        return this;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public Facultad setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
        return this;
    }

    public void addEspacio(Espacio espacio) {
        if (!this.listaEspacios.contains(espacio)) {
            this.listaEspacios.add(espacio);
            System.out.println("Espacio añadido con éxito a " + this.nombre);
        } else {
            System.out.println("Error: Este Espacio ya existe en esta Facultad.");
        }
    }

}
