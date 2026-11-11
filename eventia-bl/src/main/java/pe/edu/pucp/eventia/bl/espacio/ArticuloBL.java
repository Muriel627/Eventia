package pe.edu.pucp.eventia.bl.espacio;

import pe.edu.pucp.eventia.model.espacio.Articulo;
import java.util.List;

public interface ArticuloBL {
    Articulo save(Articulo articulo);
    Articulo update(Articulo articulo);
    boolean remove(Integer id);
    Articulo load(Integer id);
    List<Articulo> listAll();
    List<Articulo> buscarPorTexto(String texto);
}