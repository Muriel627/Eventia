package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.espacio.ArticuloBL;
import pe.edu.pucp.eventia.dao.espacio.ArticuloDAO;
import pe.edu.pucp.eventia.dao.impl.espacio.ArticuloDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Articulo;

import java.util.List;

public class ArticuloBLImpl implements ArticuloBL {

    private final ArticuloDAO articuloDAO;

    public ArticuloBLImpl() {
        this.articuloDAO = new ArticuloDAOImpl();
    }

    @Override
    public Articulo save(Articulo articulo) {
        validar(articulo);
        Articulo creado = TraducirErrores.ejecutar(() -> articuloDAO.save(articulo));
        return load(creado.getIdArticulo());
    }

    @Override
    public Articulo update(Articulo articulo) {
        validar(articulo);
        load(articulo.getIdArticulo());
        TraducirErrores.ejecutarVoid(() -> articuloDAO.update(articulo));
        return load(articulo.getIdArticulo());
    }

    /** El SQL lo rechaza si el articulo esta en el inventario de algun espacio. */
    @Override
    public boolean remove(Integer id) {
        load(id);
        return TraducirErrores.ejecutar(() -> articuloDAO.remove(id));
    }

    @Override
    public Articulo load(Integer id) {
        Articulo articulo = (id == null) ? null : articuloDAO.load(id);
        if (articulo == null) {
            throw new NoEncontradoException("El articulo " + id + " no existe");
        }
        return articulo;
    }

    @Override
    public List<Articulo> listAll() {
        return articuloDAO.listAll();
    }

    @Override
    public List<Articulo> buscarPorTexto(String texto) {
        return articuloDAO.buscarPorTexto(texto);
    }

    private void validar(Articulo a) {
        if (a == null || a.getNombre() == null || a.getNombre().isBlank()) {
            throw new ValidacionException("El nombre del articulo es obligatorio");
        }
        a.setNombre(a.getNombre().trim());
        String categoria = a.getCategoria() == null ? "" : a.getCategoria().trim();
        if (categoria.length() > 50) {
            throw new ValidacionException("La categoria no puede superar 50 caracteres");
        }
        a.setCategoria(categoria);
        if (a.getEstado() == null) {
            a.setEstado(TipoEstado.ACTIVO);
        }
    }
}