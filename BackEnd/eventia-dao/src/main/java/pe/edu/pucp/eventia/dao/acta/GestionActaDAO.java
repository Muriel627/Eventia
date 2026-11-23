package pe.edu.pucp.eventia.dao.acta;

import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.model.acta.EventoParaActa;
import pe.edu.pucp.eventia.model.acta.ItemActa;
import pe.edu.pucp.eventia.model.acta.NuevaActa;

import java.sql.SQLException;
import java.util.List;

public interface GestionActaDAO {

    List<EventoParaActa> listarEventosParaActa() throws SQLException;

    EventoParaActa obtenerEventoParaActa(String idEvento) throws SQLException;

    List<ItemActa> listarInventarioDeEvento(String idEvento) throws SQLException;

    List<ActaResumen> listarActas() throws SQLException;

    ActaResumen obtenerActa(String idActa) throws SQLException;

    void registrar(String idActa, String tipoActa, NuevaActa datos,
                   int idAdministrador, String nombreAdministrador, String codigoFirma) throws SQLException;

    void generarBorradores(String idEvento) throws SQLException;

    void firmar(String idActa, String rol, int idFirmante, String nombreFirmante, String cargo,
                String codigoVerificacion, String observacion) throws SQLException;
}
