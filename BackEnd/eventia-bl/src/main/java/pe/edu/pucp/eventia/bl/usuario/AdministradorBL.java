package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.usuario.Administrador;

import java.util.List;

public interface AdministradorBL {

    Administrador crear(Administrador administrador) throws BusinessLogicException;
    Administrador modificar(Administrador administrador) throws BusinessLogicException;
    // Solo quita el rol; la persona sigue existiendo como Asistente
    void eliminar(int idAsistente) throws BusinessLogicException;
    Administrador obtenerPorId(int idAsistente) throws BusinessLogicException;
    List<Administrador> listar();
}