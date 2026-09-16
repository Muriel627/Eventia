package pe.edu.pucp.eventia.controller;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import pe.edu.pucp.eventia.model.Espacio;
import pe.edu.pucp.eventia.model.IConsultaEspacios;
import pe.edu.pucp.eventia.model.TipoEstadoEspacio;

public class GestorEspacios implements IConsultaEspacios {

    // Lista en memoria (simula la base de datos para esta entrega)
    private ArrayList<Espacio> baseDatosEspacios;

    public GestorEspacios() {
        this.baseDatosEspacios = new ArrayList<>();
    }


    public void registrarEspacio(Espacio espacio) throws Exception {
        if (espacio == null) {
            throw new Exception("El espacio no puede ser nulo.");
        }
        if (espacio.getNombre() == null || espacio.getNombre().trim().isEmpty()) {
            throw new Exception("El nombre del espacio no puede estar vacÃ­o.");
        }
        if (espacio.getCapacidadMaxima() <= 0) {
            throw new Exception("El aforo debe ser mayor a 0.");
        }
        for (Espacio e : this.baseDatosEspacios) {
            if (e.getIdEspacio() == espacio.getIdEspacio()) {
                throw new Exception("Ya existe un espacio con el ID: " + espacio.getIdEspacio());
            }
        }

        espacio.setEstado(TipoEstadoEspacio.DISPONIBLE);
        this.baseDatosEspacios.add(espacio);
    }

    public void darDeBajaEspacio(int idEspacio) throws Exception {
        Espacio espacio = obtenerEspacioPorId(idEspacio);
        if (espacio == null) {
            throw new Exception("No existe ningÃºn espacio con el ID: " + idEspacio);
        }
        espacio.darDeBaja();
    }

    public void programarMantenimiento(int idEspacio, LocalDateTime inicio, LocalDateTime fin, String motivo) throws Exception {
        if (inicio == null || fin == null || inicio.isAfter(fin)) {
            throw new Exception("Rango de fechas de mantenimiento invÃ¡lido.");
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new Exception("Debe ingresar un motivo para el mantenimiento.");
        }

        Espacio espacio = obtenerEspacioPorId(idEspacio);
        if (espacio == null) {
            throw new Exception("Espacio no encontrado para programar mantenimiento.");
        }

        espacio.programarMantenimiento(inicio, fin, motivo);
    }

    @Override
    public ArrayList<Espacio> listarEspacios() {
        return this.baseDatosEspacios;
    }

    @Override
    public Espacio obtenerEspacioPorId(int idEspacio) {
        for (Espacio e : this.baseDatosEspacios) {
            if (e.getIdEspacio() == idEspacio) {
                return e;
            }
        }
        return null;
    }
    @Override
    public boolean consultarDisponibilidad(int idEspacio, LocalDateTime inicio, LocalDateTime fin) throws Exception {
        Espacio espacio = obtenerEspacioPorId(idEspacio);
        if (espacio == null) {
            throw new Exception("Espacio no encontrado.");
        }
        return espacio.estaTotalmenteLibre(inicio, fin);
    }

    public boolean consultarDisponibilidad(LocalDateTime inicio, LocalDateTime fin) {
        return !listarEspaciosDisponibles(inicio, fin).isEmpty();
    }

    @Override
    public ArrayList<Espacio> listarEspaciosDisponibles(LocalDateTime inicio, LocalDateTime fin) {
        ArrayList<Espacio> disponibles = new ArrayList<>();
        for (Espacio e : this.baseDatosEspacios) {
            // Revisa que no estÃ© dado de baja, ni en mantenimiento, ni con eventos
            if (e.estaTotalmenteLibre(inicio, fin)) {
                disponibles.add(e);
            }
        }
        return disponibles;
    }

    public ArrayList<Espacio> getBaseDatosEspacios() {
        return baseDatosEspacios;
    }

    public void setBaseDatosEspacios(ArrayList<Espacio> baseDatosEspacios) {
        this.baseDatosEspacios = baseDatosEspacios;
    }
}
