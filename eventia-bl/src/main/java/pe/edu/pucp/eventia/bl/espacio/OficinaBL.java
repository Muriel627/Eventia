package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.util.List;

/**
 * Logica de negocio de Oficina (Persona 1 - RF-02).
 * Los metodos lanzan IllegalArgumentException cuando un dato no es valido
 * e IllegalStateException cuando la operacion no se pudo completar en la BD.
 */
public interface OficinaBL {
    Oficina save(Oficina oficina);
    Oficina update(Oficina oficina);
    boolean remove(Integer idOficina);
    Oficina load(Integer idOficina);
    List<Oficina> listAll();

    /** Vuelve a poner en ACTIVO una oficina desactivada. */
    Oficina reactivar(Integer idOficina);
}