package pe.edu.pucp.eventia.rest.dto;

/** Una fila del conteo de inventario de un acta. */
public class ItemActaDTO {
    private Integer idArticulo;
    private String nombreArticulo;
    private int cantidadEsperada;
    private int cantidadVerificada;
    private String estado;
    private String observacion;

    public ItemActaDTO() {
    }

    public Integer getIdArticulo() {
        return idArticulo;
    }

    public void setIdArticulo(Integer idArticulo) {
        this.idArticulo = idArticulo;
    }

    public String getNombreArticulo() {
        return nombreArticulo;
    }

    public void setNombreArticulo(String nombreArticulo) {
        this.nombreArticulo = nombreArticulo;
    }

    public int getCantidadEsperada() {
        return cantidadEsperada;
    }

    public void setCantidadEsperada(int cantidadEsperada) {
        this.cantidadEsperada = cantidadEsperada;
    }

    public int getCantidadVerificada() {
        return cantidadVerificada;
    }

    public void setCantidadVerificada(int cantidadVerificada) {
        this.cantidadVerificada = cantidadVerificada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
