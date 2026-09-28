package pe.edu.pucp.eventia.bl.impl;

import pe.edu.pucp.eventia.bl.UsuarioBL;
import pe.edu.pucp.eventia.dao.UsuarioDAO;
import pe.edu.pucp.eventia.dao.impl.UsuarioDAOImpl;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.usuario.Usuario;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

public class UsuarioBLImpl implements UsuarioBL {

    /** RNF-07: la sesion se cierra tras 15 minutos sin actividad. */
    public static final int MINUTOS_INACTIVIDAD = 15;
    private static final int MIN_LARGO_CONTRASENA = 8;
    private static final String PREFIJO_HASH = "sha256$";
    private static final String MENSAJE_LOGIN_INVALIDO = "Correo o contrasena incorrectos.";

    private final UsuarioDAO usuarioDAO;
    private final SecureRandom random = new SecureRandom();

    public UsuarioBLImpl() {
        this.usuarioDAO = new UsuarioDAOImpl();
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------
    @Override
    public Usuario save(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo.");
        }
        if (usuario.getAsistente() == null || usuario.getAsistente().getIdAsistente() <= 0) {
            throw new IllegalArgumentException("El usuario debe estar asociado a un asistente registrado.");
        }
        validarContrasenaSegura(usuario.getContrasena());
        usuario.setContrasena(hashear(usuario.getContrasena()));

        Usuario insertado = usuarioDAO.save(usuario);
        if (insertado == null) {
            throw new IllegalStateException("No se pudo registrar el usuario: verifique que el asistente "
                    + usuario.getAsistente().getIdAsistente() + " exista y no tenga ya una cuenta.");
        }
        return insertado;
    }

    @Override
    public Usuario update(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo.");
        }
        validarId(usuario.getIdUsuario());
        if (usuarioDAO.load(usuario.getIdUsuario()) == null) {
            throw new IllegalArgumentException("No existe el usuario con ID " + usuario.getIdUsuario() + ".");
        }
        validarContrasenaSegura(usuario.getContrasena());
        usuario.setContrasena(hashear(usuario.getContrasena()));

        Usuario modificado = usuarioDAO.update(usuario);
        if (modificado == null) {
            throw new IllegalStateException("No se pudo modificar el usuario en la base de datos.");
        }
        return modificado;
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
    public Usuario iniciarSesion(String correo, String contrasena) {
        if (correo == null || correo.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar correo y contrasena.");
        }
        Usuario usuario = usuarioDAO.obtenerPorCorreo(correo.trim().toLowerCase());
        // Mismo mensaje si no existe o si la clave falla: no revela que correos estan registrados
        if (usuario == null || !coincide(contrasena, usuario.getContrasena())) {
            throw new IllegalArgumentException(MENSAJE_LOGIN_INVALIDO);
        }
        if (usuario.getAsistente().getEsActivo() != TipoEstado.ACTIVO) {
            throw new IllegalArgumentException("La cuenta esta inactiva. Comuniquese con el administrador.");
        }

        String token = usuario.generarTokenSesion();
        LocalDateTime expira = LocalDateTime.now().plusMinutes(MINUTOS_INACTIVIDAD);
        if (!usuarioDAO.actualizarSesion(usuario.getIdUsuario(), token, expira)) {
            throw new IllegalStateException("No se pudo iniciar la sesion.");
        }
        return usuario.setTokenSesion(token).setFechaExpiracionSesion(expira);
    }

    @Override
    public Usuario validarSesion(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Usuario usuario = usuarioDAO.obtenerPorToken(token);
        if (usuario == null) {
            return null;
        }
        if (usuario.sesionExpirada()) {
            usuarioDAO.cerrarSesion(usuario.getIdUsuario());
            return null;
        }
        // Hubo actividad: se renuevan los 15 minutos
        LocalDateTime expira = LocalDateTime.now().plusMinutes(MINUTOS_INACTIVIDAD);
        usuarioDAO.actualizarSesion(usuario.getIdUsuario(), token, expira);
        return usuario.setFechaExpiracionSesion(expira);
    }

    @Override
    public void cerrarSesion(Integer idUsuario) {
        validarId(idUsuario);
        usuarioDAO.cerrarSesion(idUsuario);
    }

    @Override
    public void cambiarContrasena(Integer idUsuario, String contrasenaActual, String contrasenaNueva) {
        Usuario usuario = load(idUsuario);
        if (usuario == null) {
            throw new IllegalArgumentException("No existe el usuario con ID " + idUsuario + ".");
        }
        if (contrasenaActual == null || !coincide(contrasenaActual, usuario.getContrasena())) {
            throw new IllegalArgumentException("La contrasena actual no es correcta.");
        }
        if (contrasenaActual.equals(contrasenaNueva)) {
            throw new IllegalArgumentException("La nueva contrasena debe ser distinta de la actual.");
        }
        usuario.setContrasena(contrasenaNueva);
        update(usuario);
    }

    // ------------------------------------------------------------------
    // Validaciones y hash (RNF-04)
    // ------------------------------------------------------------------
    private void validarId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("El ID debe ser un numero mayor a 0.");
        }
    }

    private void validarContrasenaSegura(String contrasena) {
        if (contrasena == null || contrasena.length() < MIN_LARGO_CONTRASENA) {
            throw new IllegalArgumentException("La contrasena debe tener al menos " + MIN_LARGO_CONTRASENA + " caracteres.");
        }
        if (!contrasena.matches(".*[A-Za-z].*") || !contrasena.matches(".*[0-9].*")) {
            throw new IllegalArgumentException("La contrasena debe tener al menos una letra y un numero.");
        }
    }

    /** Formato guardado: sha256$<sal en Base64>$<hash en hexadecimal>. Cada usuario tiene su propia sal. */
    private String hashear(String contrasena) {
        byte[] sal = new byte[16];
        random.nextBytes(sal);
        return hashearConSal(contrasena, sal);
    }

    private String hashearConSal(String contrasena, byte[] sal) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(sal);
            byte[] hash = md.digest(contrasena.getBytes(StandardCharsets.UTF_8));
            return PREFIJO_HASH + Base64.getEncoder().encodeToString(sal) + "$" + HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible en esta JVM.", ex);
        }
    }

    private boolean coincide(String contrasenaIngresada, String hashGuardado) {
        if (hashGuardado == null || !hashGuardado.startsWith(PREFIJO_HASH)) {
            return false;
        }
        String[] partes = hashGuardado.split("\\$");
        if (partes.length != 3) {
            return false;
        }
        byte[] sal = Base64.getDecoder().decode(partes[1]);
        String calculado = hashearConSal(contrasenaIngresada, sal);
        return MessageDigest.isEqual(calculado.getBytes(StandardCharsets.UTF_8),
                hashGuardado.getBytes(StandardCharsets.UTF_8));
    }
}