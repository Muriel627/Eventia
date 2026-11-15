package pe.edu.pucp.eventia.bl.impl.usuario;

import pe.edu.pucp.eventia.bl.autenticacion.AutenticadorPUCPBL;
import pe.edu.pucp.eventia.bl.impl.autenticacion.AutenticadorPUCPSimuladoBLImpl;
import pe.edu.pucp.eventia.bl.usuario.UsuarioBL;
import pe.edu.pucp.eventia.dao.usuario.UsuarioDAO;
import pe.edu.pucp.eventia.dao.impl.usuario.UsuarioDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

public class UsuarioBLImpl implements UsuarioBL {

    /** RNF-07: la sesion se cierra tras 15 minutos sin actividad. */
    public static final int MINUTOS_INACTIVIDAD = 15;

    private final UsuarioDAO usuarioDAO;
    private final AutenticadorPUCPBL autenticador;

    /** Usa el login simulado. Para la API real: new UsuarioBLImpl(new AutenticadorPUCPBLImpl()). */
    public UsuarioBLImpl() {
        this(new AutenticadorPUCPSimuladoBLImpl());
    }

    public UsuarioBLImpl(AutenticadorPUCPBL autenticador) {
        this.usuarioDAO = new UsuarioDAOImpl();
        this.autenticador = autenticador;
    }

    // ------------------------------------------------------------------
    // Cuentas
    // ------------------------------------------------------------------
    @Override
    public Usuario save(Usuario usuario) {
        if (usuario == null || usuario.getAsistente() == null || usuario.getAsistente().getIdAsistente() <= 0) {
            throw new IllegalArgumentException("El usuario debe estar asociado a un asistente registrado.");
        }
        Usuario insertado = usuarioDAO.save(usuario);
        if (insertado == null) {
            throw new IllegalStateException("No se pudo crear la cuenta: verifique que el asistente "
                    + usuario.getAsistente().getIdAsistente() + " exista y no tenga ya una cuenta.");
        }
        return insertado;
    }

    @Override
    public boolean remove(Integer idUsuario) {
        validarId(idUsuario);
        if (usuarioDAO.load(idUsuario) == null) {
            throw new IllegalArgumentException("No existe el usuario con ID " + idUsuario + ".");
        }
        return usuarioDAO.remove(idUsuario);
    }

    @Override
    public Usuario load(Integer idUsuario) {
        validarId(idUsuario);
        return usuarioDAO.load(idUsuario);
    }

    @Override
    public List<Usuario> listAll() {
        return usuarioDAO.listAll();
    }

    // ------------------------------------------------------------------
    // Sesiones
    // ------------------------------------------------------------------
    @Override
    public Usuario iniciarSesion(String usuarioPUCP, String contrasena) {
        // 1. La PUCP valida la clave. Si es incorrecta lanza IllegalArgumentException.
        AutenticadorPUCPBL.Resultado pucp = autenticador.autenticar(usuarioPUCP, contrasena);
        String correo = pucp.correo().trim().toLowerCase();

        // 2. Buscamos al usuario; si es su primer ingreso le creamos la cuenta
        Usuario usuario = usuarioDAO.obtenerPorCorreo(correo);
        if (usuario == null) {
            if (usuarioDAO.registrarPorCorreo(correo) <= 0) {
                throw new IllegalArgumentException("El correo " + correo
                        + " no esta registrado como asistente en Eventia. Comuniquese con el administrador.");
            }
            usuario = usuarioDAO.obtenerPorCorreo(correo);
        }
        if (usuario.getAsistente().getEsActivo() != TipoEstado.ACTIVO) {
            throw new IllegalArgumentException("La cuenta esta inactiva. Comuniquese con el administrador.");
        }

        // 3. Guardamos SOLO el hash del token. Vence a los 15 min sin actividad
        //    o cuando vence el token de la PUCP, lo que ocurra primero.
        LocalDateTime expira = calcularExpiracion(pucp.expiracion());
        if (!usuarioDAO.actualizarSesion(usuario.getIdUsuario(), hashear(pucp.token()), expira)) {
            throw new IllegalStateException("No se pudo iniciar la sesion.");
        }

        // 4. Al cliente se le devuelve el token original (no el hash)
        usuario.actualizarSesion(pucp.token(), expira);
        return usuario;
    }

    @Override
    public Usuario validarSesion(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String hash = hashear(token);
        Usuario usuario = usuarioDAO.obtenerPorTokenHash(hash);
        if (usuario == null) {
            return null;
        }
        if (usuario.sesionExpirada()) {
            usuarioDAO.cerrarSesion(usuario.getIdUsuario());
            return null;
        }
        // Hubo actividad: se renuevan los 15 minutos
        LocalDateTime expira = LocalDateTime.now().plusMinutes(MINUTOS_INACTIVIDAD);
        usuarioDAO.actualizarSesion(usuario.getIdUsuario(), hash, expira);
        usuario.actualizarSesion(token, expira);
        return usuario;
    }

    @Override
    public void cerrarSesion(Integer idUsuario) {
        validarId(idUsuario);
        usuarioDAO.cerrarSesion(idUsuario);
    }

    // ------------------------------------------------------------------
    // Apoyo
    // ------------------------------------------------------------------
    private LocalDateTime calcularExpiracion(LocalDateTime expiracionPUCP) {
        LocalDateTime porInactividad = LocalDateTime.now().plusMinutes(MINUTOS_INACTIVIDAD);
        if (expiracionPUCP != null && expiracionPUCP.isBefore(porInactividad)) {
            return expiracionPUCP;
        }
        return porInactividad;
    }

    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser un numero mayor a 0.");
        }
    }

    /** SHA-256 en hexadecimal (64 caracteres). Asi en la BD nunca queda el token real. */
    private String hashear(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible en esta JVM.", ex);
        }
    }
}