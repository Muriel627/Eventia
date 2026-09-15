package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.util.ArrayList;

public class Oficina {
    private int idOficina;
    private String nombre;
    private Administrador encargadoAdministrador;
    private ArrayList<Espacio> listaEspacios;
    private String telefonoAnexo;
    private String sitioWebUrl;
    private String correoElectronico;
    private TipoEstado tipoEstado;

    public Oficina(int idOficina,String nombre,Administrador encargadoAdministrador,String telefonoAnexo,String sitioWebUrl,
                   String correoElectronico,TipoEstado tipoEstado){
        this.idOficina=idOficina;
        this.nombre=nombre;
        this.encargadoAdministrador=encargadoAdministrador;
        this.telefonoAnexo=telefonoAnexo;
        this.sitioWebUrl=sitioWebUrl;
        this.correoElectronico=correoElectronico;
        this.tipoEstado=tipoEstado;
        this.listaEspacios=new ArrayList<>();
    }

    public int getIdOficina() {
        return idOficina;
    }

    public Oficina setIdOficina(int idOficina) {
        this.idOficina = idOficina;
        return this;
    }

    public String getNombre() {
        return nombre;
    }

    public Oficina setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public Administrador getEncargadoAdministrador() {
        return encargadoAdministrador;
    }

    public Oficina setEncargadoAdministrador(Administrador encargadoAdministrador) {
        this.encargadoAdministrador = encargadoAdministrador;
        return this;
    }

    public ArrayList<Espacio> getListaEspacios() {
        return listaEspacios;
    }

    public Oficina setListaEspacios(ArrayList<Espacio> listaEspacios) {
        this.listaEspacios = listaEspacios;
        return this;
    }

    public String getTelefonoAnexo() {
        return telefonoAnexo;
    }

    public Oficina setTelefonoAnexo(String telefonoAnexo) {
        this.telefonoAnexo = telefonoAnexo;
        return this;
    }

    public String getSitioWebUrl() {
        return sitioWebUrl;
    }

    public Oficina setSitioWebUrl(String sitioWebUrl) {
        this.sitioWebUrl = sitioWebUrl;
        return this;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public Oficina setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
        return this;
    }

    public TipoEstado getTipoEstado() {
        return tipoEstado;
    }

    public Oficina setTipoEstado(TipoEstado tipoEstado) {
        this.tipoEstado = tipoEstado;
        return this;
    }
}
