package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.util.List;

/**
 * DAO de Direccion (Persona 1).
 * Hereda el CRUD de BaseDAO y agrega el manejo de la relacion DIRECCION_OFICINA.
 */
public interface DireccionDAO extends BaseDAO<Direccion, Integer> {
    boolean asignarOficina(Integer idDireccion, Integer idOficina);
    boolean retirarOficina(Integer idDireccion, Integer idOficina);
    List<Oficina> listarOficinasPorDireccion(Integer idDireccion);
}