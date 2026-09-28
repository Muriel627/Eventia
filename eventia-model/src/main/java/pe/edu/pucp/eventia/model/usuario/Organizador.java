package pe.edu.pucp.eventia.model.usuario;
import pe.edu.pucp.eventia.model.acta.ActaDeSalida;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.CategoriaUsuario;

import java.util.ArrayList;

public class Organizador extends Asistente {

    private String cargo;
    private double rating;
    private ArrayList<Evento>listaEvento;
    private int telefonoContacto;
    private String descripcion;
    private boolean tieneOportunidad;
    
    public Organizador(int idAsistente,String documentoIdentidad, String codigoPUCP, String nombres, String apellidoPaterno,
                       String apellidoMaterno, String correoElectronico, TipoEstado esActivo,
                       CategoriaUsuario categoriaUsuario, String cargo, int telefonoContacto,
                       String descripcion){
        super(idAsistente,documentoIdentidad,codigoPUCP,nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo,
                categoriaUsuario);
        this.cargo=cargo;
        this.telefonoContacto=telefonoContacto;
        this.descripcion=descripcion;
        this.listaEvento=new ArrayList<>();
        this.rating = 5.0;
        this.tieneOportunidad = true;
    }

    public Organizador() {
        super();
    }

    public boolean isTieneOportunidad() {
        return tieneOportunidad;
    }

    public Organizador setTieneOportunidad(boolean tieneOportunidad) {
        this.tieneOportunidad = tieneOportunidad;
        return this;
    }
    public String getCargo() {
        return cargo;
    }

    public Organizador setCargo(String cargo) {
        this.cargo = cargo;
        return this;
    }

    public int getTelefonoContacto() {
        return telefonoContacto;
    }

    public Organizador setTelefonoContacto(int telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
        return this;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Organizador setDescripcion(String descripcion) {
        this.descripcion = descripcion;
        return this;
    }

    public ArrayList<Evento> getListaEvento() {
        return listaEvento;
    }

    public boolean registrarEvento(Evento evento) {
        if (!this.getCategoriaUsuario().isPuedeReservar()) {
            System.out.println("El tipo de Usuario no puede reservar");
            return false; // este tipo de organizador no puede solicitar espacios
        }
        if (!this.tieneOportunidad) {
            System.out.println("El organizador no cuenta con el visto bueno (oportunidad) del administrador para reservar.");
            return false;
        }

        listaEvento.add(evento);
        System.out.println("Evento añadido correctamente.");
        return true;
    }

    public double getRating() {
        return calcularRating();
    }

    public double calcularRating() {
        double sumaPuntajes = 0.0;
        int actasEvaluadas = 0;

        for (Evento e : listaEvento) {
            if (e != null && e.getActaSalida() != null) {
                sumaPuntajes += e.getActaSalida().getPuntaje();
                actasEvaluadas++;
            }
        }

        if (actasEvaluadas == 0) {
            return this.rating; // Mantiene el rating inicial (5.0) si aún no tiene actas de salida
        }

        this.rating = sumaPuntajes / actasEvaluadas;
        return Math.round(this.rating * 100.0) / 100.0; // Redondea a 2 decimales
    }

    private int contarEventosPorEstado(TipoEstadoEvento estado) {
        int contador = 0;
        for (Evento e : listaEvento) {
            if (e.getTipoEstadoEvento() == estado) {
                contador++;
            }
        }
        return contador;
    }
    public void procesarResultadoActaSalida(ActaDeSalida actaSalida) {
        if (actaSalida == null) return;
        
        // Se actualiza el vistado (si el admin le concede o retira la oportunidad)
        this.tieneOportunidad = actaSalida.isVistado();
        
        // Se recalcula el rating con la nueva acta
        calcularRating();
    }
}

