package pe.edu.pucp.eventia.model.acta;

import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.util.ArrayList;

public class ActaDeSalida extends Acta {
    private String estadoEquipamientoFinal;
    private boolean huboDanios;
    private String detalleDanios;
    private ActaDeRecepcion actaRecepcion;
    private int puntaje;        // Calificacion de 0 a 5 dada por el Admin
    private boolean vistado;    // Visto bueno
    
    public ActaDeSalida() {
        super();
        this.estadoEquipamientoFinal = "BUENO";
        this.huboDanios = false;
        this.detalleDanios = "";
        this.puntaje = 5;
        this.vistado = true;
    }

    public ActaDeSalida(String idActa, String estadoEspacio, Evento evento, Espacio espacio,
                        ArrayList<ItemInventario> inventarioFinal, String estadoEquipamientoFinal,
                        boolean huboDanios, String detalleDanios, ActaDeRecepcion actaRecepcion,
                        int puntaje, boolean vistado) {
        super(idActa, estadoEspacio, evento, espacio, inventarioFinal);
        this.estadoEquipamientoFinal = estadoEquipamientoFinal;
        this.huboDanios = huboDanios;
        this.detalleDanios = detalleDanios;
        this.actaRecepcion = actaRecepcion;
        setPuntaje(puntaje);
        this.vistado = vistado;
    }

    public ActaDeSalida setPuntaje(int puntaje) {
        this.puntaje = puntaje;
        return this;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public String getEstadoEquipamientoFinal() {
        return estadoEquipamientoFinal;
    }

    public ActaDeSalida setEstadoEquipamientoFinal(String estadoEquipamientoFinal) {
        this.estadoEquipamientoFinal = estadoEquipamientoFinal;
        return this;
    }

    public boolean isVistado() {
        return vistado;
    }

    public ActaDeSalida setVistado(boolean vistado) {
        this.vistado = vistado;
        return this;
    }

    public boolean isHuboDanios() {
        return huboDanios;
    }

    public ActaDeSalida setHuboDanios(boolean huboDanios) {
        this.huboDanios = huboDanios;
        return this;
    }

    public String getDetalleDanios() {
        return detalleDanios;
    }

    public ActaDeSalida setDetalleDanios(String detalleDanios) {
        this.detalleDanios = detalleDanios;
        return this;
    }

    public ActaDeRecepcion getActaRecepcion() {
        return actaRecepcion;
    }

    public ActaDeSalida setActaRecepcion(ActaDeRecepcion actaRecepcion) {
        this.actaRecepcion = actaRecepcion;
        return this;
    }

    public boolean verificarConformidadDevolucion() {
        if (actaRecepcion == null || huboDanios) {
            return false;
        }
        ArrayList<ItemInventario> inventarioInicial = actaRecepcion.getInventarioRegistrado();
        ArrayList<ItemInventario> inventarioFinal = getInventarioRegistrado();

        for (ItemInventario original : inventarioInicial) {
            ItemInventario actual = buscarPorNombre(inventarioFinal, original.getNombre());
            if (actual == null || actual.getCantidad() < original.getCantidad()) {
                return false;
            }
        }
        return true;
    }

    private ItemInventario buscarPorNombre(ArrayList<ItemInventario> lista, String nombre) {
        for (ItemInventario c : lista) {
            if (c.getNombre().equals(nombre)) {
                return c;
            }
        }
        return null;
    }

    @Override
    public String generarConstancia() {
        return "Acta de Salida #" + getIdActa()
                + " | Evento: " + getEvento().getNombre()
                + " | Hubo daÃ±os: " + huboDanios
                + " | Conforme: " + verificarConformidadDevolucion();
    }
}
