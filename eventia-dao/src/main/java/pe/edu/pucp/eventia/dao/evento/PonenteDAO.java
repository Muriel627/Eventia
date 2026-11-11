package pe.edu.pucp.eventia.dao.evento;

import pe.edu.pucp.eventia.model.evento.Ponente;

import java.sql.SQLException;
import java.util.List;

/** Integrante 3 - Ponentes por evento (tabla PONENTE). */
public interface PonenteDAO {

    List<Ponente> listarPorEvento(String idEvento) throws SQLException;

    /** null si no existe. */
    Ponente obtener(int idPonente) throws SQLException;

    /** Devuelve el id generado. */
    int insertar(Ponente ponente) throws SQLException;

    /** Si foto es null se conserva la actual, salvo que quitarFoto sea true. */
    void actualizar(Ponente ponente, boolean quitarFoto) throws SQLException;

    void eliminar(int idPonente) throws SQLException;
}
