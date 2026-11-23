package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.autenticacion.AutenticadorExternoBL;
import pe.edu.pucp.eventia.bl.autenticacion.AutenticadorExternoBL.CuentaExterna;
import pe.edu.pucp.eventia.bl.autenticacion.GestorSesiones;
import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoAutenticadoException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.impl.autenticacion.AutenticadorPUCPApiBLImpl;
import pe.edu.pucp.eventia.bl.usuario.AsistenteBL;
import pe.edu.pucp.eventia.bl.usuario.CuentaBL;
import pe.edu.pucp.eventia.dao.impl.usuario.CuentaDAOImpl;
import pe.edu.pucp.eventia.dao.usuario.CuentaDAO;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoCuenta;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.sql.SQLException;
import java.util.List;
import java.util.OptionalInt;
import java.util.Locale;
import java.util.regex.Pattern;

public class CuentaBLImpl implements CuentaBL {

    private static final Pattern CODIGO_PUCP = Pattern.compile("^(\\d{8}|ORG\\d{5})$");
    private static final Pattern CORREO_PUCP = Pattern.compile("^[a-z0-9._%+\\-]+@pucp\\.edu\\.pe$");
    private static final String DOMINIO_PUCP = "@pucp.edu.pe";

    private final CuentaDAO cuentaDAO = new CuentaDAOImpl();
    private final AsistenteBL asistenteBL = new AsistenteBLImpl();
    private final AutenticadorExternoBL autenticador;

    public CuentaBLImpl() {
        this(new AutenticadorPUCPApiBLImpl());
    }

    public CuentaBLImpl(AutenticadorExternoBL autenticador) {
        this.autenticador = autenticador;
    }

    @Override
    public SesionIniciada iniciarSesion(String identificador, String contrasena) throws BLException {
        CuentaExterna externa = autenticador.autenticar(identificador, contrasena);
        try {
            CuentaEventia cuenta = sincronizarCuenta(externa);
            if (!cuenta.estaActiva()) {
                throw new AccesoDenegadoException("La cuenta esta desactivada. Comuniquese con el administrador.");
            }
            cuentaDAO.registrarAcceso(cuenta.idAsistente());
            return new SesionIniciada(cuenta, GestorSesiones.crear(cuenta.idAsistente()));
        } catch (SQLException ex) {
            throw new BLException("No se pudo iniciar sesion. Intente nuevamente.", ex);
        }
    }

    private CuentaEventia sincronizarCuenta(CuentaExterna externa) throws SQLException, BLException {
        CuentaEventia cuenta = cuentaDAO.buscarPorIdentificador(externa.codigo());
        if (cuenta == null) {
            cuenta = cuentaDAO.buscarPorIdentificador(externa.correo());
        }
        String rolExterno = rolExternoConocido(externa.categoria());

        if (cuenta == null) {
            Asistente nuevo = new Asistente();
            nuevo.setDocumentoIdentidad(externa.codigo());
            nuevo.setCodigoPUCP(externa.codigo());
            nuevo.setNombres(externa.nombres());
            nuevo.setApellidoPaterno(externa.apellidoPaterno());
            nuevo.setApellidoMaterno(externa.apellidoMaterno().isEmpty() ? null : externa.apellidoMaterno());
            nuevo.setCorreoElectronico(externa.correo());
            nuevo.setCategoriaUsuario(categoriaDesdeRolExterno(rolExterno));
            nuevo.setEsActivo(TipoEstado.ACTIVO);
            Asistente creado = asistenteBL.crear(nuevo);
            cuentaDAO.sincronizarRoles(creado.getIdAsistente());
            if (rolExterno != null) {
                cuentaDAO.actualizarRolExterno(creado.getIdAsistente(), rolExterno);
            }
            return cuentaDAO.buscarPorId(creado.getIdAsistente());
        }
        if (rolExterno != null && !rolExterno.equals(cuenta.rolExterno())) {
            cuentaDAO.actualizarRolExterno(cuenta.idAsistente(), rolExterno);
            return cuentaDAO.buscarPorId(cuenta.idAsistente());
        }
        return cuenta;
    }

    private static String rolExternoConocido(String categoriaApi) {
        return switch (categoriaApi == null ? "" : categoriaApi) {
            case "ASISTENTE", "ORGANIZADOR", "AUTORIDAD", "ADMINISTRADOR" -> categoriaApi;
            default -> null;
        };
    }

    private static CategoriaUsuario categoriaDesdeRolExterno(String rolExterno) {
        if (rolExterno == null) {
            return CategoriaUsuario.ESTUDIANTE;
        }
        return switch (rolExterno) {
            case "ORGANIZADOR" -> CategoriaUsuario.CARGOS_ACADEMICOS;
            case "AUTORIDAD" -> CategoriaUsuario.AUTORIDADES_UNIDAD_ACADEMICA;
            case "ADMINISTRADOR" -> CategoriaUsuario.CARGOS_ADMINISTRATIVOS;
            default -> CategoriaUsuario.ESTUDIANTE;
        };
    }

    @Override
    public CuentaEventia autenticarToken(String token) throws BLException {
        OptionalInt id = GestorSesiones.validar(token);
        if (id.isEmpty()) {
            throw new NoAutenticadoException("Su sesion no es valida o expiro. Inicie sesion nuevamente.");
        }
        CuentaEventia cuenta;
        try {
            cuenta = cuentaDAO.buscarPorId(id.getAsInt());
        } catch (SQLException ex) {
            throw new BLException("No se pudo verificar la sesion.", ex);
        }
        if (cuenta == null || !cuenta.estaActiva()) {
            GestorSesiones.cerrar(token);
            throw new NoAutenticadoException("Su sesion no es valida o expiro. Inicie sesion nuevamente.");
        }
        return cuenta;
    }

    @Override
    public void cerrarSesion(String token) {
        GestorSesiones.cerrar(token);
    }

    @Override
    public List<CuentaEventia> listar(String texto, String rol) throws BLException {
        try {
            String filtro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
            return cuentaDAO.listar().stream()
                    .filter(c -> filtro.isEmpty()
                            || c.nombreCompleto().toLowerCase(Locale.ROOT).contains(filtro)
                            || c.codigoPUCP().toLowerCase(Locale.ROOT).contains(filtro)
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
        asistente.setIdAsistente(0);
        asistente.setEsActivo(TipoEstado.ACTIVO);
        Asistente creado = asistenteBL.crear(asistente);
        return sincronizarYObtener(creado.getIdAsistente());
    }

    @Override
    public CuentaEventia actualizar(Asistente asistente, int idActor) throws BLException {
        CuentaEventia actual = obtener(asistente.getIdAsistente());
        if (asistente.getIdAsistente() == idActor && asistente.getCategoriaUsuario() != null
                && !asistente.getCategoriaUsuario().name().equals(actual.categoria())) {
            throw new AccesoDenegadoException("No puede cambiar su propia categoria. Pidalo a otro administrador.");
        }
        validar(asistente, asistente.getIdAsistente());
        asistente.setEsActivo(asistenteBL.obtenerPorId(asistente.getIdAsistente()).getEsActivo());
        asistenteBL.modificar(asistente);
        return sincronizarYObtener(asistente.getIdAsistente());
    }

    @Override
    public CuentaEventia asignarDireccion(int idAsistente, int idDireccion) throws BLException {
        CuentaEventia actual = obtener(idAsistente);
        if (!actual.tieneRolAutoridad()) {
            throw new ValidacionException("Solo una Autoridad puede pertenecer a una direccion.");
        }
        try {
            cuentaDAO.sincronizarRoles(idAsistente);
            cuentaDAO.asignarAutoridadDireccion(idDireccion, idAsistente);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new ValidacionException(ex.getMessage());
            }
            throw new BLException("No se pudo asignar la direccion.", ex);
        }
        return obtener(idAsistente);
    }

    @Override
    public CuentaEventia cambiarEstado(int idAsistente, boolean activo, int idActor) throws BLException {
        CuentaEventia actual = obtener(idAsistente);
        if (actual.estaActiva() == activo) {
            return actual;
        }
        if (!activo && idAsistente == idActor) {
            throw new ValidacionException("No puede desactivar su propia cuenta.");
        }
        if (!activo && actual.administraOficina()) {
            throw new ValidacionException("No se puede desactivar a " + actual.nombreCompleto()
                    + ": administra la oficina " + actual.oficina() + ". Asigne otro administrador primero.");
        }
        Asistente asistente = asistenteBL.obtenerPorId(idAsistente);
        asistente.setEsActivo(activo ? TipoEstado.ACTIVO : TipoEstado.INACTIVO);
        asistenteBL.modificar(asistente);
        if (!activo) {
            GestorSesiones.cerrarTodasDe(idAsistente);
        }
        return obtener(idAsistente);
    }

    private void validar(Asistente a, int idPropio) throws BLException {
        if (a.getCodigoPUCP() == null || !CODIGO_PUCP.matcher(a.getCodigoPUCP().trim()).matches()) {
            throw new ValidacionException("El codigo PUCP debe tener 8 digitos (u ORG + 5 digitos para organizaciones).");
        }
        if (a.getCorreoElectronico() == null
                || !CORREO_PUCP.matcher(a.getCorreoElectronico().trim().toLowerCase(Locale.ROOT)).matches()) {
            throw new ValidacionException("El correo debe ser institucional (usuario" + DOMINIO_PUCP + ").");
        }
        boolean organizacion = a.getCodigoPUCP().trim().startsWith("ORG");
        if (a.getTipoCuenta() != null && (a.getTipoCuenta() == TipoCuenta.ORGANIZACION_ESTUDIANTIL) != organizacion) {
            throw new ValidacionException(organizacion
                    ? "Un codigo ORG##### corresponde a una organizacion estudiantil."
                    : "Una organizacion estudiantil debe tener un codigo ORG##### (y una persona, uno de 8 digitos).");
        }
        if (organizacion && a.getTipoCuenta() == null) {
            a.setTipoCuenta(TipoCuenta.ORGANIZACION_ESTUDIANTIL);
        }
        if (a.getNombres() == null || a.getNombres().isBlank()
                || (!organizacion && (a.getApellidoPaterno() == null || a.getApellidoPaterno().isBlank()))) {
            throw new ValidacionException(organizacion
                    ? "El nombre de la organizacion es obligatorio."
                    : "Los nombres y el apellido paterno son obligatorios.");
        }
        if (a.getApellidoPaterno() == null) {
            a.setApellidoPaterno("");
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
    }

    private CuentaEventia sincronizarYObtener(int idAsistente) throws BLException {
        try {
            cuentaDAO.sincronizarRoles(idAsistente);
        } catch (SQLException ex) {
            throw new BLException("El usuario se guardo, pero no se pudieron asignar sus roles.", ex);
        }
        return obtener(idAsistente);
    }

    public static CategoriaUsuario categoria(String nombre) throws ValidacionException {
        try {
            return CategoriaUsuario.valueOf(nombre);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new ValidacionException("Categoria de usuario invalida: " + nombre);
        }
    }
}
