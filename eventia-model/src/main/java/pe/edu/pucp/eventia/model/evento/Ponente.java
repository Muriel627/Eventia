package pe.edu.pucp.eventia.model.evento;

/** Ponente de un evento (tabla PONENTE). foto es null si no tiene. */
public record Ponente(
        int idPonente,
        String idEvento,
        String nombre,
        String afiliacion,
        String biografia,
        byte[] foto,
        String fotoTipo) {
}
