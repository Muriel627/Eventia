package pe.edu.pucp.eventia.model.evento;

/**
 * Persona a la que se le avisa algo de un evento (sp_destinatarios_evento).
 * rol: ORGANIZADOR, INSCRITO, ADMINISTRADOR o AUTORIDAD.
 */
public record DestinatarioAviso(int idAsistente, String rol) {
}
