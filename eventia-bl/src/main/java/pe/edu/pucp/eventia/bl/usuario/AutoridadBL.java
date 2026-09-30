package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.usuario.Autoridad;

import java.util.List;

public interface AutoridadBL {

    Autoridad crear(Autoridad autoridad) throws BusinessLogicException;
    // AUTORIDAD no tiene campos propios: solo se modifican los datos personales
    Autoridad modificar(Autoridad autoridad) throws BusinessLogicException;
    // Solo quita el rol; la persona sigue existiendo como Asistente
    void eliminar(int idAsistente) throws BusinessLogicException;
    Autoridad obtenerPorId(int idAsistente) throws BusinessLogicException;
    List<Autoridad> listar();
}