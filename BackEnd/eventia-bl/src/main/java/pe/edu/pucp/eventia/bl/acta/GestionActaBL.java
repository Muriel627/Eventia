package pe.edu.pucp.eventia.bl.acta;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.model.acta.EventoParaActa;
import pe.edu.pucp.eventia.model.acta.ItemActa;
import pe.edu.pucp.eventia.model.acta.NuevaActa;

import java.util.List;

/**
 * RF-11: actas de entrega (recepcion) y devolucion (salida) con conteo de
 * inventario y firma digital. El flujo es:
 *   1. El ADMINISTRADOR de la oficina duena del espacio registra el acta de
 *      entrada y la firma.
 *   2. El ORGANIZADOR del evento la revisa y la firma (puede dejar una observacion).
 *   3. Terminado el evento, el administrador registra la salida (conteo,
 *      danios, puntaje y visto bueno) y la firma; luego firma el organizador.
 * La salida exige que la entrada ya tenga la firma del organizador.
 */
public interface GestionActaBL {

    List<EventoParaActa> listarEventosParaActa() throws BLException;

    EventoParaActa obtenerEventoParaActa(String idEvento) throws BLException;

    List<ItemActa> inventarioDeEvento(String idEvento) throws BLException;

    List<ActaResumen> listar() throws BLException;

    ActaResumen obtener(String idActa) throws BLException;

    /** Actas de un evento (entrada y salida). */
    List<ActaResumen> listarPorEvento(String idEvento) throws BLException;

    /** Actas con la firma del administrador que aun no firma este organizador. */
    List<ActaResumen> pendientesDeFirma(String identificadorOrganizador) throws BLException;

    ActaResumen registrarRecepcion(NuevaActa datos, String identificadorAdministrador) throws BLException;

    ActaResumen registrarSalida(NuevaActa datos, String identificadorAdministrador) throws BLException;

    /**
     * Firma como organizador. Las cuentas con codigo PUCP deben enviar ese codigo
     * en codigoConfirmacion; las cuentas de asociacion estudiantil no.
     */
    ActaResumen firmarComoOrganizador(String idActa, String identificadorOrganizador, String observacion,
                                      String codigoConfirmacion) throws BLException;

    default ActaResumen firmarComoOrganizador(String idActa, String identificadorOrganizador, String observacion)
            throws BLException {
        return firmarComoOrganizador(idActa, identificadorOrganizador, observacion, null);
    }
}
