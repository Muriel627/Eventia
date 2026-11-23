package pe.edu.pucp.eventia.bl.evento;

import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.model.evento.Ponente;
import pe.edu.pucp.eventia.model.evento.SolicitudDetalle;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface EventoGestionBL {

    SolicitudDetalle cancelar(String idEvento, String identificador, boolean porAdministrador, String motivo)
            throws BLException;

    SolicitudDetalle reprogramar(String idEvento, String identificador, boolean porAdministrador, int idEspacio,
                                 LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo)
            throws BLException;

    List<Ponente> listarPonentes(String idEvento) throws BLException;

    Ponente obtenerPonente(int idPonente) throws BLException;

    Ponente registrarPonente(Ponente ponente) throws BLException;

    Ponente actualizarPonente(Ponente ponente, boolean quitarFoto) throws BLException;

    void eliminarPonente(int idPonente) throws BLException;
}
