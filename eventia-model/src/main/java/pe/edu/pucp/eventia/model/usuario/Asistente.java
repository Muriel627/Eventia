package pe.edu.pucp.eventia.model.usuario;

import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoCuenta;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoInscripcion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;

public class Asistente {
    private int idAsistente;
    private String documentoIdentidad;
    private String codigoPUCP;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correoElectronico;
    private TipoEstado esActivo;
    private CategoriaUsuario categoriaUsuario;
    private TipoCuenta tipoCuenta;   // null = sin especificar (al guardar se conserva el valor actual o PERSONA)
    private Boolean femenino;        // null = sin especificar (al guardar se conserva el valor actual o false)
    private ArrayList<Inscripcion> listaInscripciones;

    public Asistente(){
        this.listaInscripciones=new ArrayList<>();
    }

    public Asistente(int idAsistente,String documentoIdentidad, String codigoPUCP, String nombres, String apellidoPaterno,
                     String apellidoMaterno, String correoElectronico, TipoEstado esActivo,
                     CategoriaUsuario categoriaUsuario) {
        this.idAsistente=idAsistente;
        this.documentoIdentidad = documentoIdentidad;
        this.codigoPUCP = codigoPUCP;
        this.nombres = nombres;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.correoElectronico = correoElectronico;
        this.esActivo = esActivo;
        this.categoriaUsuario = categoriaUsuario;
        this.listaInscripciones = new ArrayList<>();
    }

    public Asistente(int idAsistente, String documentoIdentidad, String codigoPUCP, String nombres,
                     String apellidoPaterno, String apellidoMaterno, String correoElectronico, TipoEstado esActivo,
                     CategoriaUsuario categoriaUsuario, TipoCuenta tipoCuenta, boolean femenino) {
        this(idAsistente, documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno,
                correoElectronico, esActivo, categoriaUsuario);
        this.tipoCuenta = tipoCuenta;
        this.femenino = femenino;
    }

    /**
     * Constructor "shell": crea un Asistente solo con su ID.
     * Usado por DAOs de otras entidades (ej. InscripcionDAOImpl) para
     * reconstruir referencias sin necesitar el AsistenteDAO completo.
     * La capa BL debe rehidratar el objeto completo cuando se requiera.
     */
    public Asistente(int idAsistente) {
        this.idAsistente = idAsistente;
        this.listaInscripciones = new ArrayList<>();
    }

    public int getIdAsistente() {
        return idAsistente;
    }

    public Asistente setIdAsistente(int idAsistente) {
        this.idAsistente = idAsistente;
        return this;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public Asistente setDocumentoIdentidad(String documentoIdentidad) {
        this.documentoIdentidad = documentoIdentidad;
        return this;
    }

    public String getCodigoPUCP() {
        return codigoPUCP;
    }

    public Asistente setCodigoPUCP(String codigoPUCP) {
        this.codigoPUCP = codigoPUCP;
        return this;
    }

    public String getNombres() {
        return nombres;
    }

    public Asistente setNombres(String nombres) {
        this.nombres = nombres;
        return this;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public Asistente setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
        return this;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public Asistente setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
        return this;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public Asistente setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
        return this;
    }

    public TipoEstado getEsActivo() {
        return esActivo;
    }

    public Asistente setEsActivo(TipoEstado esActivo) {
        this.esActivo = esActivo;
        return this;
    }

    public CategoriaUsuario getCategoriaUsuario() {
        return categoriaUsuario;
    }

    public Asistente setCategoriaUsuario(CategoriaUsuario categoriaUsuario) {
        this.categoriaUsuario = categoriaUsuario;
        return this;
    }

    /** Tipo de cuenta; null si no se especifico (el procedimiento conserva el actual o usa PERSONA). */
    public TipoCuenta getTipoCuenta() {
        return tipoCuenta;
    }

    public Asistente setTipoCuenta(TipoCuenta tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
        return this;
    }

    public boolean esOrganizacion() {
        return tipoCuenta == TipoCuenta.ORGANIZACION_ESTUDIANTIL;
    }

    /** true solo si es femenino (solo cambia el saludo "Bienvenida"). */
    public boolean isFemenino() {
        return Boolean.TRUE.equals(femenino);
    }

    /** Valor tal como se guardara: null = sin especificar. */
    public Boolean getFemenino() {
        return femenino;
    }

    public Asistente setFemenino(Boolean femenino) {
        this.femenino = femenino;
        return this;
    }

    public ArrayList<Inscripcion> getListaInscripciones() {
        return new ArrayList<>(listaInscripciones);
    }

    private boolean yaInscritoEn(Evento evento) {
        return buscarInscripcionPor(evento) != null;
    }

    private Inscripcion buscarInscripcionPor(Evento evento) {
        for (Inscripcion i : listaInscripciones) {
            if (i.getEvento() != null
                    && i.getEvento().equals(evento)
                    && i.getEstadoInscripcion() != TipoEstadoInscripcion.CANCELADA) {
                return i;
            }
        }
        return null;
    }

    public boolean inscribirseAEvento(Evento evento) {
        if (evento == null || evento.getTipoEstadoEvento() != TipoEstadoEvento.APROBADO) {
            return false;
        }
        if (yaInscritoEn(evento)) {
            return false;
        }
        Inscripcion nuevaInscripcion = new Inscripcion(new Date(), this, evento);
        boolean registrado = evento.addInscripcion(nuevaInscripcion);
        if (registrado) {
            this.listaInscripciones.add(nuevaInscripcion);
        }
        return registrado;
    }

    public boolean cancelarInscripcion(Evento evento) {
        if (evento == null) {
            return false;
        }

        // 1. REGLA DE NEGOCIO (LOCK): Límite de 24 horas
        LocalDateTime fechaHoraEvento = LocalDateTime.of(evento.getFecha(), evento.getHoraInicio());
        LocalDateTime limiteCancelacion = fechaHoraEvento.minusHours(24);

        // Si el momento actual ya pasó el límite de cancelación
        if (LocalDateTime.now().isAfter(limiteCancelacion)) {
            return false; // Bloquea la cancelación
        }

        // 2. Flujo normal
        Inscripcion inscripcion = buscarInscripcionPor(evento);
        if (inscripcion == null) {
            return false;
        }
        inscripcion.setEstadoInscripcion(TipoEstadoInscripcion.CANCELADA);
        return true;
    }

    public void darDeBaja() {
        this.setEsActivo(TipoEstado.INACTIVO);
    }
}
