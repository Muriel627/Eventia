package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.usuario.Asistente;

import java.util.List;

public interface AsistenteBL {

    Asistente crear(Asistente asistente) throws BusinessLogicException;
    Asistente modificar(Asistente asistente) throws BusinessLogicException;
    void eliminar(int idAsistente) throws BusinessLogicException;
    Asistente obtenerPorId(int idAsistente) throws BusinessLogicException;
    List<Asistente> listar();
    // Los usan los servicios de rol (Organizador, Administrador, Autoridad)
    void validar(Asistente asistente) throws BusinessLogicException;
    void deshacerCreacion(int idAsistente);
}