package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.util.List;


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