package pe.edu.pucp.eventia.dao.acta;

import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.model.acta.EventoParaActa;
import pe.edu.pucp.eventia.model.acta.ItemActa;
import pe.edu.pucp.eventia.model.acta.NuevaActa;

import java.sql.SQLException;
import java.util.List;

/**
 * Actas de recepcion y salida con su conteo y sus firmas (RF-11).
 * Trabaja sobre las vistas vw_evento_acta y vw_acta.
 */
public interface GestionActaDAO {

    List<EventoParaActa> listarEventosParaActa() throws SQLException;

    EventoParaActa obtenerEventoParaActa(String idEvento) throws SQLException;

    /** Inventario registrado del espacio del evento, como punto de partida del conteo. */
    List<ItemActa> listarInventarioDeEvento(String idEvento) throws SQLException;

    List<ActaResumen> listarActas() throws SQLException;

    /** Acta con su conteo de inventario, o null si no existe. */
    ActaResumen obtenerActa(String idActa) throws SQLException;

    /**
     * Registra el acta, su conteo y la firma del administrador en UNA
     * transaccion: si algo falla, no queda nada a medias.
     */
    void registrar(String idActa, String tipoActa, NuevaActa datos,
                   int idAdministrador, String nombreAdministrador, String codigoFirma) throws SQLException;

    /**
     * Crea los borradores de acta que falten (sp_generar_borradores_actas): la entrada de un evento aprobado y la
     * salida de uno ya terminado. Con idEvento null revisa todos los eventos. Un borrador es un acta sin la firma
     * del administrador: el administrador la completa y la firma.
     */
    void generarBorradores(String idEvento) throws SQLException;

    void firmar(String idActa, String rol, int idFirmante, String nombreFirmante, String cargo,
                String codigoVerificacion, String observacion) throws SQLException;
}
