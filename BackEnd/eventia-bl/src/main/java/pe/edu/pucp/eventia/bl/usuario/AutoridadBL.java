package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.bl.error.BusinessLogicException;
import pe.edu.pucp.eventia.model.usuario.Autoridad;

import java.util.List;

public interface AutoridadBL {

    Autoridad crear(Autoridad autoridad) throws BusinessLogicException;
    Autoridad modificar(Autoridad autoridad) throws BusinessLogicException;
    void eliminar(int idAsistente) throws BusinessLogicException;
    Autoridad obtenerPorId(int idAsistente) throws BusinessLogicException;
    List<Autoridad> listar();
}