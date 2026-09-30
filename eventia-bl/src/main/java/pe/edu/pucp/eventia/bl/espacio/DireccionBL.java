package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.util.List;

/**
 * Logica de negocio de Direccion (Persona 1 - RF-02).
 * Los metodos lanzan IllegalArgumentException cuando un dato no es valido
 * e IllegalStateException cuando la operacion no se pudo completar en la BD.
 */
public interface DireccionBL {
    Direccion save(Direccion direccion);
    Direccion update(Direccion direccion);
    boolean remove(Integer idDireccion);
    Direccion load(Integer idDireccion);
    List<Direccion> listAll();

    void asignarOficina(Integer idDireccion, Integer idOficina);
    void retirarOficina(Integer idDireccion, Integer idOficina);
    List<Oficina> listarOficinasPorDireccion(Integer idDireccion);
}