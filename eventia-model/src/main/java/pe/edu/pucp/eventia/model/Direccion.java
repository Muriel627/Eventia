package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.util.ArrayList;

public class Direccion {
    private int idDireccion;
    private String nombre;
    private TipoEstado tipoEstado;
    private ArrayList<Oficina> listaOficinas;
    public Direccion(int idDireccion,String nombre,TipoEstado tipoEstado){
        this.idDireccion=idDireccion;
        this.nombre=nombre;
        this.tipoEstado=tipoEstado;
        this.listaOficinas=new ArrayList<>();
    }

    public int getIdDireccion() {
        return idDireccion;
    }

    public Direccion setIdDireccion(int idDireccion) {
        this.idDireccion = idDireccion;
        return this;
    }

    public String getNombre() {
        return nombre;
    }

    public Direccion setNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public TipoEstado getTipoEstado() {
        return tipoEstado;
    }

    public Direccion setTipoEstado(TipoEstado tipoEstado) {
        this.tipoEstado = tipoEstado;
        return this;
    }

    public ArrayList<Oficina> getListaOficinas() {
        return listaOficinas;
    }

    public Direccion setListaOficinas(ArrayList<Oficina> listaOficinas) {
        this.listaOficinas = listaOficinas;
        return this;
    }
}
