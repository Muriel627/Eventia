package pe.edu.pucp.eventia.bl.acta;

import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;

import java.util.List;

public interface ActaBL {
    ActaDeRecepcion registrarActaRecepcion(ActaDeRecepcion acta);
    ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento);
    ActaDeRecepcion obtenerActaRecepcionPorId(String idActa);

    ActaDeSalida registrarActaSalida(ActaDeSalida acta);
    ActaDeSalida actualizarActaSalida(ActaDeSalida acta);
    boolean eliminarActaSalida(String idActa);
    ActaDeSalida obtenerActaSalidaPorEvento(String idEvento);
    ActaDeSalida obtenerActaSalidaPorId(String idActa);
    List<ActaDeSalida> listarActasSalida();

    boolean validarPuntajeSalida(int puntaje);
    void actualizarOportunidadOrganizador(ActaDeSalida acta);
    double obtenerRatingOrganizador(int idOrganizador);
}

