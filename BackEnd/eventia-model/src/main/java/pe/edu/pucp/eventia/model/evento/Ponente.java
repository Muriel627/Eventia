package pe.edu.pucp.eventia.model.evento;

public record Ponente(
        int idPonente,
        String idEvento,
        String nombre,
        String afiliacion,
        String biografia,
        byte[] foto,
        String fotoTipo) {
}
