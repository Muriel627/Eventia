package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.espacio.EspacioBL;
import pe.edu.pucp.eventia.dao.espacio.EspacioDAO;
import pe.edu.pucp.eventia.dao.impl.espacio.EspacioDAOImpl;
import pe.edu.pucp.eventia.model.espacio.Espacio;

import java.util.List;

public class EspacioBLImpl implements EspacioBL {
    
    private final EspacioDAO espacioDAO;

    public EspacioBLImpl() {
        this.espacioDAO = new EspacioDAOImpl();
    }

    @Override
    public Espacio save(Espacio espacio) {
        return espacioDAO.save(espacio);
    }

    @Override
    public Espacio update(Espacio espacio) {
        return espacioDAO.update(espacio);
    }

    @Override
    public boolean remove(Integer id) {
        return espacioDAO.remove(id);
    }

    @Override
    public Espacio load(Integer id) {
        return espacioDAO.load(id);
    }

    @Override
    public List<Espacio> listAll() {
        return espacioDAO.listAll();
    }

    @Override
    public List<Espacio> listarEspaciosDisponibles() {
        return espacioDAO.listarEspaciosDisponibles();
    }
}
