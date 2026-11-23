package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.bl.error.BusinessLogicException;
import pe.edu.pucp.eventia.model.usuario.Administrador;

import java.util.List;

public interface AdministradorBL {

    Administrador crear(Administrador administrador) throws BusinessLogicException;
    Administrador modificar(Administrador administrador) throws BusinessLogicException;
    void eliminar(int idAsistente) throws BusinessLogicException;
    Administrador obtenerPorId(int idAsistente) throws BusinessLogicException;
    List<Administrador> listar();
}