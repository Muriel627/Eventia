package pe.edu.pucp.eventia.bl.acta;

import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;

import java.util.List;

public interface ActaBL {
    //Operaciones acta de recepcion
    ActaDeRecepcion registrarActaRecepcion(ActaDeRecepcion acta);
    ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento);
    ActaDeRecepcion obtenerActaRecepcionPorId(String idActa);

    //Operaciones acta de salida
    ActaDeSalida registrarActaSalida(ActaDeSalida acta);
    ActaDeSalida actualizarActaSalida(ActaDeSalida acta);
    boolean eliminarActaSalida(String idActa);
    ActaDeSalida obtenerActaSalidaPorEvento(String idEvento);
    ActaDeSalida obtenerActaSalidaPorId(String idActa);
    List<ActaDeSalida> listarActasSalida();

    //Reglas de negocio
    boolean validarPuntajeSalida(int puntaje);
    void actualizarOportunidadOrganizador(ActaDeSalida acta);
    /** Rating del organizador calculado en la BD: promedio de puntajes de sus actas de salida. */
    double obtenerRatingOrganizador(int idOrganizador);
}

