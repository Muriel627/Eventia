package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.util.List;


public interface OficinaBL {
    Oficina save(Oficina oficina);
    Oficina update(Oficina oficina);
    boolean remove(Integer idOficina);
    Oficina load(Integer idOficina);
    List<Oficina> listAll();

    /** Vuelve a poner en ACTIVO una oficina desactivada. */
    Oficina reactivar(Integer idOficina);
}