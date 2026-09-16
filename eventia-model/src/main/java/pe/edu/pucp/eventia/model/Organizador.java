package pe.edu.pucp.eventia.model;
import pe.edu.pucp.eventia.model.*;
import pe.edu.pucp.eventia.model.enums.*;
import pe.edu.pucp.eventia.model.enums.TipoEstado;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;
import pe.edu.pucp.eventia.model.enums.TipoUsuario;

import java.util.ArrayList;

public class Organizador extends Asistente{

    private String cargo;
    private double rating;
    private ArrayList<Evento>listaEvento;
    private int telefonoContacto;
    private String descripcion;
    public Organizador(String documentoIdentidad, String codigoPUCP, String nombres, String apellidoPaterno,
                       String apellidoMaterno, String correoElectronico, TipoEstado esActivo,
                       TipoUsuario tipoUsuario, String cargo, int telefonoContacto,
                       String descripcion){
        super(documentoIdentidad,codigoPUCP,nombres,apellidoPaterno,apellidoMaterno,correoElectronico,esActivo,
                tipoUsuario);
        this.cargo=cargo;
        this.telefonoContacto=telefonoContacto;
        this.descripcion=descripcion;
        this.listaEvento=new ArrayList<>();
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
        if (!this.getTipoUsuario().isPuedeReservar()) {
            System.out.println("El tipo de Usuario no puede reservar");
            return false; // este tipo de organizador no puede solicitar espacios
        }
        listaEvento.add(evento);
        System.out.println("Evento aÃ±adido correctamente!!");
        return true;
    }

    public double getRating() {
        return calcularRating();
    }

    public double calcularRating() {
        int aprobados = contarEventosPorEstado(TipoEstadoEvento.APROBADO);
        int rechazados = contarEventosPorEstado(TipoEstadoEvento.RECHAZADO);
        int cancelados = contarEventosPorEstado(TipoEstadoEvento.CANCELADO);

        int totalResueltos = aprobados + rechazados + cancelados;

        if (totalResueltos == 0) {
            return 0.0; // evita divisiÃ³n por cero si aÃºn no tiene eventos resueltos
        }
        return (double) aprobados / totalResueltos;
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

}

