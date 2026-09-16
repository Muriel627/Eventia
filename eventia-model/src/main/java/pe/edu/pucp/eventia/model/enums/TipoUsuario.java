<<<<<<< HEAD:eventia-model/src/main/java/pe/edu/pucp/eventia/model/TipoUsuario.java
﻿package pe.edu.pucp.eventia.model;
=======
package pe.edu.pucp.eventia.model.enums;
public enum TipoUsuario {
    ALTAS_AUTORIDADES(1, true),
    AUTORIDADES_UNIDAD_ACADEMICA(2, true),
    CARGOS_ACADEMICOS(3, true),
    CARGOS_ADMINISTRATIVOS(3, true),
    AGRUPACION_ESTUDIANTIL(4, true),
    PERSONAL_ADMINISTRATIVO(4, true),
    ESTUDIANTE(5, false); // el único que no puede reservar directamente
>>>>>>> origin/main:eventia-model/src/main/java/pe/edu/pucp/eventia/model/enums/TipoUsuario.java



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

