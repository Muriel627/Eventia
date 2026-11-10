package pe.edu.pucp.eventia.bl.usuario;

import pe.edu.pucp.eventia.bl.BusinessLogicException;
import pe.edu.pucp.eventia.model.usuario.Organizador;

import java.util.List;

public interface OrganizadorBL {

    Organizador crear(Organizador organizador) throws BusinessLogicException;
    Organizador modificar(Organizador organizador) throws BusinessLogicException;
    // Solo quita el rol; la persona sigue existiendo como Asistente
    void eliminar(int idAsistente) throws BusinessLogicException;
    Organizador obtenerPorId(int idAsistente) throws BusinessLogicException;
    List<Organizador> listar();
    pe.edu.pucp.eventia.model.usuario.HistorialOrganizador obtenerHistorial(String identificador) throws pe.edu.pucp.eventia.bl.error.BLException;
}