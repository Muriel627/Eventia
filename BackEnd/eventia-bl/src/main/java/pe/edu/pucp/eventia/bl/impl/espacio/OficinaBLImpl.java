package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.espacio.OficinaBL;
import pe.edu.pucp.eventia.dao.espacio.OficinaDAO;
import pe.edu.pucp.eventia.dao.impl.espacio.OficinaDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.model.espacio.OficinaDetalle;
import java.util.List;
import java.util.regex.Pattern;

public class OficinaBLImpl implements OficinaBL {

    private static final int MAX_NOMBRE = 100;
    private static final int MAX_ANEXO = 10;
    private static final int MAX_URL = 200;
    private static final int MAX_CORREO = 100;

    private static final Pattern PATRON_ANEXO = Pattern.compile("^[0-9]{1,10}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PATRON_URL = Pattern.compile("^https?://\\S+$", Pattern.CASE_INSENSITIVE);

    private final OficinaDAO oficinaDAO;

    public OficinaBLImpl() {
        this.oficinaDAO = new OficinaDAOImpl();
    }

    @Override
    public Oficina save(Oficina oficina) {
        validar(oficina);
        validarNombreUnico(oficina.getNombre(), 0);
        Oficina insertada = oficinaDAO.save(oficina);
        if (insertada == null) {
            throw new IllegalStateException("No se pudo registrar la oficina en la base de datos.");
        }
        return insertada;
    }

    @Override
    public Oficina update(Oficina oficina) {
        validar(oficina);
        validarId(oficina.getIdOficina());
        if (oficinaDAO.load(oficina.getIdOficina()) == null) {
            throw new IllegalArgumentException("No existe la oficina con ID " + oficina.getIdOficina() + ".");
        }
        validarNombreUnico(oficina.getNombre(), oficina.getIdOficina());
        Oficina modificada = TraducirErrores.ejecutar(() -> oficinaDAO.update(oficina));
        if (modificada == null) {
            throw new IllegalStateException("No se pudo modificar la oficina en la base de datos.");
        }
        return modificada;
    }

    @Override
    public boolean remove(Integer idOficina) {
        validarId(idOficina);
        Oficina actual = oficinaDAO.load(idOficina);
        if (actual == null) {
            throw new IllegalArgumentException("No existe la oficina con ID " + idOficina + ".");
        }
        if (actual.getTipoEstado() == TipoEstado.INACTIVO) {
            throw new IllegalArgumentException("La oficina con ID " + idOficina + " ya esta desactivada.");
        }

        // Regla de negocio: no se da de baja una oficina con espacios activos a su cargo.
        try {
            OficinaDetalle detalle = oficinaDAO.obtenerDetalle(idOficina);
            if (detalle != null && detalle.cantidadEspacios() > 0) {
                throw new IllegalArgumentException("No se puede dar de baja la oficina '" + actual.getNombre()
                        + "': tiene " + detalle.cantidadEspacios() + " espacio(s) activo(s) a su cargo.");
            }
        } catch (java.sql.SQLException ex) {
            throw new IllegalStateException("No se pudo verificar los espacios de la oficina.", ex);
        }
        // El SQL repite la regla dentro de una transaccion (cubre el caso de un espacio creado en paralelo).
        boolean baja = TraducirErrores.ejecutar(() -> oficinaDAO.remove(idOficina));
        if (!baja) {
            throw new IllegalStateException("No se pudo dar de baja la oficina en la base de datos.");
        }
        return true;
    }

    @Override
    public Oficina load(Integer idOficina) {
        validarId(idOficina);
        return oficinaDAO.load(idOficina);
    }

    @Override
    public List<Oficina> listAll() {
        return oficinaDAO.listAll();
    }

    @Override
    public Oficina reactivar(Integer idOficina) {
        Oficina oficina = load(idOficina);
        if (oficina == null) {
            throw new IllegalArgumentException("No existe la oficina con ID " + idOficina + ".");
        }
        if (oficina.getTipoEstado() == TipoEstado.ACTIVO) {
            return oficina;
        }
        oficina.habilitar();
        return update(oficina);
    }


    // ------------------------------------------------------------------
    // Usados por la API REST (RF-02)
    // ------------------------------------------------------------------
    @Override
    public List<OficinaDetalle> listarDetalle() throws BLException {
        try {
            return oficinaDAO.listarDetalle();
        } catch (java.sql.SQLException ex) {
            throw new BLException("No se pudo listar las oficinas.", ex);
        }
    }

    @Override
    public OficinaDetalle obtenerDetalle(int idOficina) throws BLException {
        try {
            OficinaDetalle detalle = oficinaDAO.obtenerDetalle(idOficina);
            if (detalle == null) {
                throw new NoEncontradoException("No existe la oficina con ID " + idOficina + ".");
            }
            return detalle;
        } catch (java.sql.SQLException ex) {
            throw new BLException("No se pudo obtener la oficina.", ex);
        }
    }

    @Override
    public OficinaDetalle registrarCompleta(Oficina oficina, int idDireccion, Integer idAdministrador,
                                            String cargoAdministrador) throws BLException {
        try {
            validar(oficina);
            validarNombreUnico(oficina.getNombre(), 0);
        } catch (IllegalArgumentException ex) {
            throw new ValidacionException(ex.getMessage());
        }
        if (idDireccion <= 0) {
            throw new ValidacionException("Seleccione la direccion a la que pertenece la oficina.");
        }
        try {
            int id = oficinaDAO.registrarCompleta(oficina, idDireccion, idAdministrador, cargoAdministrador);
            return obtenerDetalle(id);
        } catch (java.sql.SQLException ex) {
            // Los SIGNAL del procedimiento traen un mensaje pensado para el usuario.
            if ("45000".equals(ex.getSQLState())) {
                throw new ValidacionException(ex.getMessage());
            }
            throw new BLException("No se pudo registrar la oficina.", ex);
        }
    }

    // ------------------------------------------------------------------
    // Validaciones
    // ------------------------------------------------------------------
    private void validar(Oficina oficina) {
        if (oficina == null) {
            throw new IllegalArgumentException("La oficina no puede ser nula.");
        }

        String nombre = oficina.getNombre();
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la oficina es obligatorio.");
        }
        if (nombre.trim().length() > MAX_NOMBRE) {
            throw new IllegalArgumentException("El nombre de la oficina no puede superar " + MAX_NOMBRE + " caracteres.");
        }
        oficina.setNombre(nombre.trim());

        String anexo = limpiar(oficina.getTelefonoAnexo());
        if (anexo != null && (anexo.length() > MAX_ANEXO || !PATRON_ANEXO.matcher(anexo).matches())) {
            throw new IllegalArgumentException("El anexo debe tener solo digitos (maximo " + MAX_ANEXO + ").");
        }
        oficina.setTelefonoAnexo(anexo);

        String url = limpiar(oficina.getSitioWebUrl());
        if (url != null && (url.length() > MAX_URL || !PATRON_URL.matcher(url).matches())) {
            throw new IllegalArgumentException("El sitio web debe empezar con http:// o https:// (maximo " + MAX_URL + " caracteres).");
        }
        oficina.setSitioWebUrl(url);

        String correo = limpiar(oficina.getCorreoElectronico());
        if (correo != null && (correo.length() > MAX_CORREO || !PATRON_CORREO.matcher(correo).matches())) {
            throw new IllegalArgumentException("El correo electronico no tiene un formato valido.");
        }
        oficina.setCorreoElectronico(correo);
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser un numero mayor a 0.");
        }
    }

    /** El nombre es UNIQUE en la BD; se valida antes para dar un mensaje claro. */
    private void validarNombreUnico(String nombre, int idPropio) {
        for (Oficina o : oficinaDAO.listAll()) {
            if (o.getIdOficina() != idPropio && o.getNombre().equalsIgnoreCase(nombre)) {
                throw new IllegalArgumentException("Ya existe una oficina con el nombre '" + nombre + "'.");
            }
        }
    }

    private String limpiar(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}