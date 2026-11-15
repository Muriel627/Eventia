package pe.edu.pucp.eventia.rest.dto;

import java.util.ArrayList;
import java.util.List;

/** Lo que muestra la campana: cuantas no leidas hay y las ultimas notificaciones. */
public class ResumenNotificacionesDTO {
    private int noLeidas;
    private List<NotificacionDTO> ultimas = new ArrayList<>();

    public int getNoLeidas() {
        return noLeidas;
    }

    public void setNoLeidas(int noLeidas) {
        this.noLeidas = noLeidas;
    }

    public List<NotificacionDTO> getUltimas() {
        return ultimas;
    }

    public void setUltimas(List<NotificacionDTO> ultimas) {
        this.ultimas = ultimas;
    }
}
