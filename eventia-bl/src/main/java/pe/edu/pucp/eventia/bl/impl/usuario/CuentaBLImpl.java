package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.autenticacion.AutenticadorPUCPBL;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.autenticacion.AutenticadorPUCPSimuladoBLImpl;
import pe.edu.pucp.eventia.bl.usuario.AsistenteBL;
import pe.edu.pucp.eventia.bl.usuario.CuentaBL;
import pe.edu.pucp.eventia.dao.impl.usuario.CuentaDAOImpl;
import pe.edu.pucp.eventia.dao.usuario.CuentaDAO;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class CuentaBLImpl implements CuentaBL {

    // 8 digitos para personas; ORG + 5 digitos para organizaciones estudiantiles.
    private static final Pattern CODIGO_PUCP = Pattern.compile("^(\\d{8}|ORG\\d{5})$");
    private static final String DOMINIO_PUCP = "@pucp.edu.pe";

    private final CuentaDAO cuentaDAO = new CuentaDAOImpl();
    private final AsistenteBL asistenteBL = new AsistenteBLImpl();
    private final AutenticadorPUCPBL autenticador = new AutenticadorPUCPSimuladoBLImpl();

    // ------------------------------------------------------------------
    // RF-01 Inicio de sesion
    // ------------------------------------------------------------------
    @Override
    public CuentaEventia iniciarSesion(String identificador, String contrasena) throws BLException {
        if (identificador == null || identificador.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new ValidacionException("Ingrese su codigo o correo PUCP y su contrasena.");
        }
        try {
            // La contrasena la valida la PUCP (simulado): Eventia nunca la guarda.
            autenticador.autenticar(identificador, contrasena);
        } catch (IllegalArgumentException ex) {
            throw new ValidacionException(ex.getMessage());
        }
        try {
            CuentaEventia cuenta = cuentaDAO.buscarPorIdentificador(identificador);
            if (cuenta == null) {
                throw new NoEncontradoException("No existe una cuenta de Eventia para " + identificador.trim() + ".");
            }
            if (!cuenta.estaActiva()) {
                throw new ValidacionException("La cuenta esta desactivada. Comuniquese con el administrador.");
            }
            cuentaDAO.registrarAcceso(cuenta.idAsistente());
            return cuenta;
        } catch (SQLException ex) {
            throw new BLException("No se pudo iniciar sesion: " + ex.getMessage(), ex);
        }
    }

    // ------------------------------------------------------------------
    // RF-02 Gestion de usuarios
    // ------------------------------------------------------------------
    @Override
    public List<CuentaEventia> listar(String texto, String rol) throws BLException {
        try {
            String filtro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
            return cuentaDAO.listar().stream()
                    .filter(c -> filtro.isEmpty()
                            || c.nombreCompleto().toLowerCase(Locale.ROOT).contains(filtro)
                            || c.codigoPUCP().contains(filtro)
                            || c.correo().toLowerCase(Locale.ROOT).contains(filtro))
                    .filter(c -> rol == null || rol.isBlank() || c.rolMasAlto().equalsIgnoreCase(rol))
                    .toList();
        } catch (SQLException ex) {
            throw new BLException("No se pudo listar los usuarios.", ex);
        }
    }

    @Override
    public CuentaEventia obtener(int idAsistente) throws BLException {
        try {
            CuentaEventia cuenta = cuentaDAO.buscarPorId(idAsistente);
            if (cuenta == null) {
                throw new NoEncontradoException("No existe el usuario con ID " + idAsistente + ".");
            }
            return cuenta;
        } catch (SQLException ex) {
            throw new BLException("No se pudo obtener el usuario.", ex);
        }
    }

    @Override
    public List<CuentaEventia> listarCandidatosAdministrador() throws BLException {
        try {
            return cuentaDAO.listarCandidatosAdministrador();
        } catch (SQLException ex) {
            throw new BLException("No se pudo listar los candidatos a administrador.", ex);
        }
    }

    @Override
    public CuentaEventia registrar(Asistente asistente) throws BLException {
        validar(asistente, 0);
        asistente.setEsActivo(TipoEstado.ACTIVO);
        Asistente creado = asistenteBL.crear(asistente);
        return sincronizarYObtener(creado.getIdAsistente());
    }

    @Override
    public CuentaEventia actualizar(Asistente asistente) throws BLException {
        obtener(asistente.getIdAsistente());           // 404 si no existe
        validar(asistente, asistente.getIdAsistente());
        asistenteBL.modificar(asistente);
        return sincronizarYObtener(asistente.getIdAsistente());
    }

    @Override
    public CuentaEventia cambiarEstado(int idAsistente, boolean activo) throws BLException {
        CuentaEventia actual = obtener(idAsistente);
        if (actual.estaActiva() == activo) {
            return actual;
        }
        if (!activo && actual.administraOficina()) {
            throw new ValidacionException("No se puede desactivar a " + actual.nombreCompleto()
                    + ": administra la oficina " + actual.oficina() + ". Asigne otro administrador primero.");
        }
        Asistente asistente = asistenteBL.obtenerPorId(idAsistente);
        asistente.setEsActivo(activo ? TipoEstado.ACTIVO : TipoEstado.INACTIVO);
        asistenteBL.modificar(asistente);
        return obtener(idAsistente);
    }

    // ------------------------------------------------------------------
    // Validaciones (las mismas que mostraba el frontend)
    // ------------------------------------------------------------------
    private void validar(Asistente a, int idPropio) throws BLException {
        if (a.getCodigoPUCP() == null || !CODIGO_PUCP.matcher(a.getCodigoPUCP().trim()).matches()) {
            throw new ValidacionException("El codigo PUCP debe tener 8 digitos (u ORG + 5 digitos para organizaciones).");
        }
        if (a.getCorreoElectronico() == null
                || !a.getCorreoElectronico().trim().toLowerCase(Locale.ROOT).endsWith(DOMINIO_PUCP)) {
            throw new ValidacionException("El correo debe ser institucional (" + DOMINIO_PUCP + ").");
        }
        if (a.getNombres() == null || a.getNombres().isBlank()
                || a.getApellidoPaterno() == null || a.getApellidoPaterno().isBlank()) {
            throw new ValidacionException("Los nombres y el apellido paterno son obligatorios.");
        }
        if (a.getDocumentoIdentidad() == null || a.getDocumentoIdentidad().isBlank()) {
            throw new ValidacionException("El documento de identidad es obligatorio.");
        }
        if (a.getCategoriaUsuario() == null) {
            throw new ValidacionException("Seleccione la categoria del usuario.");
        }
        a.setCodigoPUCP(a.getCodigoPUCP().trim());
        a.setCorreoElectronico(a.getCorreoElectronico().trim().toLowerCase(Locale.ROOT));
        a.setDocumentoIdentidad(a.getDocumentoIdentidad().trim());

        // Codigo, correo y documento son claves candidatas (UNIQUE en ASISTENTE):
        // se valida antes para devolver un mensaje claro en vez de un error SQL.
        try {
            for (CuentaEventia c : cuentaDAO.listar()) {
                if (c.idAsistente() == idPropio) continue;
                if (c.codigoPUCP().equals(a.getCodigoPUCP())) {
                    throw new ValidacionException("Ya existe un usuario con el codigo " + a.getCodigoPUCP() + ".");
                }
                if (c.correo().equalsIgnoreCase(a.getCorreoElectronico())) {
                    throw new ValidacionException("Ya existe un usuario con el correo " + a.getCorreoElectronico() + ".");
                }
                if (c.documentoIdentidad().equals(a.getDocumentoIdentidad())) {
                    throw new ValidacionException("Ya existe un usuario con ese documento de identidad.");
                }
            }
        } catch (SQLException ex) {
            throw new BLException("No se pudo validar el usuario.", ex);
        }
    }

    private CuentaEventia sincronizarYObtener(int idAsistente) throws BLException {
        try {
            cuentaDAO.sincronizarRoles(idAsistente);
        } catch (SQLException ex) {
            throw new BLException("El usuario se guardo, pero no se pudieron asignar sus roles.", ex);
        }
        return obtener(idAsistente);
    }

    /** Convierte el nombre de la categoria (texto) al enum del modelo. */
    public static CategoriaUsuario categoria(String nombre) throws ValidacionException {
        try {
            return CategoriaUsuario.valueOf(nombre);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new ValidacionException("Categoria de usuario invalida: " + nombre);
        }
    }
}