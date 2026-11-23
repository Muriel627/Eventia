package pe.edu.pucp.eventia.bl.acta;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.model.acta.EventoParaActa;
import pe.edu.pucp.eventia.model.acta.ItemActa;
import pe.edu.pucp.eventia.model.acta.NuevaActa;

import java.util.List;

public interface GestionActaBL {

    List<EventoParaActa> listarEventosParaActa() throws BLException;

    EventoParaActa obtenerEventoParaActa(String idEvento) throws BLException;

    List<ItemActa> inventarioDeEvento(String idEvento) throws BLException;

    List<ActaResumen> listar() throws BLException;

    ActaResumen obtener(String idActa) throws BLException;

    List<ActaResumen> listarPorEvento(String idEvento) throws BLException;

    List<ActaResumen> pendientesDeFirma(String identificadorOrganizador) throws BLException;

    ActaResumen registrarRecepcion(NuevaActa datos, String identificadorAdministrador) throws BLException;

    ActaResumen registrarSalida(NuevaActa datos, String identificadorAdministrador) throws BLException;

    ActaResumen firmarComoOrganizador(String idActa, String identificadorOrganizador, String observacion,
                                      String codigoConfirmacion) throws BLException;

    default ActaResumen firmarComoOrganizador(String idActa, String identificadorOrganizador, String observacion)
            throws BLException {
        return firmarComoOrganizador(idActa, identificadorOrganizador, observacion, null);
    }
}
