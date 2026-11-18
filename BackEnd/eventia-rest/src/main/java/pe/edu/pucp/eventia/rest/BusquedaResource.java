package pe.edu.pucp.eventia.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.eventia.bl.error.BLException;
import pe.edu.pucp.eventia.bl.evento.InscripcionBL;
import pe.edu.pucp.eventia.bl.impl.evento.InscripcionBLImpl;
import pe.edu.pucp.eventia.model.evento.CatalogoEvento;
import pe.edu.pucp.eventia.rest.dto.BusquedaIaRequestDTO;
import pe.edu.pucp.eventia.rest.dto.BusquedaIaResponseDTO;
import pe.edu.pucp.eventia.rest.dto.BusquedaIaResponseDTO.ItemRankeadoIaDTO;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Path("/busqueda-ia")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BusquedaResource {

    private final InscripcionBL inscripcionBL = new InscripcionBLImpl();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @POST
    public Response buscarIa(BusquedaIaRequestDTO request) throws BLException {
        String query = request != null && request.getConsulta() != null ? request.getConsulta().trim() : "";
        List<CatalogoEvento> eventos = inscripcionBL.listarCatalogo(null, null, null, null, null, null);

        BusquedaIaResponseDTO response = new BusquedaIaResponseDTO();
        if (query.isEmpty()) {
            response.setInterpretacion("Explora todos los eventos disponibles de la comunidad PUCP.");
            for (CatalogoEvento ev : eventos) {
                response.getResultadosPrincipales().add(new ItemRankeadoIaDTO(ev.getIdEvento(), 100, "Evento publicado"));
            }
            return Response.ok(response).build();
        }

        // Obtener API Key de Gemini desde variables de entorno, sistema o archivo .env
        String apiKey = resolverApiKey();

        boolean geminiExitoso = false;
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            try {
                geminiExitoso = consultarGemini(query, eventos, apiKey.trim(), response);
            } catch (Exception ex) {
                System.err.println("Advertencia: Fallo al consultar Gemini Cloud API (" + ex.getMessage() + "), usando motor semantico local.");
            }
        }

        if (!geminiExitoso) {
            motorSemanticoLocal(query, eventos, response);
        }

        return Response.ok(response).build();
    }

    private String resolverApiKey() {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return apiKey.trim();
        }
        apiKey = System.getProperty("gemini.api.key");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return apiKey.trim();
        }

        String[] posiblesRutas = new String[]{
                ".env",
                "../.env",
                "../../.env",
                System.getProperty("user.dir") + File.separator + ".env",
                System.getProperty("user.dir") + File.separator + ".." + File.separator + ".env"
        };
        for (String ruta : posiblesRutas) {
            try {
                File f = new File(ruta);
                if (f.exists() && f.isFile()) {
                    List<String> lineas = Files.readAllLines(f.toPath());
                    for (String l : lineas) {
                        String t = l.trim();
                        if (t.startsWith("GEMINI_API_KEY=")) {
                            String val = t.substring("GEMINI_API_KEY=".length()).trim().replace("\"", "").replace("'", "");
                            if (!val.isEmpty()) {
                                return val;
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private boolean consultarGemini(String query, List<CatalogoEvento> eventos, String apiKey, BusquedaIaResponseDTO response) {
        try {
            LocalDate hoy = LocalDate.now();
            LocalTime ahora = LocalTime.now();
            LocalDate manana = hoy.plusDays(1);
            LocalDate finSemana = hoy.plusDays(7);
            LocalDate finMes = hoy.withDayOfMonth(hoy.lengthOfMonth());

            DateTimeFormatter formatoFechaEsp = DateTimeFormatter.ofPattern("EEEE dd 'de' MMMM 'de' yyyy", new Locale("es", "PE"));
            DateTimeFormatter fmtLegible = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "PE"));
            String fechaHoyLegible = hoy.format(formatoFechaEsp);
            String horaActualLegible = ahora.format(DateTimeFormatter.ofPattern("HH:mm"));

            StringBuilder catalogoContexto = new StringBuilder();
            for (CatalogoEvento ev : eventos) {
                String fechaEv = "Por definir";
                String fechaLegible = "";
                if (ev.getFecha() != null) {
                    fechaEv = ev.getFecha().toString();
                    try {
                        fechaLegible = " (" + ev.getFecha().format(fmtLegible) + ")";
                    } catch (Exception ignored) {}
                }
                String horarioEv = (ev.getHoraInicio() != null ? ev.getHoraInicio().toString() : "") +
                        (ev.getHoraFin() != null ? " - " + ev.getHoraFin().toString() : "");
                if (horarioEv.isEmpty()) horarioEv = "Por definir";

                catalogoContexto.append(String.format("- ID: %s | Titulo: %s | Fecha: %s%s | Horario: %s | Tipo: %s | Modalidad: %s | Lugar: %s | Organizador: %s | Descripcion: %s\n",
                        ev.getIdEvento(),
                        ev.getNombre(),
                        fechaEv,
                        fechaLegible,
                        horarioEv,
                        ev.getTipoEvento() != null ? ev.getTipoEvento() : "EVENTO",
                        ev.getTipoModalidad() != null ? ev.getTipoModalidad() : "PRESENCIAL",
                        ev.getEspacio() != null ? ev.getEspacio() : "Campus PUCP",
                        ev.getOrganizador() != null ? ev.getOrganizador() : "Comunidad PUCP",
                        ev.getDescripcion() != null ? ev.getDescripcion() : ""));
            }

            String prompt = "Eres el motor de busqueda semantica con IA de Eventia (PUCP).\n" +
                    "DATOS DE REFERENCIA TEMPORAL ACTUAL:\n" +
                    "- Fecha de hoy: " + hoy + " (" + fechaHoyLegible + ")\n" +
                    "- Hora actual: " + horaActualLegible + "\n" +
                    "- Fecha de mañana: " + manana + "\n" +
                    "- Próximos 7 días (esta semana / proximamente): desde " + hoy + " hasta " + finSemana + "\n" +
                    "- Fin de este mes: hasta " + finMes + "\n\n" +
                    "Consulta del usuario: \"" + query + "\"\n\n" +
                    "Catalogo oficial de eventos disponibles:\n" + catalogoContexto + "\n\n" +
                    "INSTRUCCIONES DE EVALUACIÓN:\n" +
                    "1. EVALUACIÓN TEMPORAL (CRÍTICA):\n" +
                    "   - Si el usuario busca eventos para una fecha específica o día concreto (ej. '19 de noviembre', '20 de noviembre', '19/11', 'el 25', 'jueves'):\n" +
                    "     Compara la fecha de cada evento con la fecha solicitada.\n" +
                    "     ASIGNA MÁXIMA AFINIDAD (>= 90) a los eventos que coincidan exactamente con la fecha solicitada.\n" +
                    "     A los eventos de otras fechas distintas, asigna afinidad baja (< 30) o 0, indicando en el motivo que no coinciden en fecha.\n" +
                    "   - Si el usuario busca eventos 'hoy', 'en el día', 'para hoy' o pregunta '¿hay eventos sobre [X] hoy?':\n" +
                    "     Debes comparar la 'Fecha' de cada evento con la fecha de hoy (" + hoy + ").\n" +
                    "     SOLO asigna alta afinidad (>= 85) a los eventos cuya fecha sea exactamente hoy (" + hoy + ").\n" +
                    "     Si un evento es de otra fecha posterior, asigna baja afinidad (< 30) o 0, indicando en el motivo que no es hoy sino en otra fecha.\n" +
                    "   - Si busca 'mañana': prioriza estrictamente la fecha de mañana (" + manana + ").\n" +
                    "   - Si busca 'próximamente', 'esta semana' o 'próximos días': prioriza eventos entre hoy (" + hoy + ") y los próximos 7 días (" + finSemana + ").\n" +
                    "   - Si busca 'en lo que queda del mes' o 'este mes': prioriza eventos que ocurran hasta el " + finMes + ".\n" +
                    "   - Si combina temática y fecha (ej. '¿hay eventos sobre hackaton mañana?'): el evento debe coincidir con el tema Y realizarse en la fecha indicada.\n" +
                    "2. CONSULTAS TEMÁTICAS GENERALES:\n" +
                    "   - Si la consulta busca por área o tema sin filtro de fecha (ej. 'taller de Python', 'diseño'), evalúa afinidad según título, descripción y organizador.\n" +
                    "3. SALUDOS O CONSULTAS SIN SENTIDO:\n" +
                    "   - Si es un saludo ('hola', 'buenas'), caracteres aleatorios o no se relaciona con actividades del campus, indica en 'interpretacion' que no se encontraron coincidencias para esa consulta y asigna afinidad 0 a todos.\n" +
                    "4. FORMATO OBLIGATORIO DE RESPUESTA:\n" +
                    "   Responde UNICAMENTE en formato JSON plano sin bloques markdown ni texto adicional:\n" +
                    "{\"interpretacion\": \"...\", \"eventos\": [{\"id\": \"EV-xxx\", \"afinidad\": 90, \"motivo\": \"...\"}]}\n" +
                    "   - En 'interpretacion': redacta una frase resumen clara (ej. 'Eventos programados para el 19 de noviembre de 2026', 'Eventos programados para hoy " + fechaHoyLegible + "').\n" +
                    "   - En 'motivo': explica brevemente la razón de la recomendación mencionando la fecha/horario y el contenido.";

            String jsonBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + prompt.replace("\"", "\\\"").replace("\n", "\\n") + "\"}]}]}";

            String[] modelosGemini = new String[] { "gemini-flash-latest", "gemini-flash-lite-latest" };

            for (String mod : modelosGemini) {
                try {
                    HttpRequest req = HttpRequest.newBuilder()
                            .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/" + mod + ":generateContent?key=" + apiKey))
                            .header("Content-Type", "application/json")
                            .timeout(Duration.ofSeconds(15))
                            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();

                    HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                    if (resp.statusCode() == 200 && resp.body() != null) {
                        String body = resp.body();
                        // Extraer el texto de la respuesta de Gemini
                        Pattern p = Pattern.compile("\"text\":\\s*\"(.*?)\"", Pattern.DOTALL);
                        Matcher m = p.matcher(body);
                        if (m.find()) {
                            String rawText = m.group(1).replace("\\n", "\n").replace("\\\"", "\"");
                            if (parsearRespuestaGemini(rawText, eventos, response)) {
                                return true;
                            }
                        }
                    } else {
                        System.err.println("Modelo Gemini " + mod + " respondió con status: " + resp.statusCode());
                    }
                } catch (Exception exMod) {
                    System.err.println("Error consultando modelo " + mod + ": " + exMod.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Error en llamada HTTP a Gemini: " + e.getMessage());
        }
        return false;
    }

    private boolean parsearRespuestaGemini(String texto, List<CatalogoEvento> eventos, BusquedaIaResponseDTO response) {
        try {
            if (texto == null) return false;
            String limpio = texto.trim();
            if (limpio.startsWith("```json")) {
                limpio = limpio.substring(7);
            } else if (limpio.startsWith("```")) {
                limpio = limpio.substring(3);
            }
            if (limpio.endsWith("```")) {
                limpio = limpio.substring(0, limpio.length() - 3);
            }
            limpio = limpio.trim();

            Pattern interpPattern = Pattern.compile("\"interpretacion\"\\s*:\\s*\"([^\"]+)\"");
            Matcher interpM = interpPattern.matcher(limpio);
            if (interpM.find()) {
                response.setInterpretacion(interpM.group(1));
            } else {
                response.setInterpretacion("Resultados analizados por IA");
            }

            Pattern objPattern = Pattern.compile("\\{([^{}]+)\\}");
            Matcher objM = objPattern.matcher(limpio);

            Pattern idPattern = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");
            Pattern afPattern = Pattern.compile("\"afinidad\"\\s*:\\s*(\\d+)");
            Pattern motPattern = Pattern.compile("\"motivo\"\\s*:\\s*\"([^\"]+)\"");

            boolean encontroAlguno = false;
            while (objM.find()) {
                String bloque = objM.group(1);
                Matcher mId = idPattern.matcher(bloque);
                Matcher mAf = afPattern.matcher(bloque);
                Matcher mMot = motPattern.matcher(bloque);

                if (mId.find() && mAf.find()) {
                    encontroAlguno = true;
                    String id = mId.group(1);
                    int afinidad = Integer.parseInt(mAf.group(1));
                    String motivo = mMot.find() ? mMot.group(1) : "Recomendado por afinidad temática y temporal";

                    ItemRankeadoIaDTO item = new ItemRankeadoIaDTO(id, afinidad, motivo);
                    if (afinidad >= 50) {
                        response.getResultadosPrincipales().add(item);
                    } else {
                        response.getOtrosEventos().add(item);
                    }
                }
            }

            if (encontroAlguno) {
                if (response.getResultadosPrincipales().isEmpty()) {
                    response.setMensajeAviso("No encontramos eventos directamente relacionados con \"" + response.getInterpretacion() + "\". Abajo te mostramos otros eventos que podrían interesarte.");
                }
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error al parsear JSON de Gemini: " + e.getMessage());
        }
        return false;
    }

    private void motorSemanticoLocal(String query, List<CatalogoEvento> eventos, BusquedaIaResponseDTO response) {
        String qNorm = query.toLowerCase();
        boolean esSaludo = qNorm.matches(".*(hola|buenos|buenas|saludos|que tal|como estas|hi|hello).*") || query.length() < 3;

        if (esSaludo) {
            response.setInterpretacion("Búsqueda general");
            response.setMensajeAviso("No encontramos eventos que coincidan con \"" + query + "\". Aquí tienes otros eventos de la comunidad PUCP que podrían interesarte:");
            for (CatalogoEvento ev : eventos) {
                response.getOtrosEventos().add(new ItemRankeadoIaDTO(ev.getIdEvento(), 30, "Evento recomendado del catálogo"));
            }
            return;
        }

        LocalDate hoy = LocalDate.now();
        boolean pideHoy = qNorm.contains("hoy") || qNorm.contains("en el dia") || qNorm.contains("del dia");
        boolean pideManana = qNorm.contains("mañana") || qNorm.contains("manana");
        boolean pideSemana = qNorm.contains("semana") || qNorm.contains("proxim") || qNorm.contains("cercan");
        boolean pideMes = qNorm.contains("mes");

        // Detección de fecha específica en el texto (ej. "19 de noviembre", "el 19", "20/11", etc.)
        Integer diaBuscado = null;
        Integer mesBuscado = null;
        Pattern patFecha = Pattern.compile("(\\b\\d{1,2}\\b)(?:\\s+de\\s+([a-zA-Z]+))?");
        Matcher mFecha = patFecha.matcher(qNorm);
        if (mFecha.find()) {
            try {
                diaBuscado = Integer.parseInt(mFecha.group(1));
                String mesStr = mFecha.group(2);
                if (mesStr != null) {
                    mesStr = mesStr.toLowerCase();
                    String[] mesesNombres = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
                    for (int i = 0; i < mesesNombres.length; i++) {
                        if (mesesNombres[i].startsWith(mesStr) || mesStr.startsWith(mesesNombres[i])) {
                            mesBuscado = i + 1;
                            break;
                        }
                    }
                } else if (qNorm.contains("noviembre") || qNorm.contains("nov")) {
                    mesBuscado = 11;
                } else if (qNorm.contains("diciembre") || qNorm.contains("dic")) {
                    mesBuscado = 12;
                }
            } catch (Exception ignored) {}
        }
        boolean pideFechaEspecifica = (diaBuscado != null && diaBuscado >= 1 && diaBuscado <= 31);

        if (pideFechaEspecifica) {
            String nombreMes = mesBuscado != null && mesBuscado == 11 ? " de noviembre" : (mesBuscado != null ? " del mes " + mesBuscado : "");
            response.setInterpretacion("Eventos para el " + diaBuscado + nombreMes);
        } else if (pideHoy) {
            response.setInterpretacion("Eventos para hoy");
        } else if (pideManana) {
            response.setInterpretacion("Eventos para mañana");
        } else if (pideSemana) {
            response.setInterpretacion("Eventos próximos de esta semana");
        } else if (pideMes) {
            response.setInterpretacion("Eventos para lo que queda del mes");
        } else {
            response.setInterpretacion("Eventos relacionados con \"" + query + "\"");
        }

        String queryTematica = qNorm
                .replaceAll("\\b(que|hay|eventos|evento|sobre|de|del|en|el|la|los|las|hoy|mañana|manana|esta|semana|este|mes|lo|queda|proximamente|proximos|dias|un|una|unos|unas)\\b", " ")
                .trim();
        String[] keywords = queryTematica.split("\\s+");

        for (CatalogoEvento ev : eventos) {
            int score = 0;
            String motivo = "Evento disponible en el catálogo";
            LocalDate fechaEv = ev.getFecha();

            boolean coincideFecha = false;
            if (pideFechaEspecifica) {
                coincideFecha = (fechaEv != null && fechaEv.getDayOfMonth() == diaBuscado
                        && (mesBuscado == null || fechaEv.getMonthValue() == mesBuscado));
                if (coincideFecha) {
                    score += 80;
                    motivo = "Coincide con la fecha solicitada (" + fechaEv + ")";
                }
            } else if (pideHoy) {
                coincideFecha = (fechaEv != null && fechaEv.isEqual(hoy));
                if (coincideFecha) {
                    score += 65;
                    motivo = "Se realiza hoy a las " + (ev.getHoraInicio() != null ? ev.getHoraInicio() : "");
                }
            } else if (pideManana) {
                coincideFecha = (fechaEv != null && fechaEv.isEqual(hoy.plusDays(1)));
                if (coincideFecha) {
                    score += 65;
                    motivo = "Se realiza mañana " + (ev.getHoraInicio() != null ? ev.getHoraInicio() : "");
                }
            } else if (pideSemana) {
                coincideFecha = (fechaEv != null && !fechaEv.isBefore(hoy) && !fechaEv.isAfter(hoy.plusDays(7)));
                if (coincideFecha) {
                    score += 55;
                    motivo = "Programado para esta semana (" + fechaEv + ")";
                }
            } else if (pideMes) {
                coincideFecha = (fechaEv != null && !fechaEv.isBefore(hoy) && fechaEv.getMonth() == hoy.getMonth() && fechaEv.getYear() == hoy.getYear());
                if (coincideFecha) {
                    score += 55;
                    motivo = "Programado para lo que queda del mes (" + fechaEv + ")";
                }
            } else {
                coincideFecha = true;
            }

            String fechaTexto = fechaEv != null ? fechaEv.toString() : "";
            String textoCompleto = (ev.getNombre() + " " + (ev.getDescripcion() != null ? ev.getDescripcion() : "") + " " +
                    ev.getTipoEvento() + " " + ev.getOrganizador() + " " + ev.getEspacio() + " " + fechaTexto).toLowerCase();

            for (String kw : keywords) {
                if ((kw.length() > 2 || kw.matches("\\d+")) && textoCompleto.contains(kw)) {
                    score += 30;
                }
            }

            if (!queryTematica.isEmpty() && textoCompleto.contains(queryTematica)) {
                score += 40;
            }

            if ((pideFechaEspecifica || pideHoy || pideManana) && !coincideFecha) {
                score = Math.min(score, 20);
                motivo = "No coincide con la fecha solicitada (programado para " + (fechaEv != null ? fechaEv : "otra fecha") + ")";
            }

            score = Math.min(score, 98);

            if (score >= 50) {
                response.getResultadosPrincipales().add(new ItemRankeadoIaDTO(ev.getIdEvento(), score, motivo));
            } else {
                response.getOtrosEventos().add(new ItemRankeadoIaDTO(ev.getIdEvento(), Math.max(score, 20), motivo));
            }
        }

        if (response.getResultadosPrincipales().isEmpty()) {
            response.setMensajeAviso("No encontramos eventos directamente relacionados con \"" + response.getInterpretacion() + "\". Abajo te mostramos otros eventos que podrían interesarte.");
        }
    }
}
