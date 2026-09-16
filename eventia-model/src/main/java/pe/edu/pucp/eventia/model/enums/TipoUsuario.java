package pe.edu.pucp.eventia.model.enums;
public enum TipoUsuario {
    ALTAS_AUTORIDADES(1, true),
    AUTORIDADES_UNIDAD_ACADEMICA(2, true),
    CARGOS_ACADEMICOS(3, true),
    CARGOS_ADMINISTRATIVOS(3, true),
    AGRUPACION_ESTUDIANTIL(4, true),
    PERSONAL_ADMINISTRATIVO(4, true),
    ESTUDIANTE(5, false); // el único que no puede reservar directamente

    private final int nivelPrioridad;
    private final boolean puedeReservar;

    TipoUsuario(int nivelPrioridad, boolean puedeReservar) {
        this.nivelPrioridad = nivelPrioridad;
        this.puedeReservar = puedeReservar;
    }

    public int getNivelPrioridad() {
        return nivelPrioridad;
    }

    public boolean isPuedeReservar() {
        return puedeReservar;
    }
}

