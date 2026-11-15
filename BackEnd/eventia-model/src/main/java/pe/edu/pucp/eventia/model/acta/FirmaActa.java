package pe.edu.pucp.eventia.model.acta;

import java.time.LocalDateTime;

/** Firma digital de un acta (tabla FIRMA_ACTA). */
public record FirmaActa(
        String firmante,
        String cargo,
        LocalDateTime fechaHora,
        String codigoVerificacion,
        String observacion) {
}
