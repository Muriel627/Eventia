package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import pe.edu.pucp.eventia.model.CategoriaUsuario;



public class TipoUsuario {
    private int idTipoUsuario;
    private CategoriaUsuario categoriaUsuario;
    private int nivelPrioridad;
    private boolean puedeReservar;

    public TipoUsuario(int idTipoUsuario, CategoriaUsuario categoriaUsuario, int nivelPrioridad, boolean puedeReservar) {
        this.idTipoUsuario = idTipoUsuario;
        this.categoriaUsuario = categoriaUsuario;
        this.nivelPrioridad = nivelPrioridad;
        this.puedeReservar = puedeReservar;
    }

    public int getIdTipoUsuario() {
        return idTipoUsuario;
    }

    public void setIdTipoUsuario(int idTipoUsuario) {
        this.idTipoUsuario = idTipoUsuario;
    }

    public CategoriaUsuario getCategoriaUsuario() {
        return categoriaUsuario;
    }

    public void setCategoriaUsuario(CategoriaUsuario categoriaUsuario) {
        this.categoriaUsuario = categoriaUsuario;
    }

    public boolean isPuedeReservar() { return puedeReservar; }

    public void setPuedeReservar(boolean puedeReservar) { this.puedeReservar = puedeReservar; }

    public int getNivelPrioridad() {
        return nivelPrioridad;
    }

    public void setNivelPrioridad(int nivelPrioridad) {
        this.nivelPrioridad = nivelPrioridad;
        this.puedeReservar = puedeReservar;
    }

    public boolean esAprobadoPor(TipoUsuario tipoUsuario) {
        return tipoUsuario.getNivelPrioridad() <= this.nivelPrioridad;
    }
}

