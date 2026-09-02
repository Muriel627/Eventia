import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class GestorEspacios implements IConsultaEspacios {
    private ArrayList<Espacio> baseDatosEspacios;
    public GestorEspacios() {
        this.baseDatosEspacios = new ArrayList<>();
    }

    public GestorEspacios(ArrayList<Espacio> baseDatosEspacios) {
        this.baseDatosEspacios = (baseDatosEspacios != null) ? baseDatosEspacios : new ArrayList<>();
    }

    public void anadirEspacio(Espacio espacio) {
        if (!this.baseDatosEspacios.contains(espacio)) {
            this.baseDatosEspacios.add(espacio);
            System.out.println("Espacio registrado en el sistema: " + espacio.getNombre());
        }
    }

    public void eliminarEspacio(String identificadorEspacio) {
        this.baseDatosEspacios.removeIf(e -> e.getIdEspacio().equals(identificadorEspacio));
        System.out.println("Espacio eliminado del catálogo.");
    }

    public boolean consultarDisponibilidad(Espacio espacio, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, ArrayList<Evento> listaEventos) {
        if (espacio == null || fecha == null || horaInicio == null || horaFin == null) {
            System.out.println("Error: El espacio o los datos de fecha/hora son nulos.");
            return false;
        }
        if (horaInicio.isAfter(horaFin) || horaInicio.equals(horaFin)) {
            System.out.println("Error: La hora de inicio debe ser anterior a la hora de fin.");
            return false;
        }
        if (listaEventos != null) {
            for (Evento evento : listaEventos) {
                // Verificamos si el evento está asignado a este mismo espacio
                if (evento.getEspacioEvento() != null &&
                        evento.getEspacioEvento().getIdEspacio().equals(espacio.getIdEspacio())) {
                    // NOTA: Si en tu clase Evento la fecha es tipo Date o LocalDate, asegúrate de comparar correctamente.
                    // Si evento.getFecha() retorna Date, lo puedes convertir a LocalDate o comparar directamente si usas LocalDate en Evento.

                    // Verificamos si hay cruce de horario: (horaInicio < horaFinEvento) Y (horaFin > horaInicioEvento)
                    boolean hayCruceHorario = horaInicio.isBefore(evento.getHoraFin()) && horaFin.isAfter(evento.getHoraInicio());
                    if (hayCruceHorario) {
                        System.out.println("El espacio '" + espacio.getNombre() + "' ya está ocupado por el evento: " + evento.getNombre());
                        return false; // No está disponible
                    }
                }
            }
        }

        System.out.println("El espacio '" + espacio.getNombre() + "' está disponible para la fecha y horario ingresados.");
        return true;
    }

//    public void anadirEspacio(Espacio espacio) {
//        anadirEspacio(espacio);
//    }

    public Organizador resolverConflictoPrioridad(ArrayList<Organizador> organizadores) {
        if (organizadores == null || organizadores.isEmpty()) {
            return null;
        }
        Organizador ganador = organizadores.get(0);
        int mejorPrioridad = obtenerNivelPrioridad(ganador);

        for (int i = 1; i < organizadores.size(); i++) {
            Organizador actual = organizadores.get(i);
            int prioridadActual = obtenerNivelPrioridad(actual);
            if (prioridadActual < mejorPrioridad) {
                ganador = actual;
                mejorPrioridad = prioridadActual;
            }
        }
        return ganador;
    }

    public Organizador resolverConflictoPrioridad(Organizador org1, Organizador org2) {
        ArrayList<Organizador> lista = new ArrayList<>();
        if (org1 != null) lista.add(org1);
        if (org2 != null) lista.add(org2);
        return resolverConflictoPrioridad(lista);
    }

    private int obtenerNivelPrioridad(Organizador org) {
        if (org == null || org.getTipoUsuario() == null) return 3;
        switch (org.getTipoUsuario()) {
            case ALTAS_AUTORIDADES:
            case AUTORIDADES_UNIDAD_ACADEMICA:
                return 1; // Prioridad.ALTA_INSTITUCIONAL
            case CARGOS_ACADEMICOS:
            case CARGOS_ADMINISTRATIVOS:
            case PERSONAL_ADMINISTRATIVO:
                return 2; // Prioridad.MEDIA_ACADEMICA
            case AGRUPACION_ESTUDIANTIL:
            case ESTUDIANTE:
            default:
                return 3; // Prioridad.BAJA_ESTUDIANTIL
        }
    }

    @Override
    public void mostrarEspacios() {
        System.out.println("=== CATÁLOGO DE ESPACIOS ===");
        if (this.baseDatosEspacios.isEmpty()) {
            System.out.println("Actualmente no hay espacios registrados en el sistema.");
        } else {
            for (Espacio e : this.baseDatosEspacios) {
                // Imprime los datos clave de cada espacio
                System.out.println("- [" + e.getIdEspacio() + "] " + e.getNombre() +
                        " | Tipo: " + e.getTipoEspacio() +
                        " | Capacidad: " + e.getCapacidadMaxima());
            }
        }
        System.out.println("============================");
    }

    // --- GETTERS Y SETTERS (Estilo Fluent) ---

    public ArrayList<Espacio> getBaseDatosEspacios() {
        return baseDatosEspacios;
    }

    public GestorEspacios setBaseDatosEspacios(ArrayList<Espacio> baseDatosEspacios) {
        this.baseDatosEspacios = (baseDatosEspacios != null) ? baseDatosEspacios : new ArrayList<>();
        return this;
    }
}
