package pe.edu.pucp.eventia.model.espacio;

public record OficinaDetalle(
        int idOficina,
        String nombre,
        String telefonoAnexo,
        String sitioWebUrl,
        String correoElectronico,
        String estado,
        Integer idDireccion,
        String direccion,
        Integer idAdministrador,
        String administrador,
        int cantidadEspacios) {
}