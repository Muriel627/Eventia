package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.util.ArrayList;

public class Direccion {
    private int idDireccion;
    private String nombre;
    private TipoEstado tipoEstado;
    private ArrayList<Oficina> listaOficinas;

    public Direccion() {
        this.listaOficinas = new ArrayList<>();
        this.tipoEstado = TipoEstado.ACTIVO;
    }

    public Direccion(int idDireccion,String nombre){
        this();
        this.idDireccion=idDireccion;
        this.nombre=nombre;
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
    public void agregarOficina(Oficina oficina) {
        if (oficina != null) {
            this.listaOficinas.add(oficina);
        }
    }

    public void removerOficina(int idOficina) {
        this.listaOficinas.removeIf(o -> o.getIdOficina() == idOficina);
    }

    public void habilitar() {
        this.tipoEstado = TipoEstado.ACTIVO;
    }

    public void darDeBaja() {
        this.tipoEstado = TipoEstado.INACTIVO;
    }
}

