package pe.edu.pucp.eventia.dao.evento;

import pe.edu.pucp.eventia.model.evento.Ponente;

import java.sql.SQLException;
import java.util.List;

public interface PonenteDAO {

    List<Ponente> listarPorEvento(String idEvento) throws SQLException;

    Ponente obtener(int idPonente) throws SQLException;

    int insertar(Ponente ponente) throws SQLException;

    void actualizar(Ponente ponente, boolean quitarFoto) throws SQLException;

    void eliminar(int idPonente) throws SQLException;
}
