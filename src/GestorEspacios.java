import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class GestorEspacios implements IConsultaEspacios {
    private ArrayList<Espacio> baseDatosEspacios;
    public GestorEspacios() {
        this.baseDatosEspacios = new ArrayList<>();
    }

    public void añadirEspacio(Espacio espacio) {
        if (!this.baseDatosEspacios.contains(espacio)) {
            this.baseDatosEspacios.add(espacio);
            System.out.println("Espacio registrado en el sistema: " + espacio.getNombre());
        }
    }

    public void eliminarEspacio(String identificadorEspacio) {
        this.baseDatosEspacios.removeIf(e -> e.getIdentificador().equals(identificadorEspacio));
        System.out.println("Espacio eliminado del catálogo.");
    }

    public boolean consultarDisponibilidad(Espacio espacio, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        System.out.println("Consultando disponibilidad de: " + espacio.getNombre());
        return true;
    }

    public Organizador resolverConflictoPrioridad(Organizador org1, Organizador org2) {
        // Implementación de tu regla de negocio: Institucional > Estudiantil
        if (org1.getTipo() == TipoOrganizador.DOCENTE || org1.getTipo() == TipoOrganizador.COORDINADOR) {
            return org1;
        } else if (org2.getTipo() == TipoOrganizador.DOCENTE || org2.getTipo() == TipoOrganizador.COORDINADOR) {
            return org2;
        }
        return org1; // Si ambos son del mismo tipo, gana el primero que lo pidió
    }

    @Override
    public void mostrarEspacios() {
        System.out.println("=== CATÁLOGO DE ESPACIOS ===");
        if (this.baseDatosEspacios.isEmpty()) {
            System.out.println("Actualmente no hay espacios registrados en el sistema.");
        } else {
            for (Espacio e : this.baseDatosEspacios) {
                // Imprime los datos clave de cada espacio
                System.out.println("- [" + e.getIdentificador() + "] " + e.getNombre() +
                        " | Tipo: " + e.getTipoEspacio() +
                        " | Capacidad: " + e.getCapacidadMaxima());
            }
        }
        System.out.println("============================");
    }
}
