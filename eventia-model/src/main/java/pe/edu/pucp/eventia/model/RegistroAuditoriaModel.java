package pe.edu.pucp.eventia.model;

import pe.edu.pucp.eventia.model.auditoria.RegistroAuditoria;
import java.time.LocalDateTime;

/**
 * Delegación o subclase para retrocompatibilidad con el paquete pe.edu.pucp.eventia.model.
 */
public class RegistroAuditoriaModel extends RegistroAuditoria {
    public RegistroAuditoriaModel() {
        super();
    }

    public RegistroAuditoriaModel(int idRegistro, Usuario usuario, String accionRealizada, String entidadAfectada,
                                  int idEntidadAfectada, String estadoAnterior, String estadoNuevo, String motivo,
                                  LocalDateTime fechaHora) {
        super(idRegistro, usuario, accionRealizada, entidadAfectada, idEntidadAfectada, estadoAnterior, estadoNuevo, motivo, fechaHora);
    }
}
