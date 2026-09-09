import java.util.ArrayList;

public class Administrador {
    private String cargo;
    private Usuario usuarioAdministrador;
    private Oficina oficinaRelacionada;
    private ArrayList<RegistroAprobacion>listaSolcitudes;

    public Administrador(String cargo,Usuario usuarioAdministrador,Oficina oficinaRelacionada) {
        this.cargo = cargo;
        this.oficinaRelacionada = oficinaRelacionada;
        this.usuarioAdministrador=usuarioAdministrador;
        this.listaSolcitudes=new ArrayList<>();
    }

    public String getCargo() {
        return cargo;
    }

    public Administrador setCargo(String cargo) {
        this.cargo = cargo;
        return this;
    }

    public Usuario getUsuarioAdministrador() {
        return usuarioAdministrador;
    }

    public Administrador setUsuarioAdministrador(Usuario usuarioAdministrador) {
        this.usuarioAdministrador = usuarioAdministrador;
        return this;
    }

    public Oficina getOficinaRelacionada() {
        return oficinaRelacionada;
    }

    public Administrador setOficinaRelacionada(Oficina oficinaRelacionada) {
        this.oficinaRelacionada = oficinaRelacionada;
        return this;
    }

    public void agregarRegistroAprobacion(RegistroAprobacion solicitud){
        this.listaSolcitudes.add(solicitud);
    }

    public void agregarSolicitud(RegistroAprobacion solicitud) {
        this.listaSolcitudes.add(solicitud); // única vez que se toca la lista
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
