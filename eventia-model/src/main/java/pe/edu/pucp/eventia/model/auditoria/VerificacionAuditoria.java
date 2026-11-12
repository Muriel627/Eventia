package pe.edu.pucp.eventia.model.auditoria;

/**
 * Resultado de recalcular la cadena de sellos de la bitacora.
 *
 * @param integra         true si ningun registro fue alterado
 * @param revisados       registros recorridos (se detiene en el primero alterado)
 * @param sinSello        registros anteriores al sellado (0 despues de ejecutar procedimientos-auditoria.sql)
 * @param primerAlterado  idRegistro del primer registro que no coincide, o 0 si esta integra
 */
public record VerificacionAuditoria(boolean integra, int revisados, int sinSello, int primerAlterado) {
}
