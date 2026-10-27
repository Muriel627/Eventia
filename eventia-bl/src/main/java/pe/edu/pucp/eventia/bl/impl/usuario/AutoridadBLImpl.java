package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.usuario.AsistenteBL;
import pe.edu.pucp.eventia.bl.usuario.AutoridadBL;
import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.dao.usuario.AutoridadDAO;
import pe.edu.pucp.eventia.dao.impl.usuario.AutoridadDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Autoridad;

import java.util.List;

public class AutoridadBLImpl implements AutoridadBL {

    private final AutoridadDAO autoridadDAO = new AutoridadDAOImpl();
    private final AsistenteBL asistenteService = new AsistenteBLImpl();

    @Override
    public Autoridad crear(Autoridad au) throws BusinessLogicException {
        asistenteService.crear(au);                       // valida y le asigna el idAsistente

        Autoridad guardada = autoridadDAO.save(au);
        if (guardada == null) {
            asistenteService.deshacerCreacion(au.getIdAsistente());
            throw new BusinessLogicException("No se pudo registrar a la autoridad");
        }
        return guardada;
    }

    @Override
    public Autoridad modificar(Autoridad au) throws BusinessLogicException {
        obtenerPorId(au.getIdAsistente());
        asistenteService.modificar(au);
        return au;
    }

    @Override
    public void eliminar(int idAsistente) throws BusinessLogicException {
        Autoridad autoridad = obtenerPorId(idAsistente);
        if (autoridad.getEsActivo() == TipoEstado.INACTIVO) {
            throw new BusinessLogicException("La autoridad ya se encuentra eliminada (inactiva).");
        }
        if (!autoridadDAO.remove(idAsistente)) {
            throw new BusinessLogicException("No se pudo eliminar el rol de autoridad.");
        }
    }

    @Override
    public Autoridad obtenerPorId(int idAsistente) throws BusinessLogicException {
        Autoridad au = autoridadDAO.load(idAsistente);
        if (au == null) {
            throw new BusinessLogicException("No existe una autoridad con id " + idAsistente);
        }
        return au;
    }

    @Override
    public List<Autoridad> listar() {
        return autoridadDAO.listAll();
    }
}