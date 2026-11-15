package pe.edu.pucp.eventia.rest.dto;

/**
 * I3 - Ponente de un evento: /eventos/{id}/ponentes.
 * La foto viaja en Base64 (fotoBase64 + fotoTipo, ej. "image/png").
 * Al actualizar: si fotoBase64 viene vacio se conserva la foto actual,
 * salvo que quitarFoto sea true.
 */
public class PonenteDTO {
    public int idPonente;
    public String idEvento;
    public String nombre;
    public String afiliacion;
    public String biografia;
    public String fotoBase64;
    public String fotoTipo;
    public boolean quitarFoto;

    public PonenteDTO() {
    }
}
