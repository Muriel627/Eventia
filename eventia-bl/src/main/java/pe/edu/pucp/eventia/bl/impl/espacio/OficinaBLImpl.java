package pe.edu.pucp.eventia.bl.impl.espacio;

import pe.edu.pucp.eventia.bl.espacio.OficinaBL;
import pe.edu.pucp.eventia.dao.espacio.OficinaDAO;
import pe.edu.pucp.eventia.dao.impl.espacio.OficinaDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.Oficina;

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
        Oficina modificada = oficinaDAO.update(oficina);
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
        return oficinaDAO.remove(idOficina);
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