package pe.edu.pucp.eventia.rest.dto.evento;

import java.util.ArrayList;
import java.util.List;

public class BusquedaIaResponseDTO {
    private String interpretacion;
    private String mensajeAviso;
    private List<ItemRankeadoIaDTO> resultadosPrincipales = new ArrayList<>();
    private List<ItemRankeadoIaDTO> otrosEventos = new ArrayList<>();

    public BusquedaIaResponseDTO() {}

    public String getInterpretacion() {
        return interpretacion;
    }

    public void setInterpretacion(String interpretacion) {
        this.interpretacion = interpretacion;
    }

    public String getMensajeAviso() {
        return mensajeAviso;
    }

    public void setMensajeAviso(String mensajeAviso) {
        this.mensajeAviso = mensajeAviso;
    }

    public List<ItemRankeadoIaDTO> getResultadosPrincipales() {
        return resultadosPrincipales;
    }

    public void setResultadosPrincipales(List<ItemRankeadoIaDTO> resultadosPrincipales) {
        this.resultadosPrincipales = resultadosPrincipales;
    }

    public List<ItemRankeadoIaDTO> getOtrosEventos() {
        return otrosEventos;
    }

    public void setOtrosEventos(List<ItemRankeadoIaDTO> otrosEventos) {
        this.otrosEventos = otrosEventos;
    }

    public static class ItemRankeadoIaDTO {
        private String idEvento;
        private int afinidad;
        private String motivo;

        public ItemRankeadoIaDTO() {}

        public ItemRankeadoIaDTO(String idEvento, int afinidad, String motivo) {
            this.idEvento = idEvento;
            this.afinidad = afinidad;
            this.motivo = motivo;
        }

        public String getIdEvento() {
            return idEvento;
        }

        public void setIdEvento(String idEvento) {
            this.idEvento = idEvento;
        }

        public int getAfinidad() {
            return afinidad;
        }

        public void setAfinidad(int afinidad) {
            this.afinidad = afinidad;
        }

        public String getMotivo() {
            return motivo;
        }

        public void setMotivo(String motivo) {
            this.motivo = motivo;
        }
    }
}

