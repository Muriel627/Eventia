package pe.edu.pucp.eventia.service;
import pe.edu.pucp.eventia.interfaces.IConsultaEventos;
import pe.edu.pucp.eventia.model.usuario.Asistente;
import pe.edu.pucp.eventia.model.usuario.Administrador;
import pe.edu.pucp.eventia.model.usuario.Autoridad;
import pe.edu.pucp.eventia.model.evento.Inscripcion;
import pe.edu.pucp.eventia.model.evento.Evento;
import pe.edu.pucp.eventia.model.usuario.Organizador;
import pe.edu.pucp.eventia.model.enums.TipoEstadoEvento;

import java.util.ArrayList;

public class GestorEventos implements IConsultaEventos {
    private ArrayList<Evento> baseDatosEventos;

    public GestorEventos() {
        this.baseDatosEventos = new ArrayList<>();
    }


    // --- Registro con flujo de aprobación ---
    public boolean registrarEvento(Organizador organizador, Evento evento, Autoridad autoridad) {
        if (organizador == null || evento == null || autoridad == null) {
            return false;
        }
        boolean registrado = organizador.registrarEvento(evento);
        if (!registrado) {
            return false;
        }
        this.baseDatosEventos.add(evento);
        evento.iniciarFlujoAprobacion(autoridad);
        return true;
    }

    public boolean avanzarAprobacion(Evento evento) {
        if (evento == null || !evento.primerPasoFueAprobado()) {
            return false;
        }
        Administrador adminDelEspacio = evento.getEspacioEvento()
                .getOficinaResponsable()
                .getEncargadoAdministrador();
        evento.avanzarASegundoPaso(adminDelEspacio);
        return true;
    }

    public void finalizarSiCorresponde(Evento evento) {
        if (evento != null) {
            evento.finalizarAprobacion();
        }
    }

    public void actualizarEvento(Evento eventoModificado) {
        if (eventoModificado == null) {
            return;
        }
        for (int i = 0; i < baseDatosEventos.size(); i++) {
            if (baseDatosEventos.get(i).getIdEvento().equals(eventoModificado.getIdEvento())) {
                baseDatosEventos.set(i, eventoModificado);
                break;
            }
        }
    }

    // --- Inscripción: delega SIEMPRE a Asistente, nunca toca Evento directo ---
    public boolean inscribirAsistente(Asistente asistente, String idEvento) {
        Evento evento = buscarEventoPorId(idEvento);
        return evento != null && asistente.inscribirseAEvento(evento);
    }

    public boolean cancelarInscripcion(Asistente asistente, String idEvento) {
        Evento evento = buscarEventoPorId(idEvento);
        return evento != null && asistente.cancelarInscripcion(evento);
    }

    // --- Consultas (interfaz IConsultaEventos) ---
    @Override
    public void mostrarEventos() {
        System.out.println("=== LISTA DE EVENTOS ===");
        if (this.baseDatosEventos.isEmpty()) {
            System.out.println("Actualmente no hay eventos registrados.");
        } else {
            for (Evento e : this.baseDatosEventos) {
                System.out.println("- [" + e.getIdEvento() + "] " + e.getNombre() +
                        " | Estado: " + e.getTipoEstadoEvento() +
                        " | Modalidad: " + e.getTipoModalidad());
            }
        }
        System.out.println("========================");
    }

    @Override
    public void mostrarAsistentes(String identificadorEvento) {
        Evento evento = buscarEventoPorId(identificadorEvento);
        if (evento == null) {
            System.out.println("Error: No se encontró ningún evento con ese identificador.");
            return;
        }
        System.out.println("=== ASISTENTES DEL EVENTO: " + identificadorEvento + " ===");
        if (evento.getListaInscritos().isEmpty()) {
            System.out.println("Aún no hay asistentes inscritos en este evento.");
        } else {
            for (Inscripcion i : evento.getListaInscritos()) {
                System.out.println("- Inscripción #" + i.getIdInscripcion() +
                        " | Estado: " + i.getEstadoInscripcion());
            }
        }
    }

    public ArrayList<Evento> mostrarEventosPorEstado(TipoEstadoEvento estado) {
        ArrayList<Evento> resultado = new ArrayList<>();
        for (Evento e : baseDatosEventos) {
            if (e.getTipoEstadoEvento() == estado) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    private Evento buscarEventoPorId(String idEvento) {
        for (Evento e : baseDatosEventos) {
            if (e.getIdEvento().equals(idEvento)) {
                return e;
            }
        }
        return null;
    }

}