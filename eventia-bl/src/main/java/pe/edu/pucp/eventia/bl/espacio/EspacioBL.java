package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.model.espacio.Espacio;
import java.util.List;

public interface EspacioBL {
    Espacio save(Espacio espacio);
    Espacio update(Espacio espacio);
    boolean remove(Integer id);
    Espacio load(Integer id);
    List<Espacio> listAll();
    List<Espacio> listarEspaciosDisponibles();
}
