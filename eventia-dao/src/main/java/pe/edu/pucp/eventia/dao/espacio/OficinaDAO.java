package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.model.espacio.OficinaDetalle;

import java.sql.SQLException;
import java.util.List;

public interface OficinaDAO extends BaseDAO<Oficina, Integer> {

    /** Oficinas con su direccion padre, su administrador y cuantos espacios activos tienen. */
    List<OficinaDetalle> listarDetalle() throws SQLException;

    OficinaDetalle obtenerDetalle(int idOficina) throws SQLException;

    /**
     * Registra la oficina, la asigna a su direccion padre y (opcional) crea su
     * administrador, todo en una sola transaccion (sp_registrar_oficina_completa).
     * Devuelve el id generado.
     */
    int registrarCompleta(Oficina oficina, int idDireccion, Integer idAdministrador, String cargoAdministrador)
            throws SQLException;
}