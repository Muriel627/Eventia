package pe.edu.pucp.eventia.dao.espacio;

import pe.edu.pucp.eventia.dao.BaseDAO;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.ConflictoHorario;
import pe.edu.pucp.eventia.model.espacio.Espacio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface EspacioDAO extends BaseDAO<Espacio, Integer> {

    List<Espacio> listarEspaciosDisponibles();

    /** GET /espacios: todos los filtros son opcionales (null = sin filtro). */
    List<Espacio> listarConFiltros(String texto, TipoEspacio tipo, TipoEstadoRecurso estado,
                                   Integer idOficina, boolean incluirBaja);

    /** GET /espacios/disponibles: libres en esa fecha y horario, con aforo y oficina opcionales. */
    List<Espacio> buscarDisponibles(LocalDate fecha, LocalTime inicio, LocalTime fin,
                                    Integer aforo, Integer idOficina);

    /** C1: eventos que chocan. idEventoExcluir puede ser null. */
    List<ConflictoHorario> conflictos(int idEspacio, LocalDate fecha, LocalTime inicio,
                                      LocalTime fin, String idEventoExcluir);

    /** C1: primer bloque libre de la misma duracion; null si no hay (la API responde 204). */
    LocalTime horarioSugerido(int idEspacio, LocalDate fecha, LocalTime inicio, LocalTime fin);

    /** Habilitar, DANIADO, EN_MANTENIMIENTO o DE_BAJA (esta ultima se valida en el SQL). */
    void cambiarEstado(int idEspacio, TipoEstadoRecurso estado);
}
