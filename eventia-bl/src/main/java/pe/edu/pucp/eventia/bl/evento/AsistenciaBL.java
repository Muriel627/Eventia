package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.evento.DatosAsistencia;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

/**
 * Asistencia por codigo QR: el asistente muestra el codigo de su inscripcion y el organizador
 * del evento lo escanea; la asistencia queda marcada sin buscar a nadie en una lista.
 */
public interface AsistenciaBL {

    /** Codigo del QR de una inscripcion. Solo lo obtiene su titular y mientras la inscripcion siga vigente. */
    String codigoDe(int idInscripcion, CuentaEventia titular) throws BLException;

    /**
     * Registra la asistencia que indica el codigo. Lo hace el organizador del evento, desde 1 hora antes
     * del inicio hasta el fin del evento. Si ya estaba registrada no falla: lo indica en el resultado.
     */
    ResultadoAsistencia registrar(String codigo, CuentaEventia organizador) throws BLException;

    record ResultadoAsistencia(String asistente, String evento, boolean yaRegistrada) {
    }

    /** Datos para depurar o mostrar sin registrar nada (no se usa en la API). */
    DatosAsistencia verificar(String codigo) throws BLException;
}
