package pe.edu.pucp.eventia.model.auditoria;

public record VerificacionAuditoria(boolean integra, int revisados, int sinSello, int primerAlterado) {
}
