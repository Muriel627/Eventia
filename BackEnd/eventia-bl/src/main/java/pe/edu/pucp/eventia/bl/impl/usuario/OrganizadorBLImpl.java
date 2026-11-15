package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.usuario.AsistenteBL;
import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.bl.usuario.OrganizadorBL;
import pe.edu.pucp.eventia.dao.usuario.OrganizadorDAO;
import pe.edu.pucp.eventia.dao.impl.usuario.OrganizadorDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Organizador;

import java.util.List;

public class OrganizadorBLImpl implements OrganizadorBL {

    private final OrganizadorDAO organizadorDAO = new OrganizadorDAOImpl();
    private final AsistenteBL asistenteService = new AsistenteBLImpl();

    // Un Organizador ES un Asistente: primero se crea el Asistente y luego el rol.
    @Override
    public Organizador crear(Organizador o) throws BusinessLogicException {
        validarRol(o);
        asistenteService.crear(o);                        // le asigna el idAsistente a o

        Organizador guardado = organizadorDAO.save(o);
        if (guardado == null) {
            asistenteService.deshacerCreacion(o.getIdAsistente());   // evita dejar un asistente huerfano
            throw new BusinessLogicException("No se pudo registrar al organizador");
        }
        return guardado;
    }

    @Override
    public Organizador modificar(Organizador o) throws BusinessLogicException {
        validarRol(o);
        obtenerPorId(o.getIdAsistente());                 // lanza error si no existe

        asistenteService.modificar(o);                    // datos personales
        Organizador actualizado = organizadorDAO.update(o);   // datos del rol
        if (actualizado == null) {
            throw new BusinessLogicException("No se pudo modificar al organizador");
        }
        return actualizado;
    }

    @Override
    public void eliminar(int idAsistente) throws BusinessLogicException {
        Organizador organizador = obtenerPorId(idAsistente);
        if (organizador.getEsActivo() == TipoEstado.INACTIVO) {
            throw new BusinessLogicException("El organizador ya se encuentra eliminado (inactivo).");
        }
        // Ejecutamos la baja del rol en BD
        if (!organizadorDAO.remove(idAsistente)) {
            throw new BusinessLogicException("No se pudo eliminar el rol de organizador. Verifica si tiene eventos asociados.");
        }
    }

    @Override
    public Organizador obtenerPorId(int idAsistente) throws BusinessLogicException {
        Organizador o = organizadorDAO.load(idAsistente);
        if (o == null) {
            throw new BusinessLogicException("No existe un organizador con id " + idAsistente);
        }
        return o;
    }

    @Override
    public List<Organizador> listar() {
        return organizadorDAO.listAll();
    }

    @Override
    public pe.edu.pucp.eventia.model.usuario.HistorialOrganizador obtenerHistorial(String identificador) throws pe.edu.pucp.eventia.bl.error.BLException {
        if (identificador == null || identificador.isBlank()) {
            throw new pe.edu.pucp.eventia.bl.error.ValidacionException("Identificador de organizador no proporcionado.");
        }
        pe.edu.pucp.eventia.model.usuario.HistorialOrganizador h = organizadorDAO.obtenerHistorialPorIdentificador(identificador);
        if (h == null) {
            throw new pe.edu.pucp.eventia.bl.error.NoEncontradoException("No existe una ficha de organizador para «" + identificador + "».");
        }
        return h;
    }

    private void validarRol(Organizador o) throws BusinessLogicException {
        asistenteService.validar(o);
        if (AsistenteBLImpl.vacio(o.getCargo())) {
            throw new BusinessLogicException("El cargo del organizador es obligatorio");
        }
    }
}