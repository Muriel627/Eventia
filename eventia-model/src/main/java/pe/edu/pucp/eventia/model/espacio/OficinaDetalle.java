package pe.edu.pucp.eventia.model.espacio;

/**
 * Oficina con los datos que la pantalla necesita en una sola consulta:
 * su direccion padre, su administrador encargado y cuantos espacios activos
 * tiene a cargo. Se arma con la vista vw_oficina_detalle.
 */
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