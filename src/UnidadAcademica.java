/*faltaba la clase unidad academica*/
import java.util.ArrayList;

public class UnidadAcademica {

    private int idUnidadAcademica;
    private String nombre;
    /* faltan los enums */
    private TipoUnidad tipoUnidad;
    private TipoEstado estado;

    private ArrayList<Facultad> facultades;
    private ArrayList<Espacio> listaEspacios;
    private Administrador encargadoAprobacion;

    private String telefonoAnexo;
    private String sitioWebURL;
    private String correoElectronico;

    public UnidadAcademica(int idUnidadAcademica, String nombre,
            TipoUnidad tipoUnidad, TipoEstado estado, ArrayList<Facultad> facultades,
            ArrayList<Espacio> listaEspacios, Administrador encargadoAprobacion,
            String telefonoAnexo, String sitioWebURL, String correoElectronico) {
        this.idUnidadAcademica = idUnidadAcademica;
        this.nombre = nombre;
        this.tipoUnidad = tipoUnidad;
        this.estado = estado;
        this.facultades = facultades;
        this.listaEspacios = listaEspacios;
        this.encargadoAprobacion = encargadoAprobacion;
        this.telefonoAnexo = telefonoAnexo;
        this.sitioWebURL = sitioWebURL;
        this.correoElectronico = correoElectronico;
    }

    public int getIdUnidadAcademica() {
        return idUnidadAcademica;
    }
    public UnidadAcademica setIdUnidadAcademica(int idUnidadAcademica) {
        this.idUnidadAcademica = idUnidadAcademica;
        return this;
    }

    public String getNombre() {
        return nombre;
    }
    public UnidadAcademica setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public TipoUnidad getTipoUnidad() {
        return tipoUnidad;
    }
    public UnidadAcademica setTipoUnidad(TipoUnidad tipoUnidad) {
        this.tipoUnidad = tipoUnidad;
        return this;
    }

    public TipoEstado getEstado() {
        return estado;
    }
    public UnidadAcademica setEstado(TipoEstado estado) {
        this.estado = estado;
        return this;
    }

    public ArrayList<Facultad> getFacultades() {
        return facultades;
    }
    public UnidadAcademica setFacultades(ArrayList<Facultad> facultades) {
        this.facultades = facultades;
        return this;
    }

    public ArrayList<Espacio> getListaEspacios() {
        return listaEspacios;
    }
    public UnidadAcademica setListaEspacios(ArrayList<Espacio> listaEspacios) {
        this.listaEspacios = listaEspacios;
        return this;
    }

    public ArrayList<Espacio> getEspacios() {
        return listaEspacios;
    }
    public UnidadAcademica setEspacios(ArrayList<Espacio> espacios) {
        this.listaEspacios = espacios;
        return this;
    }

    public Administrador getEncargadoAprobacion() {
        return encargadoAprobacion;
    }
    public UnidadAcademica setEncargadoAprobacion(Administrador encargadoAprobacion) {
        this.encargadoAprobacion = encargadoAprobacion;
        return this;
    }

    public String getTelefonoAnexo() {
        return telefonoAnexo;
    }
    public UnidadAcademica setTelefonoAnexo(String telefonoAnexo) {
        this.telefonoAnexo = telefonoAnexo;
        return this;
    }

    public String getSitioWebURL() {
        return sitioWebURL;
    }
    public UnidadAcademica setSitioWebURL(String sitioWebURL) {
        this.sitioWebURL = sitioWebURL;
        return this;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }
    public UnidadAcademica setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
        return this;
    }

}
