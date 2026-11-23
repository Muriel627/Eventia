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

    Oficina reactivar(Integer idOficina);

    List<OficinaDetalle> listarDetalle() throws BLException;

    OficinaDetalle obtenerDetalle(int idOficina) throws BLException;

    OficinaDetalle registrarCompleta(Oficina oficina, int idDireccion, Integer idAdministrador,
                                     String cargoAdministrador) throws BLException;
}