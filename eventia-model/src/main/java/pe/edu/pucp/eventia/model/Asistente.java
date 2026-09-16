package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;

import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoEstadoInscripcion;
import pe.edu.pucp.eventia.model.enums.TipoUsuario;

import java.util.ArrayList;
import java.util.Date;

public class Asistente {
    private String documentoIdentidad;
    private String codigoPUCP;
    private String nombres;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String correoElectronico;
    private TipoEstado esActivo;
    private TipoUsuario tipoUsuario;
    private Usuario cuentaLogin;
    private ArrayList<Inscripcion> listaInscripciones;

    public Asistente(String documentoIdentidad, String codigoPUCP, String nombres,String apellidoPaterno,String apellidoMaterno,
                   String correoElectronico,TipoEstado esActivo, TipoUsuario tipoUsuario){
        this.documentoIdentidad=documentoIdentidad;
        this.codigoPUCP = codigoPUCP;
        this.nombres=nombres;
        this.apellidoPaterno=apellidoPaterno;
        this.apellidoMaterno=apellidoMaterno;
        this.correoElectronico=correoElectronico;
        this.esActivo=esActivo;
        this.tipoUsuario = tipoUsuario;
        this.listaInscripciones=new ArrayList<>();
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

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public Asistente setTipoUsuario(TipoUsuario tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
        return this;
    }

    public Usuario getCuentaLogin() {
        return cuentaLogin;
    }

    public Asistente setCuentaLogin(Usuario cuentaLogin) {
        this.cuentaLogin = cuentaLogin;
        return this;
    }

    public ArrayList<Inscripcion> getListaInscripciones() {
        return listaInscripciones;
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
            return false; // no se puede inscribir a un evento no aprobado
        }
        if (yaInscritoEn(evento)) {
            return false;
        }
        Inscripcion nuevaInscripcion = new Inscripcion(new Date(), this,evento);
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
        Inscripcion inscripcion = buscarInscripcionPor(evento);
        if (inscripcion == null) {
            return false; // no estaba inscrito, nada que cancelar
        }
        inscripcion.setEstadoInscripcion(TipoEstadoInscripcion.CANCELADA);
        return true;
    }


}

