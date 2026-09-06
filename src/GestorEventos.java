import java.util.ArrayList;

public class GestorEventos implements IConsultaEventos {
    private ArrayList<Evento> baseDatosEventos;
    public GestorEventos() {
        this.baseDatosEventos = new ArrayList<>();
    }

    public GestorEventos(ArrayList<Evento> baseDatosEventos) {
        this.baseDatosEventos = (baseDatosEventos != null) ? baseDatosEventos : new ArrayList<>();
    }

    public void anadirEvento(Evento evento) {
        if (evento != null) {
            this.baseDatosEventos.add(evento);
            System.out.println("Evento registrado con éxito: " + evento.getNombre());
        } else {
            System.out.println("No se puede registrar un evento nulo.");
        }
    }

//    public void anadirEvento(Evento evento) {
//        añadirEvento(evento);
//    }

    public void actualizarEvento(Evento eventoModificado) {
        if (eventoModificado == null) {
            System.out.println("Error: El evento proporcionado es nulo.");
            return;
        }

        // Se busca el evento existente en la lista y se reemplaza si coincide el ID
        for (int i = 0; i < baseDatosEventos.size(); i++) {
            if (baseDatosEventos.get(i).getIdEvento().equals(eventoModificado.getIdEvento())) {
                baseDatosEventos.set(i, eventoModificado);
                System.out.println("Evento actualizado exitosamente en el sistema.");
                break;
            }
        }
        if (eventoModificado.getTipoEstadoEvento() == TipoEstadoEvento.CANCELADO) {
            System.out.println("Lógica disparada: Notificando a inscritos sobre la cancelación.");
        } else if (eventoModificado.getTipoEstadoEvento() == TipoEstadoEvento.APROBADO) {
            System.out.println("Lógica disparada: El evento ahora es público.");
        }
    }


    public void registrarInscripcion(Evento evento, Inscripcion inscripcion) {
        if (evento != null && inscripcion != null) {
            evento.addInscripcion(inscripcion);
            System.out.println("Inscripción #" + inscripcion.getIdInscripcion() +
                    " registrada exitosamente en el evento: " + evento.getNombre());
        } else {
            System.out.println("Error: El evento o la inscripción son nulos.");
        }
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

    // Getters y Setters
    public ArrayList<Evento> getBaseDatosEventos() {
        return baseDatosEventos;
    }

    public GestorEventos setBaseDatosEventos(ArrayList<Evento> baseDatosEventos) {
        this.baseDatosEventos = baseDatosEventos;
        return this;
    }
}

 //hola//
 //comentario publicado//
