package pe.edu.pucp.eventia.model.espacio;
import pe.edu.pucp.eventia.model.enums.TipoEstado;

import java.util.ArrayList;

/**
 * Direccion organizativa de la PUCP (ej. Direccion de Asuntos Estudiantiles).
 * Agrupa varias Oficinas (tabla puente DIRECCION_OFICINA). RF-02.
 */
public class Direccion {
    private int idDireccion;
    private String nombre;
    private TipoEstado tipoEstado;
    private ArrayList<Oficina> listaOficinas;

    public Direccion() {
        this.listaOficinas = new ArrayList<>();
        this.tipoEstado = TipoEstado.ACTIVO;
    }

    public Direccion(int idDireccion, String nombre) {
        this();
        this.idDireccion = idDireccion;
        this.nombre = nombre;
    }

    public Direccion(int idDireccion, String nombre, TipoEstado tipoEstado) {
        this(idDireccion, nombre);
        this.tipoEstado = tipoEstado;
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
        this.listaOficinas = (listaOficinas != null) ? listaOficinas : new ArrayList<>();
        return this;
    }

    /** Agrega la oficina si no es nula y no estaba ya en la lista (mismo ID). */
    public void agregarOficina(Oficina oficina) {
        if (oficina != null && buscarOficina(oficina.getIdOficina()) == null) {
            this.listaOficinas.add(oficina);
        }
    }

    public void removerOficina(int idOficina) {
        this.listaOficinas.removeIf(o -> o.getIdOficina() == idOficina);
    }

    /** Devuelve la oficina con ese ID o null. Las oficinas aun sin guardar (ID 0) no se buscan. */
    public Oficina buscarOficina(int idOficina) {
        if (idOficina <= 0) {
            return null;
        }
        for (Oficina o : this.listaOficinas) {
            if (o.getIdOficina() == idOficina) {
                return o;
            }
        }
        return null;
    }

    public int obtenerCantidadOficinas() {
        return this.listaOficinas.size();
    }

    public boolean estaActiva() {
        return this.tipoEstado == TipoEstado.ACTIVO;
    }

    public void habilitar() {
        this.tipoEstado = TipoEstado.ACTIVO;
    }

    public void darDeBaja() {
        this.tipoEstado = TipoEstado.INACTIVO;
    }

    @Override
    public String toString() {
        return "Direccion{id=" + idDireccion + ", nombre='" + nombre + "', estado=" + tipoEstado
                + ", oficinas=" + listaOficinas.size() + "}";
    }
}


