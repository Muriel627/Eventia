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

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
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

        // Obtener API Key de Gemini desde variables de entorno
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.trim().isEmpty()) {
            apiKey = System.getProperty("gemini.api.key");
        }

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

    private boolean consultarGemini(String query, List<CatalogoEvento> eventos, String apiKey, BusquedaIaResponseDTO response) {
        try {
            StringBuilder catalogoContexto = new StringBuilder();
            for (CatalogoEvento ev : eventos) {
                catalogoContexto.append(String.format("- ID: %s | Titulo: %s | Tipo: %s | Lugar: %s | Organizador: %s | Descripcion: %s\n",
                        ev.getIdEvento(), ev.getNombre(), ev.getTipoEvento(), ev.getEspacio(), ev.getOrganizador(),
                        ev.getDescripcion() != null ? ev.getDescripcion() : ""));
            }

            String prompt = "Eres el motor de busqueda semantica con IA de Eventia (PUCP).\n" +
                    "Consulta del usuario: \"" + query + "\"\n\n" +
                    "Catalogo de eventos:\n" + catalogoContexto + "\n\n" +
                    "INSTRUCCIONES:\n" +
                    "1. Si la consulta es un saludo (\"hola\", \"buenas\"), palabras aleatorias o no tiene ninguna relacion con los eventos disponibles, indica en \"interpretacion\" que no se encontraron coincidencias directas para esa busqueda y asigna 0% de afinidad a todos.\n" +
                    "2. Para consultas tematicas, asigna un porcentaje de afinidad de 0 a 100 y una breve razon.\n" +
                    "3. Responde UNICAMENTE en formato JSON plano sin bloques markdown:\n" +
                    "{\"interpretacion\": \"...\", \"eventos\": [{\"id\": \"EV-xxx\", \"afinidad\": 85, \"motivo\": \"...\"}]}";

            String jsonBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + prompt.replace("\"", "\\\"").replace("\n", "\\n") + "\"}]}]}";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(8))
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
                    return parsearRespuestaGemini(rawText, eventos, response);
                }
            }
        } catch (Exception e) {
            System.err.println("Error en llamada HTTP a Gemini: " + e.getMessage());
        }
        return false;
    }

    private boolean parsearRespuestaGemini(String texto, List<CatalogoEvento> eventos, BusquedaIaResponseDTO response) {
        try {
            Pattern interpPattern = Pattern.compile("\"interpretacion\"\\s*:\\s*\"([^\"]+)\"");
            Matcher interpM = interpPattern.matcher(texto);
            if (interpM.find()) {
                response.setInterpretacion(interpM.group(1));
            } else {
                response.setInterpretacion("Resultados analizados por IA");
            }

            Pattern evPattern = Pattern.compile("\\{\\s*\"id\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"afinidad\"\\s*:\\s*(\\d+)\\s*,\\s*\"motivo\"\\s*:\\s*\"([^\"]+)\"\\s*\\}");
            Matcher evM = evPattern.matcher(texto);

            boolean encontroAlguno = false;
            while (evM.find()) {
                encontroAlguno = true;
                String id = evM.group(1);
                int afinidad = Integer.parseInt(evM.group(2));
                String motivo = evM.group(3);

                ItemRankeadoIaDTO item = new ItemRankeadoIaDTO(id, afinidad, motivo);
                if (afinidad >= 50) {
                    response.getResultadosPrincipales().add(item);
                } else {
                    response.getOtrosEventos().add(item);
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

        response.setInterpretacion("Eventos relacionados con \"" + query + "\"");
        String[] keywords = qNorm.split("\\s+");

        for (CatalogoEvento ev : eventos) {
            int score = 0;
            String textoCompleto = (ev.getNombre() + " " + (ev.getDescripcion() != null ? ev.getDescripcion() : "") + " " +
                    ev.getTipoEvento() + " " + ev.getOrganizador() + " " + ev.getEspacio()).toLowerCase();

            for (String kw : keywords) {
                if (kw.length() > 2 && textoCompleto.contains(kw)) {
                    score += 35;
                }
            }

            if (textoCompleto.contains(qNorm)) {
                score = Math.max(score, 85);
            }

            score = Math.min(score, 95);

            if (score >= 50) {
                response.getResultadosPrincipales().add(new ItemRankeadoIaDTO(ev.getIdEvento(), score, "Coincidencia tematica (" + score + "%)"));
            } else {
                response.getOtrosEventos().add(new ItemRankeadoIaDTO(ev.getIdEvento(), Math.max(score, 25), "Otros eventos disponibles"));
            }
        }

        if (response.getResultadosPrincipales().isEmpty()) {
            response.setMensajeAviso("No se encontraron eventos con alta afinidad para \"" + query + "\". Te mostramos otros eventos que te podrian interesar:");
        }
    }
}
