package pe.edu.pucp.eventia.bl.impl.acta;

import pe.edu.pucp.eventia.bl.acta.GestionActaBL;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.error.NoEncontradoException;
import pe.edu.pucp.eventia.bl.error.ValidacionException;
import pe.edu.pucp.eventia.dao.acta.GestionActaDAO;
import pe.edu.pucp.eventia.dao.impl.acta.GestionActaDAOImpl;
import pe.edu.pucp.eventia.dao.impl.notificacion.BandejaNotificacionDAOImpl;
import pe.edu.pucp.eventia.dao.impl.usuario.CuentaDAOImpl;
import pe.edu.pucp.eventia.dao.notificacion.BandejaNotificacionDAO;
import pe.edu.pucp.eventia.dao.usuario.CuentaDAO;
import pe.edu.pucp.eventia.model.acta.ActaResumen;
import pe.edu.pucp.eventia.model.acta.EventoParaActa;
import pe.edu.pucp.eventia.model.acta.ItemActa;
import pe.edu.pucp.eventia.model.acta.NuevaActa;
import pe.edu.pucp.eventia.model.usuario.CuentaEventia;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GestionActaBLImpl implements GestionActaBL {

    private static final Logger LOG = Logger.getLogger(GestionActaBLImpl.class.getName());
    private static final Set<String> ESTADOS_ESPACIO = Set.of("BUENO", "REGULAR", "MALO");
    private static final Set<String> ESTADOS_ITEM = Set.of("DISPONIBLE", "DANIADO", "EN_MANTENIMIENTO", "FALTANTE");

    private final GestionActaDAO actaDAO = new GestionActaDAOImpl();
    private final CuentaDAO cuentaDAO = new CuentaDAOImpl();
    private final BandejaNotificacionDAO notificacionDAO = new BandejaNotificacionDAOImpl();

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------
    @Override
    public List<EventoParaActa> listarEventosParaActa() throws BLException {
        try {
            return actaDAO.listarEventosParaActa();
        } catch (SQLException ex) {
            throw new BLException("No se pudo listar los eventos.", ex);
        }
    }

    @Override
    public EventoParaActa obtenerEventoParaActa(String idEvento) throws BLException {
        try {
            EventoParaActa evento = actaDAO.obtenerEventoParaActa(idEvento);
            if (evento == null) {
                throw new NoEncontradoException("No existe el evento " + idEvento + ".");
            }
            return evento;
        } catch (SQLException ex) {
            throw new BLException("No se pudo obtener el evento.", ex);
        }
    }

    @Override
    public List<ItemActa> inventarioDeEvento(String idEvento) throws BLException {
        obtenerEventoParaActa(idEvento);
        try {
            return actaDAO.listarInventarioDeEvento(idEvento);
        } catch (SQLException ex) {
            throw new BLException("No se pudo obtener el inventario del espacio.", ex);
        }
    }

    @Override
    public List<ActaResumen> listar() throws BLException {
        try {
            return actaDAO.listarActas();
        } catch (SQLException ex) {
            throw new BLException("No se pudo listar las actas.", ex);
        }
    }

    @Override
    public ActaResumen obtener(String idActa) throws BLException {
        try {
            ActaResumen acta = actaDAO.obtenerActa(idActa);
            if (acta == null) {
                throw new NoEncontradoException("No existe el acta " + idActa + ".");
            }
            return acta;
        } catch (SQLException ex) {
            throw new BLException("No se pudo obtener el acta.", ex);
        }
    }

    @Override
    public List<ActaResumen> listarPorEvento(String idEvento) throws BLException {
        if (idEvento == null || idEvento.isBlank()) {
            throw new ValidacionException("Indique el evento.");
        }
        obtenerEventoParaActa(idEvento);   // 404 si el evento no existe
        return listar().stream()
                .filter(a -> idEvento.equals(a.idEvento()))
                .toList();
    }

    @Override
    public List<ActaResumen> pendientesDeFirma(String identificadorOrganizador) throws BLException {
        CuentaEventia cuenta = cuenta(identificadorOrganizador);
        return listar().stream()
                .filter(a -> a.idOrganizador() == cuenta.idAsistente())
                .filter(a -> a.firmaAdministrador() != null && !a.firmadaPorOrganizador())
                .toList();
    }

    // ------------------------------------------------------------------
    // Registro (lo hace el administrador del espacio)
    // ------------------------------------------------------------------
    @Override
    public ActaResumen registrarRecepcion(NuevaActa datos, String identificadorAdministrador) throws BLException {
        EventoParaActa evento = validarComun(datos);
        CuentaEventia admin = validarAdministrador(identificadorAdministrador, evento);

        if (!("APROBADO".equals(evento.estado()) || "REPROGRAMADO".equals(evento.estado()))) {
            throw new ValidacionException("Solo se registra el acta de entrada de un evento aprobado.");
        }
        if (evento.tieneRecepcion()) {
            throw new ValidacionException("El evento ya tiene acta de entrada (" + evento.idActaRecepcion() + ").");
        }

        String idActa = "REC-" + evento.idEvento();
        guardar(idActa, "RECEPCION", datos, admin);

        avisar(evento.idOrganizador(), "Acta de entrada pendiente de tu firma",
                "El administrador del espacio generó el acta de entrada de " + evento.espacio() + " para "
                        + evento.nombre() + ". Revísala y fírmala digitalmente.",
                evento.idEvento(), "actas/ver/" + idActa);
        return obtener(idActa);
    }

    @Override
    public ActaResumen registrarSalida(NuevaActa datos, String identificadorAdministrador) throws BLException {
        EventoParaActa evento = validarComun(datos);
        CuentaEventia admin = validarAdministrador(identificadorAdministrador, evento);

        // Primero los datos del formulario, luego el estado del evento.
        if (datos.puntaje() < 0 || datos.puntaje() > 5) {
            throw new ValidacionException("El puntaje del organizador debe estar entre 0 y 5.");
        }
        if (datos.estadoEquipamientoFinal() == null || datos.estadoEquipamientoFinal().isBlank()) {
            throw new ValidacionException("Describa el estado final del equipamiento.");
        }
        if (datos.huboDanios() && (datos.detalleDanios() == null || datos.detalleDanios().isBlank())) {
            throw new ValidacionException("Si hubo danios, describa el detalle.");
        }

        if (!evento.tieneRecepcion()) {
            throw new ValidacionException("El evento no tiene acta de entrada: primero debe registrarse y firmarse.");
        }
        if (!evento.recepcionFirmadaOrganizador()) {
            throw new ValidacionException("El acta de entrada " + evento.idActaRecepcion()
                    + " aun no tiene la firma del organizador: no hay inventario inicial valido para comparar.");
        }
        if (evento.tieneSalida()) {
            throw new ValidacionException("El evento ya tiene acta de salida (" + evento.idActaSalida() + ").");
        }
        if (evento.fecha() != null && evento.fecha().isAfter(LocalDate.now())) {
            throw new ValidacionException("El evento todavia no se realiza: la salida se registra el dia del evento o despues.");
        }

        String idActa = "SAL-" + evento.idEvento();
        guardar(idActa, "SALIDA", datos, admin);

        avisar(evento.idOrganizador(), "Acta de salida pendiente de tu firma",
                "El administrador registró la devolución de " + evento.espacio() + " (" + evento.nombre()
                        + ") con el conteo del inventario y tu puntaje. Revísala y fírmala digitalmente.",
                evento.idEvento(), "actas/ver/" + idActa);
        return obtener(idActa);
    }

    // ------------------------------------------------------------------
    // Firma del organizador (o de la Autoridad que organiza el evento)
    // ------------------------------------------------------------------
    @Override
    public ActaResumen firmarComoOrganizador(String idActa, String identificadorOrganizador, String observacion,
                                             String codigoConfirmacion) throws BLException {
        ActaResumen acta = obtener(idActa);
        CuentaEventia cuenta = cuenta(identificadorOrganizador);

        if (cuenta.idAsistente() != acta.idOrganizador()) {
            throw new ValidacionException("Solo " + acta.organizador() + " puede firmar esta acta como organizador.");
        }
        // Con codigo PUCP, quien firma debe escribir su propio codigo (no solo marcar una casilla).
        if (!cuenta.esOrganizacion()
                && (codigoConfirmacion == null
                    || !codigoConfirmacion.trim().equalsIgnoreCase(String.valueOf(cuenta.codigoPUCP())))) {
            throw new ValidacionException("El código PUCP no coincide con el de tu cuenta.");
        }
        if (acta.firmaAdministrador() == null) {
            throw new ValidacionException("El administrador del espacio debe firmar primero.");
        }
        if (acta.firmadaPorOrganizador()) {
            throw new ValidacionException("Ya firmaste esta acta.");
        }

        // Una Autoridad firma como responsable de su unidad (ej. Facultad de Derecho).
        String cargo = "Autoridad".equals(cuenta.rolMasAlto())
                ? "Autoridad responsable (" + acta.organizador() + ")"
                : "Organizador responsable";
        String nombre = cuenta.esOrganizacion() ? cuenta.nombres() : cuenta.nombreCompleto();

        try {
            actaDAO.firmar(idActa, "ORGANIZADOR", cuenta.idAsistente(), nombre, cargo,
                    codigoVerificacion(idActa, nombre, cargo), observacion);
        } catch (SQLException ex) {
            throw traducir(ex, "No se pudo registrar la firma.");
        }

        if (acta.idAdministradorFirmante() != null) {
            String detalle = observacion == null || observacion.isBlank()
                    ? " en conformidad."
                    : " con esta observación: " + observacion.trim();
            avisar(acta.idAdministradorFirmante(), "Acta firmada por el organizador",
                    acta.organizador() + " firmó el acta " + idActa + detalle,
                    acta.idEvento(), "actas/ver/" + idActa);
        }
        return obtener(idActa);
    }

    // ------------------------------------------------------------------
    // Reglas comunes
    // ------------------------------------------------------------------
    private EventoParaActa validarComun(NuevaActa datos) throws BLException {
        if (datos == null || datos.idEvento() == null || datos.idEvento().isBlank()) {
            throw new ValidacionException("Indique el evento del acta.");
        }
        if (datos.estadoEspacio() == null || !ESTADOS_ESPACIO.contains(datos.estadoEspacio())) {
            throw new ValidacionException("El estado del espacio debe ser BUENO, REGULAR o MALO.");
        }
        if (datos.items() == null) {
            throw new ValidacionException("Envie el conteo del inventario (puede ser una lista vacia).");
        }
        Set<String> nombres = new HashSet<>();
        for (ItemActa item : datos.items()) {
            if (item.nombreArticulo() == null || item.nombreArticulo().isBlank()) {
                throw new ValidacionException("Cada articulo del conteo necesita un nombre.");
            }
            if (!nombres.add(item.nombreArticulo().trim().toLowerCase(Locale.ROOT))) {
                throw new ValidacionException("El articulo '" + item.nombreArticulo() + "' esta repetido en el conteo.");
            }
            if (item.cantidadEsperada() < 0 || item.cantidadVerificada() < 0) {
                throw new ValidacionException("Las cantidades del conteo no pueden ser negativas.");
            }
            if (item.estado() == null || !ESTADOS_ITEM.contains(item.estado())) {
                throw new ValidacionException("Estado invalido para '" + item.nombreArticulo() + "'.");
            }
        }
        return obtenerEventoParaActa(datos.idEvento());
    }

    /** Solo el administrador de la oficina duena del espacio registra sus actas. */
    private CuentaEventia validarAdministrador(String identificador, EventoParaActa evento) throws BLException {
        CuentaEventia admin = cuenta(identificador);
        if (!admin.administraOficina()) {
            throw new ValidacionException("Solo un administrador de espacios puede registrar actas.");
        }
        if (admin.idOficina() != evento.idOficina()) {
            throw new ValidacionException("Solo el administrador de la oficina a cargo de " + evento.espacio()
                    + " puede registrar sus actas.");
        }
        return admin;
    }

    private CuentaEventia cuenta(String identificador) throws BLException {
        if (identificador == null || identificador.isBlank()) {
            throw new ValidacionException("Indique el usuario que realiza la operacion.");
        }
        try {
            CuentaEventia c = cuentaDAO.buscarPorIdentificador(identificador);
            if (c == null || !c.estaActiva()) {
                throw new ValidacionException("El usuario " + identificador + " no existe o esta inactivo.");
            }
            return c;
        } catch (SQLException ex) {
            throw new BLException("No se pudo validar el usuario.", ex);
        }
    }

    private void guardar(String idActa, String tipo, NuevaActa datos, CuentaEventia admin) throws BLException {
        String nombre = admin.nombreCompleto();
        try {
            actaDAO.registrar(idActa, tipo, datos, admin.idAsistente(), nombre,
                    codigoVerificacion(idActa, nombre, "Administrador del espacio"));
        } catch (SQLException ex) {
            throw traducir(ex, "No se pudo registrar el acta.");
        }
    }

    /** Los SIGNAL de los procedimientos traen un mensaje pensado para el usuario. */
    private static BLException traducir(SQLException ex, String mensajeGeneral) {
        if ("45000".equals(ex.getSQLState())) {
            return new ValidacionException(ex.getMessage());
        }
        return new BLException(mensajeGeneral, ex);
    }

    /** Un aviso que no se pudo enviar no debe deshacer el acta: solo se registra en el log. */
    private void avisar(int idDestinatario, String asunto, String mensaje, String idEvento, String enlace) {
        try {
            notificacionDAO.notificar(idDestinatario, asunto, mensaje, idEvento, enlace, "bi-pen");
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "No se pudo enviar la notificacion: " + asunto, ex);
        }
    }

    /**
     * Codigo de verificacion de la firma: SHA-256 del acta, el firmante, el
     * cargo y el instante. Si cambia cualquiera de ellos, cambia el codigo.
     */
    static String codigoVerificacion(String idActa, String firmante, String cargo) {
        try {
            String texto = idActa + "|" + firmante + "|" + cargo + "|" + LocalDateTime.now();
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().withUpperCase().formatHex(hash).substring(0, 12);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible", ex);
        }
    }
}
