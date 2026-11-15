package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.usuario.AdministradorBL;
import pe.edu.pucp.eventia.bl.usuario.AsistenteBL;
import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.dao.usuario.AdministradorDAO;
import pe.edu.pucp.eventia.dao.impl.usuario.AdministradorDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Administrador;

import java.util.List;

public class AdministradorBLImpl implements AdministradorBL {

    private final AdministradorDAO administradorDAO = new AdministradorDAOImpl();
    private final AsistenteBL asistenteService = new AsistenteBLImpl();

    @Override
    public Administrador crear(Administrador ad) throws BusinessLogicException {
        validarRol(ad);
        asistenteService.crear(ad);                       // le asigna el idAsistente a ad

        administradorDAO.save(ad);
        // El DAO de administrador no avisa si falla, asi que se comprueba buscandolo
        if (administradorDAO.load(ad.getIdAsistente()) == null) {
            asistenteService.deshacerCreacion(ad.getIdAsistente());
            throw new BusinessLogicException("No se pudo registrar al administrador (revise que la oficina exista)");
        }
        return ad;
    }

    @Override
    public Administrador modificar(Administrador ad) throws BusinessLogicException {
        validarRol(ad);
        obtenerPorId(ad.getIdAsistente());

        asistenteService.modificar(ad);                   // datos personales
        administradorDAO.update(ad);                      // cargo y oficina
        return ad;
    }

    @Override
    public void eliminar(int idAsistente) throws BusinessLogicException {
        Administrador administrador = obtenerPorId(idAsistente);
        if (administrador.getEsActivo() == TipoEstado.INACTIVO) {
            throw new BusinessLogicException("El administrador ya se encuentra eliminado (inactivo).");
        }
        if (!administradorDAO.remove(idAsistente)) {
            throw new BusinessLogicException("No se pudo eliminar el rol de administrador.");
        }
    }

    @Override
    public Administrador obtenerPorId(int idAsistente) throws BusinessLogicException {
        Administrador ad = administradorDAO.load(idAsistente);
        if (ad == null) {
            throw new BusinessLogicException("No existe un administrador con id " + idAsistente);
        }
        return ad;
    }

    @Override
    public List<Administrador> listar() {
        return administradorDAO.listAll();
    }

    private void validarRol(Administrador ad) throws BusinessLogicException {
        asistenteService.validar(ad);
        if (AsistenteBLImpl.vacio(ad.getCargo())) {
            throw new BusinessLogicException("El cargo del administrador es obligatorio");
        }
        if (ad.getOficinaRelacionada() == null || ad.getOficinaRelacionada().getIdOficina() <= 0) {
            throw new BusinessLogicException("El administrador debe tener una oficina asignada");
        }
    }
}