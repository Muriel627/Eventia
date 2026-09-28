package pe.edu.pucp.eventia.model.acta;

import pe.edu.pucp.eventia.model.espacio.Espacio;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.util.ArrayList;

public class ActaDeRecepcion extends Acta {
    private boolean mobiliarioCompleto;
    private String observacionesEntrega;

    public ActaDeRecepcion() {
        super();
        this.mobiliarioCompleto = true;
        this.observacionesEntrega = "";
    }

    public ActaDeRecepcion(String idActa, String estadoEspacio, Evento evento, Espacio espacio,
                           ArrayList<ItemInventario> inventarioInicial,
                           boolean mobiliarioCompleto, String observacionesEntrega) {
        super(idActa, estadoEspacio, evento, espacio, inventarioInicial);
        this.mobiliarioCompleto = mobiliarioCompleto;
        this.observacionesEntrega = observacionesEntrega;
    }

    public boolean isMobiliarioCompleto() {
        return mobiliarioCompleto;
    }

    public ActaDeRecepcion setMobiliarioCompleto(boolean mobiliarioCompleto) {
        this.mobiliarioCompleto = mobiliarioCompleto;
        return this;
    }

    public String getObservacionesEntrega() {
        return observacionesEntrega;
    }

    public ActaDeRecepcion setObservacionesEntrega(String observacionesEntrega) {
        this.observacionesEntrega = observacionesEntrega;
        return this;
    }

    public boolean validarEstadoInicial() {
        return mobiliarioCompleto && !getInventarioRegistrado().isEmpty();
    }

    @Override
    public String generarConstancia() {
        return "Acta de RecepciÃ³n #" + getIdActa()
                + " | Evento: " + getEvento().getNombre()
                + " | Espacio: " + getEspacio().getNombre()
                + " | Mobiliario completo: " + mobiliarioCompleto
                + " | Registrada: " + getFechaHoraRegistro();
    }
}
