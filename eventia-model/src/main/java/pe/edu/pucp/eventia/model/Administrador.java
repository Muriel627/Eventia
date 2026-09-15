package pe.edu.pucp.eventia.model;

import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoUsuario;

import java.util.ArrayList;

public class Administrador extends Asistente {
    private String cargo;
    private Oficina oficinaRelacionada;
    private ArrayList<RegistroAprobacion>listaSolcitudes;

    public Administrador(String documentoIdentidad, String codigoPUCP, String nombres, String apellidoPaterno,
                         String apellidoMaterno, String correoElectronico, TipoEstado esActivo,
                         TipoUsuario tipoUsuario, String cargo, Oficina oficinaRelacionada) {
        super(documentoIdentidad,codigoPUCP,nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo,tipoUsuario);
        this.cargo = cargo;
        this.oficinaRelacionada = oficinaRelacionada;
        this.listaSolcitudes=new ArrayList<>();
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

    public void agregarSolicitud(RegistroAprobacion solicitud){
        this.listaSolcitudes.add(solicitud);
    }

    public boolean aprobarSolicitud(RegistroAprobacion solicitud) {
        if (!listaSolcitudes.contains(solicitud)) {
            return false;
        }
        return solicitud.aprobar(); // solo cambia estado interno, la lista queda igual
    }

    public boolean rechazarSolicitud(RegistroAprobacion solicitud, String motivo) {
        if (!listaSolcitudes.contains(solicitud)) {
            return false;
        }
        return solicitud.rechazar(motivo); // solo cambia estado interno, la lista queda igual
    }


}
