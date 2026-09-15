package pe.edu.pucp.eventia.model.servicios;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;

public class GestorEspacios implements IConsultaEspacios {
    private ArrayList<Espacio> baseDatosEspacios;

    public GestorEspacios() {
        this.baseDatosEspacios = new ArrayList<>();
    }

    public void anadirEspacio(Espacio espacio) {
        if (espacio != null && !this.baseDatosEspacios.contains(espacio)) {
            this.baseDatosEspacios.add(espacio);
        }
    }

    public void eliminarEspacio(String identificadorEspacio) {
        this.baseDatosEspacios.removeIf(e -> e.getIdEspacio().equals(identificadorEspacio));
    }

    // Ya no reimplementa el choque de horario: delega a Espacio, única fuente de verdad
    public boolean consultarDisponibilidad(Espacio espacio, Date fecha, LocalTime horaInicio, LocalTime horaFin) {
        if (espacio == null || fecha == null || horaInicio == null || horaFin == null) {
            return false;
        }
        if (!horaInicio.isBefore(horaFin)) {
            return false;
        }
        return espacio.estaDisponible(fecha, horaInicio, horaFin);
    }

    public String solicitarReserva(Espacio espacio, Evento nuevoEvento) {
        if (espacio == null || nuevoEvento == null) {
            return "Datos inválidos.";
        }
        if (espacio.estaDisponible(nuevoEvento.getFecha(), nuevoEvento.getHoraInicio(), nuevoEvento.getHoraFin())) {
            espacio.agendarEvento(nuevoEvento);
            return "Reserva confirmada.";
        }

        Evento eventoExistente = espacio.buscarEventoQueChoca(
                nuevoEvento.getFecha(), nuevoEvento.getHoraInicio(), nuevoEvento.getHoraFin());

        Organizador ganador = resolverConflictoPrioridad(nuevoEvento.getOrganizador(), eventoExistente.getOrganizador());

        if (ganador == nuevoEvento.getOrganizador()) {
            eventoExistente.setTipoEstadoEvento(TipoEstadoEvento.REPROGRAMADO);
            espacio.getEventosAgendados().remove(eventoExistente);
            espacio.agendarEvento(nuevoEvento);
            return "Reserva confirmada. El evento anterior fue movido a reprogramación por menor prioridad.";
        } else {
            return "No se pudo reservar: el horario ya está ocupado por un evento de igual o mayor prioridad.";
        }
    }

    // Usa DIRECTO el enum enriquecido, ya no reimplementa el switch de prioridad
    public Organizador resolverConflictoPrioridad(ArrayList<Organizador> organizadores) {
        if (organizadores == null || organizadores.isEmpty()) {
            return null;
        }
        Organizador ganador = organizadores.get(0);
        for (Organizador actual : organizadores) {
            if (actual.getTipoUsuario().getNivelPrioridad() < ganador.getTipoUsuario().getNivelPrioridad()) {
                ganador = actual;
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

    @Override
    public void mostrarEspacios() {
        System.out.println("=== CATÁLOGO DE ESPACIOS ===");
        for (Espacio e : this.baseDatosEspacios) {
            System.out.println("- [" + e.getIdEspacio() + "] " + e.getNombre() +
                    " | Tipo: " + e.getTipoEspacio() + " | Capacidad: " + e.getCapacidadMaxima());
        }
    }

    public ArrayList<Espacio> getBaseDatosEspacios() {
        return new ArrayList<>(baseDatosEspacios);
    }

    public GestorEspacios setBaseDatosEspacios(ArrayList<Espacio> baseDatosEspacios) {
        this.baseDatosEspacios = (baseDatosEspacios != null) ? baseDatosEspacios : new ArrayList<>();
        return this;
    }
}
