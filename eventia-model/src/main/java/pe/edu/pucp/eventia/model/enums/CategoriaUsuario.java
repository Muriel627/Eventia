package pe.edu.pucp.eventia.model.enums;

public enum CategoriaUsuario {
    ALTAS_AUTORIDADES(1, true),
    AUTORIDADES_UNIDAD_ACADEMICA(2, true),
    CARGOS_ACADEMICOS(3, true),
    CARGOS_ADMINISTRATIVOS(3, true),
    AGRUPACION_ESTUDIANTIL(4, true),
    PERSONAL_ADMINISTRATIVO(4, true),
    ESTUDIANTE(5, false);

    /** Desde este nivel hacia arriba (1, 2, 3) no se necesita el visto bueno de una autoridad. */
    public static final int NIVEL_SIN_AUTORIDAD = 3;

    private final int nivelPrioridad;
    private final boolean puedeReservar;

    CategoriaUsuario(int nivelPrioridad, boolean puedeReservar) {
        this.nivelPrioridad = nivelPrioridad;
        this.puedeReservar = puedeReservar;
    }

    public int getNivelPrioridad() {
        return nivelPrioridad;
    }

    public boolean isPuedeReservar() {
        return puedeReservar;
    }

    /** true si su solicitud necesita primero el visto bueno de una AUTORIDAD. */
    public boolean isRequiereVistoBuenoAutoridad() {
        return puedeReservar && nivelPrioridad > NIVEL_SIN_AUTORIDAD;
    }
}