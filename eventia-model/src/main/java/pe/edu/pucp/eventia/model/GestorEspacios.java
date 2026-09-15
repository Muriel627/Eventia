package pe.edu.pucp.eventia.model;
import java.time.LocalDateTime;
import java.util.ArrayList;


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


    @Override
    public boolean consultarDisponibilidad(int idEspacio, LocalDateTime inicio, LocalDateTime fin) throws Exception {
        Espacio espacio = obtenerEspacioPorId(idEspacio);
        if (espacio == null) {
            throw new Exception("Espacio no encontrado");
        }
        return espacio.estaTotalmenteLibre(inicio, fin);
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
    @Override
    public ArrayList<Espacio> listarEspaciosDisponibles(LocalDateTime inicio, LocalDateTime fin) {
        ArrayList<Espacio> disponibles = new ArrayList<>();

        for (Espacio e : this.baseDatosEspacios) {
            if (e.estaTotalmenteLibre(inicio, fin)) {
                disponibles.add(e);
            }
        }

        return disponibles;
    }

}
