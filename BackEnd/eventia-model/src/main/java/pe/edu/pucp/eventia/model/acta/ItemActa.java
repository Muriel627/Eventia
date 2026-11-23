package pe.edu.pucp.eventia.model.acta;

public record ItemActa(
        Integer idArticulo,
        String nombreArticulo,
        int cantidadEsperada,
        int cantidadVerificada,
        String estado,
        String observacion) {
}
