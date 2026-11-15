package pe.edu.pucp.eventia.dao.evento;

import pe.edu.pucp.eventia.model.evento.DatosAsistencia;

import java.sql.SQLException;

/** Registro de la asistencia efectiva a un evento (codigo QR del asistente). */
public interface AsistenciaDAO {

    /** Datos de la inscripcion para validar el codigo, o null si no existe. */
    DatosAsistencia obtener(int idInscripcion) throws SQLException;

    /** Marca que la persona asistio. Solo cuenta si su inscripcion sigue vigente. */
    boolean marcar(int idInscripcion) throws SQLException;
}
