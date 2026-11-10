package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.espacio.DireccionBL;
import pe.edu.pucp.eventia.dao.espacio.DireccionDAO;
import pe.edu.pucp.eventia.dao.espacio.OficinaDAO;
import pe.edu.pucp.eventia.dao.impl.espacio.DireccionDAOImpl;
import pe.edu.pucp.eventia.dao.impl.espacio.OficinaDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Direccion;
import pe.edu.pucp.eventia.model.espacio.Oficina;

import java.util.List;

public class DireccionBLImpl implements DireccionBL {

    private static final int MAX_NOMBRE = 100;

    private final DireccionDAO direccionDAO;
    private final OficinaDAO oficinaDAO;

    public DireccionBLImpl() {
        this.direccionDAO = new DireccionDAOImpl();
        this.oficinaDAO = new OficinaDAOImpl();
    }

    @Override
    public Direccion save(Direccion direccion) {
        validar(direccion);
        validarNombreUnico(direccion.getNombre(), 0);
        Direccion insertada = direccionDAO.save(direccion);
        if (insertada == null) {
            throw new IllegalStateException("No se pudo registrar la direccion en la base de datos.");
        }
        return insertada;
    }

    @Override
    public Direccion update(Direccion direccion) {
        validar(direccion);
        validarId(direccion.getIdDireccion());
        if (direccionDAO.load(direccion.getIdDireccion()) == null) {
            throw new IllegalArgumentException("No existe la direccion con ID " + direccion.getIdDireccion() + ".");
        }
        validarNombreUnico(direccion.getNombre(), direccion.getIdDireccion());
        Direccion modificada = direccionDAO.update(direccion);
        if (modificada == null) {
            throw new IllegalStateException("No se pudo modificar la direccion en la base de datos.");
        }
        return modificada;
    }

    @Override
    public boolean remove(Integer idDireccion) {
        validarId(idDireccion);
        Direccion actual = direccionDAO.load(idDireccion);
        if (actual == null) {
            throw new IllegalArgumentException("No existe la direccion con ID " + idDireccion + ".");
        }
        if (actual.getTipoEstado() == TipoEstado.INACTIVO) {
            throw new IllegalArgumentException("La direccion con ID " + idDireccion + " ya esta desactivada.");
        }

        // Regla de negocio: no se da de baja una direccion con oficinas activas.
        long activas = direccionDAO.listarOficinasPorDireccion(idDireccion).stream()
                .filter(Oficina::estaActiva)
                .count();
        if (activas > 0) {
            throw new IllegalArgumentException("No se puede dar de baja la direccion '" + actual.getNombre()
                    + "': tiene " + activas + " oficina(s) activa(s). Dé de baja sus oficinas primero.");
        }
        return direccionDAO.remove(idDireccion);
    }

    @Override
    public Direccion load(Integer idDireccion) {
        validarId(idDireccion);
        Direccion direccion = direccionDAO.load(idDireccion);
        if (direccion != null) {
            // Se devuelve la direccion con sus oficinas activas ya cargadas
            for (Oficina oficina : direccionDAO.listarOficinasPorDireccion(idDireccion)) {
                direccion.agregarOficina(oficina);
            }
        }
        return direccion;
    }

    @Override
    public List<Direccion> listAll() {
        return direccionDAO.listAll();
    }

    @Override
    public void asignarOficina(Integer idDireccion, Integer idOficina) {
        validarId(idDireccion);
        validarId(idOficina);
        Direccion direccion = direccionDAO.load(idDireccion);
        if (direccion == null || !direccion.estaActiva()) {
            throw new IllegalArgumentException("La direccion con ID " + idDireccion + " no existe o esta inactiva.");
        }
        Oficina oficina = oficinaDAO.load(idOficina);
        if (oficina == null || !oficina.estaActiva()) {
            throw new IllegalArgumentException("La oficina con ID " + idOficina + " no existe o esta inactiva.");
        }
        if (!direccionDAO.asignarOficina(idDireccion, idOficina)) {
            throw new IllegalStateException("No se pudo asignar la oficina a la direccion.");
        }
    }

    @Override
    public void retirarOficina(Integer idDireccion, Integer idOficina) {
        validarId(idDireccion);
        validarId(idOficina);
        if (!direccionDAO.retirarOficina(idDireccion, idOficina)) {
            throw new IllegalArgumentException("La oficina " + idOficina
                    + " no esta asignada a la direccion " + idDireccion + ".");
        }
    }

    @Override
    public List<Oficina> listarOficinasPorDireccion(Integer idDireccion) {
        validarId(idDireccion);
        return direccionDAO.listarOficinasPorDireccion(idDireccion);
    }

    // ------------------------------------------------------------------
    // Validaciones
    // ------------------------------------------------------------------
    private void validar(Direccion direccion) {
        if (direccion == null) {
            throw new IllegalArgumentException("La direccion no puede ser nula.");
        }
        String nombre = direccion.getNombre();
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la direccion es obligatorio.");
        }
        if (nombre.trim().length() > MAX_NOMBRE) {
            throw new IllegalArgumentException("El nombre de la direccion no puede superar " + MAX_NOMBRE + " caracteres.");
        }
        direccion.setNombre(nombre.trim());
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser un numero mayor a 0.");
        }
    }

    /** El nombre es UNIQUE en la BD; se valida antes para dar un mensaje claro. */
    private void validarNombreUnico(String nombre, int idPropio) {
        for (Direccion d : direccionDAO.listAll()) {
            if (d.getIdDireccion() != idPropio && d.getNombre().equalsIgnoreCase(nombre)) {
                throw new IllegalArgumentException("Ya existe una direccion con el nombre '" + nombre + "'.");
            }
        }
    }
}