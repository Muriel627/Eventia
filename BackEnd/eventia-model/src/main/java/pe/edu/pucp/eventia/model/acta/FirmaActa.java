package pe.edu.pucp.eventia.model.acta;

import java.time.LocalDateTime;

public record FirmaActa(
        String firmante,
        String cargo,
        LocalDateTime fechaHora,
        String codigoVerificacion,
        String observacion) {
}
