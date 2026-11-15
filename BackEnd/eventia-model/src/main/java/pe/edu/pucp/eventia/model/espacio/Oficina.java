package pe.edu.pucp.eventia.model.espacio;

import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.usuario.Administrador;

import java.util.ArrayList;

/**
 * Oficina de la PUCP dueña de espacios fisicos. Su administrador encargado
 * da el segundo visto bueno de los eventos (RF-02, RF-08).
 * En la BD la relacion con el administrador esta en ADMINISTRADOR.idOficina.
 */
public class Oficina {
    private int idOficina;
    private String nombre;
    private Administrador encargadoAdministrador;
    private ArrayList<Espacio> listaEspacios;
    private String telefonoAnexo;
    private String sitioWebUrl;
    private String correoElectronico;
    private TipoEstado tipoEstado;

    public Oficina() {
        this.listaEspacios = new ArrayList<>();
        this.tipoEstado = TipoEstado.ACTIVO;
    }

    public Oficina(int idOficina, String nombre, Administrador encargadoAdministrador, String telefonoAnexo,
                   String sitioWebUrl, String correoElectronico, TipoEstado tipoEstado) {
        this();
        this.idOficina = idOficina;
        this.nombre = nombre;
        this.encargadoAdministrador = encargadoAdministrador;
        this.telefonoAnexo = telefonoAnexo;
        this.sitioWebUrl = sitioWebUrl;
        this.correoElectronico = correoElectronico;
        this.tipoEstado = tipoEstado;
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
        this.listaEspacios = (listaEspacios != null) ? listaEspacios : new ArrayList<>();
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

    /** Agrega el espacio (sin duplicar por ID) y lo marca como perteneciente a esta oficina. */
    public void agregarEspacio(Espacio espacio) {
        if (espacio == null) {
            return;
        }
        if (espacio.getIdEspacio() > 0) {
            for (Espacio e : this.listaEspacios) {
                if (e.getIdEspacio() == espacio.getIdEspacio()) {
                    return;
                }
            }
        }
        this.listaEspacios.add(espacio);
        espacio.setOficinaResponsable(this);
    }

    public void removerEspacio(int idEspacio) {
        this.listaEspacios.removeIf(e -> e.getIdEspacio() == idEspacio);
    }

    public ArrayList<Espacio> obtenerEspaciosDisponibles() {
        ArrayList<Espacio> disponibles = new ArrayList<>();
        for (Espacio e : this.listaEspacios) {
            if (e.getEstado() == TipoEstadoRecurso.DISPONIBLE) {
                disponibles.add(e);
            }
        }
        return disponibles;
    }

    public int obtenerCantidadEspaciosDisponibles() {
        return obtenerEspaciosDisponibles().size();
    }

    public boolean estaActiva() {
        return this.tipoEstado == TipoEstado.ACTIVO;
    }

    public boolean tieneAdministrador() {
        return this.encargadoAdministrador != null;
    }

    public void habilitar() {
        this.tipoEstado = TipoEstado.ACTIVO;
    }

    public void darDeBaja() {
        this.tipoEstado = TipoEstado.INACTIVO;
    }

    public void removerAdministrador() {
        this.encargadoAdministrador = null;
    }

    @Override
    public String toString() {
        return "Oficina{id=" + idOficina + ", nombre='" + nombre + "', anexo=" + telefonoAnexo
                + ", correo=" + correoElectronico + ", web=" + sitioWebUrl + ", estado=" + tipoEstado + "}";
    }
}