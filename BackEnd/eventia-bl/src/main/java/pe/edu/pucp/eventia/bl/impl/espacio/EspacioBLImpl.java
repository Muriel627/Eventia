package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.espacio.EspacioBL;
import pe.edu.pucp.eventia.dao.espacio.BloqueoMantenimientoDAO;
import pe.edu.pucp.eventia.dao.espacio.EspacioDAO;
import pe.edu.pucp.eventia.dao.impl.espacio.BloqueoMantenimientoDAOImpl;
import pe.edu.pucp.eventia.dao.impl.espacio.EspacioDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEspacio;
import pe.edu.pucp.eventia.model.enums.TipoEstadoRecurso;
import pe.edu.pucp.eventia.model.espacio.BloqueoMantenimiento;
import pe.edu.pucp.eventia.model.espacio.ConflictoHorario;
import pe.edu.pucp.eventia.model.espacio.Espacio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class EspacioBLImpl implements EspacioBL {

    /** Tope de las columnas SMALLINT UNSIGNED (capacidadMaxima). */
    private static final int MAXIMO_SMALLINT = 65535;

    private final EspacioDAO espacioDAO;
    private final BloqueoMantenimientoDAO bloqueoDAO;

    public EspacioBLImpl() {
        this.espacioDAO = new EspacioDAOImpl();
        this.bloqueoDAO = new BloqueoMantenimientoDAOImpl();
    }

    @Override
    public Espacio save(Espacio espacio) {
        validar(espacio);
        if (espacio.getEstado() == null) {
            espacio.setEstado(TipoEstadoRecurso.DISPONIBLE);
        }
        return TraducirErrores.ejecutar(() -> espacioDAO.save(espacio));
    }

    /** Edita los datos; el estado NO se cambia aqui (usar cambiarEstado / remove). */
    @Override
    public Espacio update(Espacio espacio) {
        validar(espacio);
        Espacio actual = load(espacio.getIdEspacio());
        espacio.setEstado(actual.getEstado());
        return TraducirErrores.ejecutar(() -> espacioDAO.update(espacio));
    }

    /** Baja logica. El SQL la rechaza si hay eventos futuros pendientes o aprobados. */
    @Override
    public boolean remove(Integer id) {
        load(id);
        return TraducirErrores.ejecutar(() -> espacioDAO.remove(id));
    }

    /** Lanza NoEncontradoException (404) si no existe. */
    @Override
    public Espacio load(Integer id) {
        Espacio espacio = (id == null) ? null : espacioDAO.load(id);
        if (espacio == null) {
            throw new NoEncontradoException("El espacio " + id + " no existe");
        }
        return espacio;
    }

    @Override
    public List<Espacio> listAll() {
        return espacioDAO.listAll();
    }

    @Override
    public List<Espacio> listarEspaciosDisponibles() {
        return espacioDAO.listarEspaciosDisponibles();
    }

    @Override
    public List<Espacio> listarConFiltros(String texto, TipoEspacio tipo, TipoEstadoRecurso estado,
                                          Integer idOficina, boolean incluirBaja) {
        return espacioDAO.listarConFiltros(texto, tipo, estado, idOficina, incluirBaja);
    }

    @Override
    public void cambiarEstado(int idEspacio, TipoEstadoRecurso estado) {
        if (estado == null) {
            throw new ValidacionException("El estado es obligatorio");
        }
        load(idEspacio);
        TraducirErrores.ejecutarVoid(() -> espacioDAO.cambiarEstado(idEspacio, estado));
    }

    @Override
    public List<Espacio> buscarDisponibles(LocalDate fecha, LocalTime inicio, LocalTime fin,
                                           Integer aforo, Integer idOficina) {
        validarRango(fecha, inicio, fin);
        if (aforo != null && aforo <= 0) {
            throw new ValidacionException("El aforo debe ser mayor a 0");
        }
        return espacioDAO.buscarDisponibles(fecha, inicio, fin, aforo, idOficina);
    }

    @Override
    public List<ConflictoHorario> conflictos(int idEspacio, LocalDate fecha, LocalTime inicio,
                                             LocalTime fin, String idEventoExcluir) {
        validarRango(fecha, inicio, fin);
        load(idEspacio);
        return espacioDAO.conflictos(idEspacio, fecha, inicio, fin, idEventoExcluir);
    }

    @Override
    public Optional<LocalTime> horarioSugerido(int idEspacio, LocalDate fecha, LocalTime inicio, LocalTime fin) {
        validarRango(fecha, inicio, fin);
        load(idEspacio);
        return Optional.ofNullable(espacioDAO.horarioSugerido(idEspacio, fecha, inicio, fin));
    }

    @Override
    public BloqueoMantenimiento programarMantenimiento(int idEspacio, String motivo,
                                                       LocalDateTime inicio, LocalDateTime fin) {
        if (motivo == null || motivo.isBlank()) {
            throw new ValidacionException("El motivo del mantenimiento es obligatorio");
        }
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new ValidacionException("La fecha fin debe ser posterior a la fecha inicio");
        }
        load(idEspacio);
        BloqueoMantenimiento bloqueo = new BloqueoMantenimiento(motivo.trim(), inicio, fin);
        return TraducirErrores.ejecutar(() -> bloqueoDAO.saveEnEspacio(idEspacio, bloqueo));
    }

    @Override
    public List<BloqueoMantenimiento> listarBloqueos(int idEspacio) {
        load(idEspacio);
        return bloqueoDAO.listarPorEspacio(idEspacio);
    }

    @Override
    public void cancelarBloqueo(int idBloqueo) {
        if (bloqueoDAO.load(idBloqueo) == null) {
            throw new NoEncontradoException("El bloqueo " + idBloqueo + " no existe");
        }
        TraducirErrores.ejecutarVoid(() -> bloqueoDAO.cancelar(idBloqueo));
    }

    private void validar(Espacio e) {
        if (e == null) {
            throw new ValidacionException("Los datos del espacio son obligatorios");
        }
        if (e.getNombre() == null || e.getNombre().isBlank()) {
            throw new ValidacionException("El nombre del espacio es obligatorio");
        }
        if (e.getUbicacion() == null || e.getUbicacion().isBlank()) {
            throw new ValidacionException("La ubicacion es obligatoria");
        }
        if (e.getTipoEspacio() == null) {
            throw new ValidacionException("El tipo de espacio es obligatorio");
        }
        if (e.getCapacidadMaxima() < 1 || e.getCapacidadMaxima() > MAXIMO_SMALLINT) {
            throw new ValidacionException("La capacidad maxima debe estar entre 1 y " + MAXIMO_SMALLINT);
        }
        if (e.getOficinaResponsable() == null || e.getOficinaResponsable().getIdOficina() <= 0) {
            throw new ValidacionException("La oficina responsable es obligatoria");
        }
        e.setNombre(e.getNombre().trim());
        e.setUbicacion(e.getUbicacion().trim());
    }

    private void validarRango(LocalDate fecha, LocalTime inicio, LocalTime fin) {
        if (fecha == null || inicio == null || fin == null) {
            throw new ValidacionException("La fecha, la hora de inicio y la hora de fin son obligatorias");
        }
        if (!fin.isAfter(inicio)) {
            throw new ValidacionException("La hora de fin debe ser posterior a la hora de inicio");
        }
    }

    @Override
    public BloqueoMantenimiento modificarBloqueo(int idBloqueo, String motivo,
                                                 LocalDateTime inicio, LocalDateTime fin) {
        if (motivo == null || motivo.isBlank()) {
            throw new ValidacionException("El motivo del mantenimiento es obligatorio");
        }
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new ValidacionException("La fecha fin debe ser posterior a la fecha inicio");
        }
        BloqueoMantenimiento bloqueo = bloqueoDAO.load(idBloqueo);
        if (bloqueo == null) {
            throw new NoEncontradoException("El bloqueo " + idBloqueo + " no existe");
        }
        bloqueo.setMotivo(motivo.trim());
        bloqueo.setFechaHoraInicio(inicio);
        bloqueo.setFechaHoraFin(fin);
        return TraducirErrores.ejecutar(() -> bloqueoDAO.update(bloqueo));
    }
}