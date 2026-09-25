package pe.edu.pucp.eventia.model.usuario;
import pe.edu.pucp.eventia.model.acta.ActaDeRecepcion;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.aprobacion.RegistroAprobacion;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.espacio.ItemInventario;
import pe.edu.pucp.eventia.model.espacio.Oficina;
import pe.edu.pucp.eventia.model.evento.Evento;

import java.util.ArrayList;

public class Administrador extends Asistente {
    private String cargo;
    private Oficina oficinaRelacionada;
    private ArrayList<RegistroAprobacion> listaSolcitudes;

    public Administrador(int idAsistente,String documentoIdentidad, String codigoPUCP, String nombres, String apellidoPaterno,
                         String apellidoMaterno, String correoElectronico, TipoEstado esActivo,
                         CategoriaUsuario categoriaUsuario, String cargo, Oficina oficinaRelacionada) {
        super(idAsistente,documentoIdentidad, codigoPUCP, nombres, apellidoPaterno, apellidoMaterno, correoElectronico,
                esActivo, categoriaUsuario);
        this.cargo = cargo;
        this.oficinaRelacionada = oficinaRelacionada;
        this.listaSolcitudes = new ArrayList<>();
    }

    public String getCargo() {
        return cargo;
    }

    public Administrador setCargo(String cargo) {
        this.cargo = cargo;
        return this;
    }

    public Oficina getOficinaRelacionada() {
        return oficinaRelacionada;
    }

    public Administrador setOficinaRelacionada(Oficina oficinaRelacionada) {
        this.oficinaRelacionada = oficinaRelacionada;
        return this;
    }

    public void agregarSolicitud(RegistroAprobacion solicitud) {
        this.listaSolcitudes.add(solicitud);
    }

    public boolean aprobarSolicitud(RegistroAprobacion solicitud) {
        if (!listaSolcitudes.contains(solicitud)) {
            return false;
        }
        return solicitud.aprobar();
    }

    public boolean rechazarSolicitud(RegistroAprobacion solicitud, String motivo) {
        if (!listaSolcitudes.contains(solicitud)) {
            return false;
        }
        return solicitud.rechazar(motivo);
    }

    public ActaDeRecepcion generarActaRecepcion(Evento evento, ArrayList<ItemInventario> inventarioInicial,
                                                boolean mobiliarioCompleto, String observacionesEntrega) {
        if (evento == null || evento.getEspacioEvento() == null) {
            return null;
        }
        String idActa = "ACT-REC-" + evento.getIdEvento();
        ActaDeRecepcion acta = new ActaDeRecepcion(idActa, "RECIBIDO", evento, evento.getEspacioEvento(),
                inventarioInicial, mobiliarioCompleto, observacionesEntrega);
        evento.setActaRecepcion(acta);
        return acta;
    }

    
    public ActaDeSalida generarActaSalida(Evento evento, ArrayList<ItemInventario> inventarioFinal,
                                          String estadoEquipamientoFinal, boolean huboDanios,
                                          String detalleDanios, int puntaje, boolean vistado) {
        if (evento == null || evento.getActaRecepcion() == null) {
            return null;
        }

        String idActa = "ACT-SAL-" + evento.getIdEvento();
        ActaDeSalida acta = new ActaDeSalida(idActa, "DEVOLUCION_FINAL", evento, evento.getEspacioEvento(),
                inventarioFinal, estadoEquipamientoFinal, huboDanios, detalleDanios, 
                evento.getActaRecepcion(), puntaje, vistado);

        evento.setActaSalida(acta);

        // Si el evento tiene un organizador asignado, se actualiza su estado y rating segunel acta
        if (evento.getOrganizador() != null) {
            evento.getOrganizador().procesarResultadoActaSalida(acta);
        }

        return acta;
    }
}

