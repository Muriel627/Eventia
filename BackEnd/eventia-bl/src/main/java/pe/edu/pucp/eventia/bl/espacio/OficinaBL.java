package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.espacio.OficinaDetalle;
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

    // ---------------- Usados por la API REST (RF-02) ----------------

    List<OficinaDetalle> listarDetalle() throws BLException;

    OficinaDetalle obtenerDetalle(int idOficina) throws BLException;

    /**
     * Registra la oficina con su direccion padre y, si se indica, su
     * administrador. Ambos quedan FIJOS: update() no los modifica.
     */
    OficinaDetalle registrarCompleta(Oficina oficina, int idDireccion, Integer idAdministrador,
                                     String cargoAdministrador) throws BLException;
}