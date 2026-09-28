package pe.edu.pucp.eventia.bl;

import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;

import java.util.List;

public interface ActaBL {
    // --- Operaciones Acta de Recepción ---
    ActaDeRecepcion registrarActaRecepcion(ActaDeRecepcion acta);
    ActaDeRecepcion obtenerActaRecepcionPorEvento(String idEvento);
    ActaDeRecepcion obtenerActaRecepcionPorId(String idActa);

    // --- Operaciones Acta de Salida ---
    ActaDeSalida registrarActaSalida(ActaDeSalida acta);
    ActaDeSalida actualizarActaSalida(ActaDeSalida acta);
    boolean eliminarActaSalida(String idActa);
    ActaDeSalida obtenerActaSalidaPorEvento(String idEvento);
    ActaDeSalida obtenerActaSalidaPorId(String idActa);
    List<ActaDeSalida> listarActasSalida();

    // --- Reglas de Negocio ---
    boolean validarPuntajeSalida(int puntaje);
    void actualizarOportunidadOrganizador(ActaDeSalida acta);
}
