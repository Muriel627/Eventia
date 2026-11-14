package pe.edu.pucp.eventia.bl.impl.evento;

import pe.edu.pucp.eventia.bl.error.AccesoDenegadoException;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.bl.evento.AsistenciaBL;
import pe.edu.pucp.eventia.dao.evento.AsistenciaDAO;
import pe.edu.pucp.eventia.dao.impl.evento.AsistenciaDAOImpl;
import pe.edu.pucp.eventia.model.evento.DatosAsistencia;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AsistenciaBLImpl implements AsistenciaBL {

    private static final Pattern FORMATO = Pattern.compile("^(\\d{1,9})-([0-9A-Fa-f]{10})$");
    private static final Set<String> VIGENTES = Set.of("PENDIENTE", "CONFIRMADA", "REPROGRAMADA");
    /** Desde cuanto antes del inicio se puede registrar la llegada. */
    private static final long MINUTOS_ANTES = 60;

    private final AsistenciaDAO dao;

    public AsistenciaBLImpl() {
        this(new AsistenciaDAOImpl());
    }

    public AsistenciaBLImpl(AsistenciaDAO dao) {
        this.dao = dao;
    }

    @Override
    public String codigoDe(int idInscripcion, CuentaEventia titular) throws BLException {
        DatosAsistencia datos = obtener(idInscripcion);
        if (datos.idAsistente() != titular.idAsistente()) {
            throw new AccesoDenegadoException("Esta inscripción no es tuya.");
        }
        if (!VIGENTES.contains(datos.estadoInscripcion())) {
            throw new ValidacionException("Tu inscripción no está vigente: no tiene código de asistencia.");
        }
        return idInscripcion + "-" + firma(datos);
    }

    @Override
    public DatosAsistencia verificar(String codigo) throws BLException {
        Matcher m = FORMATO.matcher(codigo == null ? "" : codigo.trim());
        if (!m.matches()) {
            throw new ValidacionException("El código de asistencia no es válido.");
        }
        DatosAsistencia datos = obtener(Integer.parseInt(m.group(1)));
        // Comparacion de tiempo constante: no se filtra cuanto del codigo acerto.
        boolean valido = MessageDigest.isEqual(
                firma(datos).getBytes(StandardCharsets.UTF_8),
                m.group(2).toUpperCase().getBytes(StandardCharsets.UTF_8));
        if (!valido) {
            throw new ValidacionException("El código de asistencia no es válido.");
        }
        return datos;
    }

    @Override
    public ResultadoAsistencia registrar(String codigo, CuentaEventia organizador) throws BLException {
        DatosAsistencia datos = verificar(codigo);

        if (datos.idOrganizador() != organizador.idAsistente()) {
            throw new AccesoDenegadoException("Solo el organizador de «" + datos.evento() + "» registra su asistencia.");
        }
        if (!VIGENTES.contains(datos.estadoInscripcion())) {
            throw new ValidacionException(datos.asistente() + " no tiene una inscripción vigente en este evento.");
        }
        LocalDateTime inicio = datos.fecha().atTime(datos.horaInicio());
        LocalDateTime fin = datos.fecha().atTime(datos.horaFin());
        LocalDateTime ahora = LocalDateTime.now();
        if (ahora.isBefore(inicio.minusMinutes(MINUTOS_ANTES)) || ahora.isAfter(fin)) {
            throw new ValidacionException("La asistencia se registra desde " + MINUTOS_ANTES
                    + " minutos antes del inicio hasta el fin del evento.");
        }
        if (datos.asistio()) {
            return new ResultadoAsistencia(datos.asistente(), datos.evento(), true);
        }
        try {
            dao.marcar(datos.idInscripcion());
        } catch (SQLException ex) {
            throw new BLException("No se pudo registrar la asistencia.", ex);
        }
        return new ResultadoAsistencia(datos.asistente(), datos.evento(), false);
    }

    // ------------------------------------------------------------------

    private DatosAsistencia obtener(int idInscripcion) throws BLException {
        try {
            DatosAsistencia datos = dao.obtener(idInscripcion);
            if (datos == null) {
                throw new NoEncontradoException("No existe la inscripción indicada en el código.");
            }
            return datos;
        } catch (SQLException ex) {
            throw new BLException("No se pudo consultar la inscripción.", ex);
        }
    }

    /**
     * Firma del codigo: HMAC-SHA256 de la inscripcion, el evento y la persona. Cambia si cualquiera de ellos cambia,
     * asi que un codigo no sirve para otra inscripcion. El secreto se puede fijar con EVENTIA_QR_SECRET.
     */
    private static String firma(DatosAsistencia d) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String texto = d.idInscripcion() + "|" + d.idEvento() + "|" + d.idAsistente();
            byte[] hash = mac.doFinal(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().withUpperCase().formatHex(hash).substring(0, 10);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("HmacSHA256 no disponible", ex);
        }
    }

    private static String secreto() {
        String s = System.getenv("EVENTIA_QR_SECRET");
        if (s == null || s.isBlank()) {
            s = System.getProperty("eventia.qr.secreto");
        }
        return (s == null || s.isBlank()) ? "eventia-asistencia-qr-v1" : s;
    }
}
