package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.usuario.AsistenteBL;
import pe.edu.pucp.eventia.bl.error.BusinessLogicException;
import pe.edu.pucp.eventia.dao.usuario.AsistenteDAO;
import pe.edu.pucp.eventia.dao.impl.usuario.AsistenteDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.util.List;

public class AsistenteBLImpl implements AsistenteBL {

    private final AsistenteDAO asistenteDAO = new AsistenteDAOImpl();

    @Override
    public Asistente crear(Asistente a) throws BusinessLogicException {
        validar(a);
        validarDuplicados(a);

        Asistente guardado = asistenteDAO.save(a);
        if (guardado == null || guardado.getIdAsistente() <= 0) {
            throw new BusinessLogicException("No se pudo registrar al asistente");
        }
        return guardado;
    }

    @Override
    public Asistente modificar(Asistente a) throws BusinessLogicException {
        validar(a);
        obtenerPorId(a.getIdAsistente());
        validarDuplicados(a);

        Asistente actualizado = asistenteDAO.update(a);
        if (actualizado == null) {
            throw new BusinessLogicException("No se pudo modificar al asistente");
        }
        return actualizado;
    }

    @Override
    public void eliminar(int idAsistente) throws BusinessLogicException {
        Asistente asistente = obtenerPorId(idAsistente);

        if (asistente.getEsActivo() == TipoEstado.INACTIVO) {
            throw new BusinessLogicException("El asistente ya se encuentra eliminado (inactivo).");
        }

        if (!asistenteDAO.remove(idAsistente)) {
            throw new BusinessLogicException("No se pudo eliminar al asistente");
        }
    }

    @Override
    public Asistente obtenerPorId(int idAsistente) throws BusinessLogicException {
        Asistente a = asistenteDAO.load(idAsistente);
        if (a == null) {
            throw new pe.edu.pucp.eventia.bl.error.NoEncontradoException("No existe un asistente con id " + idAsistente);
        }
        return a;
    }

    @Override
    public List<Asistente> listar() {
        return asistenteDAO.listAll();
    }

    @Override
    public void deshacerCreacion(int idAsistente) {
        try {
            asistenteDAO.remove(idAsistente);
        } catch (RuntimeException ex) {
        }
    }

    @Override
    public void validar(Asistente a) throws BusinessLogicException {
        if (a == null) {
            throw new BusinessLogicException("El asistente no puede ser nulo");
        }
        if (vacio(a.getDocumentoIdentidad())) {
            throw new BusinessLogicException("El documento de identidad es obligatorio");
        }
        if (vacio(a.getCodigoPUCP())) {
            throw new BusinessLogicException("El codigo PUCP es obligatorio");
        }
        if (vacio(a.getNombres())) {
            throw new BusinessLogicException("Los nombres son obligatorios");
        }
        if (vacio(a.getApellidoPaterno()) && !a.esOrganizacion()
                && !(a.getCodigoPUCP() != null && a.getCodigoPUCP().startsWith("ORG"))) {
            throw new BusinessLogicException("El apellido paterno es obligatorio");
        }
        if (vacio(a.getCorreoElectronico()) || !a.getCorreoElectronico().contains("@")) {
            throw new BusinessLogicException("El correo electronico no es valido");
        }
        if (a.getEsActivo() == null) {
            throw new BusinessLogicException("El estado es obligatorio");
        }
        if (a.getCategoriaUsuario() == null) {
            throw new BusinessLogicException("La categoria de usuario es obligatoria");
        }
    }

    private void validarDuplicados(Asistente a) throws BusinessLogicException {
        for (Asistente otro : asistenteDAO.listAll()) {
            if (otro.getIdAsistente() == a.getIdAsistente()) {
                continue;
            }
            if (otro.getCorreoElectronico().equalsIgnoreCase(a.getCorreoElectronico())) {
                throw new BusinessLogicException("El correo ya esta registrado");
            }
            if (otro.getDocumentoIdentidad().equals(a.getDocumentoIdentidad())) {
                throw new BusinessLogicException("El documento de identidad ya esta registrado");
            }
            if (otro.getCodigoPUCP().equals(a.getCodigoPUCP())) {
                throw new BusinessLogicException("El codigo PUCP ya esta registrado");
            }
        }
    }

    public static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}