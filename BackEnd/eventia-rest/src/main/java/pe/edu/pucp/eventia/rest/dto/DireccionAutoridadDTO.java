package pe.edu.pucp.eventia.rest.dto;

/** Cuerpo de PATCH /usuarios/{id}/direccion: direccion de una Autoridad (null la quita). */
public class DireccionAutoridadDTO {
    private Integer idDireccion;

    public Integer getIdDireccion() {
        return idDireccion;
    }

    public void setIdDireccion(Integer idDireccion) {
        this.idDireccion = idDireccion;
    }
}
