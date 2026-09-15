package pe.edu.pucp.eventia.dao;

import pe.edu.pucp.eventia.model.Evento;
import java.util.ArrayList;

public interface EventoDAO {
    void insertar(Evento evento);
    void actualizar(Evento evento);
    void eliminar(int idEvento);
    Evento obtenerPorId(int idEvento);
    ArrayList<Evento> listarTodos();
}
