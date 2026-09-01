import java.util.ArrayList;

public class GestorEventos implements IConsultaEventos {
    private ArrayList<Evento> baseDatosEventos;
    public GestorEventos() {
        this.baseDatosEventos = new ArrayList<>();
    }

    public void añadirEvento(Evento evento) {
        this.baseDatosEventos.add(evento);
        System.out.println("Evento solicitado con éxito. Estado actual: " + evento.getEstadoEvento());
    }

    public void anadirEvento(Evento evento) {
        añadirEvento(evento);
    }

    public void actualizarEvento(Evento eventoModificado) {
        // Como Java pasa objetos por referencia, el evento ya está modificado en la lista.
        // Aquí solo disparamos lógicas secundarias basadas en su nuevo estado.
        if (eventoModificado.getEstadoEvento() == TipoEstadoEvento.CANCELADO) {
            System.out.println("Lógica disparada: Notificando a inscritos sobre la cancelación.");
        } else if (eventoModificado.getEstadoEvento() == TipoEstadoEvento.APROBADO) {
            System.out.println("Lógica disparada: El evento ahora es público.");
        }
    }


    public void registrarInscripcion(Evento evento, Inscripcion inscripcion) {
        evento.addInscripcion(inscripcion);
        System.out.println("Asistente registrado en el evento: " + evento.getNombre());
    }

    @Override
    public void mostrarEventos() {
        System.out.println("=== LISTA DE EVENTOS ===");
        if (this.baseDatosEventos.isEmpty()) {
            System.out.println("Actualmente no hay eventos registrados.");
        } else {
            for (Evento e : this.baseDatosEventos) {
                System.out.println("- [" + e.getIdEvento() + "] " + e.getNombre() +
                        " | Estado: " + e.getEstadoEvento() +
                        " | Modalidad: " + e.getModalidad());
            }
        }
        System.out.println("========================");
    }

    @Override
    public void mostrarAsistentes(String identificadorEvento) {
        System.out.println("=== ASISTENTES DEL EVENTO: " + identificadorEvento + " ===");
        boolean eventoEncontrado = false;

        for (Evento e : this.baseDatosEventos) {
            if (e.getIdEvento().equals(identificadorEvento)) {
                eventoEncontrado = true;
                // Verificamos si la lista de inscritos está vacía
                if (e.getListaInscritos().isEmpty()) {
                    System.out.println("Aún no hay asistentes inscritos en este evento.");
                } else {
                    for (Inscripcion i : e.getListaInscritos()) {
                        System.out.println("- Inscripción #" + i.getIdInscripcion() +
                                " | Estado: " + i.getEstadoInscripcion());
                    }
                }
                break; // Rompe el bucle porque ya encontramos el evento
            }
        }
        if (!eventoEncontrado) {
            System.out.println("Error: No se encontró ningún evento con ese identificador.");
        }
        System.out.println("======================================");
    }
}
