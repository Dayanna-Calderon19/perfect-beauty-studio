package com.perfectbeautystudio.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfectbeautystudio.configuration.PropiedadesSupabase;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class SupabaseAuthCliente {

    private final PropiedadesSupabase propiedades;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public SupabaseAuthCliente(PropiedadesSupabase propiedades, ObjectMapper objectMapper) {
        this.propiedades = propiedades;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public record ResultadoAuth(UUID authUserId, String correo, String accessToken, String refreshToken) {
    }

    public ResultadoAuth iniciarSesion(String correo, String contrasena) {
        Map<String, Object> cuerpo = Map.of(
                "email", correo.trim(),
                "password", contrasena
        );
        JsonNode json = enviarPost("/auth/v1/token?grant_type=password", propiedades.getClavePublica(), null, cuerpo);
        JsonNode usuario = json.path("user");
        String idTexto = usuario.path("id").asText("");
        if (idTexto.isBlank()) {
            throw new IllegalStateException("No se pudo obtener la identidad del usuario en Supabase.");
        }
        return new ResultadoAuth(
                UUID.fromString(idTexto),
                usuario.path("email").asText(correo.trim()),
                json.path("access_token").asText(""),
                json.path("refresh_token").asText("")
        );
    }

    public ResultadoAuth registrarUsuario(String correo, String contrasena, String nombreCompleto, String telefono) {
        String correoLimpio = correo.trim();
        String telLimpio = telefono != null ? telefono.trim() : "";

        if (propiedades.tieneServiceRole()) {
            Map<String, Object> userMetadata = Map.of(
                    "nombre_completo", nombreCompleto.trim(),
                    "telefono", telLimpio
            );
            Map<String, Object> appMetadata = Map.of("rol", "CLIENTE");
            Map<String, Object> cuerpoAdmin = new HashMap<>();
            cuerpoAdmin.put("email", correoLimpio);
            cuerpoAdmin.put("password", contrasena);
            cuerpoAdmin.put("email_confirm", true);
            cuerpoAdmin.put("user_metadata", userMetadata);
            cuerpoAdmin.put("app_metadata", appMetadata);

            JsonNode jsonAdmin = enviarPost("/auth/v1/admin/users", propiedades.getServiceRoleKey(), propiedades.getServiceRoleKey(), cuerpoAdmin);
            String idAdmin = jsonAdmin.path("id").asText("");
            if (idAdmin.isBlank()) {
                throw new IllegalStateException("No se pudo completar el registro en Supabase Auth.");
            }
            return iniciarSesion(correoLimpio, contrasena);
        }

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("nombre_completo", nombreCompleto.trim());
        metadata.put("telefono", telLimpio);

        Map<String, Object> cuerpo = Map.of(
                "email", correoLimpio,
                "password", contrasena,
                "data", metadata
        );
        JsonNode json = enviarPost("/auth/v1/signup", propiedades.getClavePublica(), null, cuerpo);
        JsonNode usuario = json.has("user") ? json.get("user") : json;
        String idTexto = usuario.path("id").asText("");
        if (idTexto.isBlank()) {
            throw new IllegalStateException("No se pudo completar el registro en Supabase Auth.");
        }
        return new ResultadoAuth(
                UUID.fromString(idTexto),
                usuario.path("email").asText(correoLimpio),
                json.path("access_token").asText(""),
                json.path("refresh_token").asText("")
        );
    }

    public ResultadoAuth crearUsuarioSeed(String correo, String contrasena, String nombreCompleto, String telefono, String rol) {
        if (propiedades.tieneServiceRole()) {
            Map<String, Object> userMetadata = Map.of(
                    "nombre_completo", nombreCompleto,
                    "telefono", telefono != null ? telefono : ""
            );
            Map<String, Object> appMetadata = Map.of("rol", rol);
            Map<String, Object> cuerpo = new HashMap<>();
            cuerpo.put("email", correo.trim());
            cuerpo.put("password", contrasena);
            cuerpo.put("email_confirm", true);
            cuerpo.put("user_metadata", userMetadata);
            cuerpo.put("app_metadata", appMetadata);

            JsonNode json = enviarPost("/auth/v1/admin/users", propiedades.getServiceRoleKey(), propiedades.getServiceRoleKey(), cuerpo);
            String idTexto = json.path("id").asText("");
            return new ResultadoAuth(UUID.fromString(idTexto), correo.trim(), "", "");
        }

        try {
            return registrarUsuario(correo, contrasena, nombreCompleto, telefono);
        } catch (IllegalStateException ex) {
            return iniciarSesion(correo, contrasena);
        }
    }

    public void cerrarSesion(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return;
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(propiedades.getUrl() + "/auth/v1/logout"))
                    .timeout(Duration.ofSeconds(10))
                    .header("apikey", propiedades.getClavePublica())
                    .header("Authorization", "Bearer " + accessToken)
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            httpClient.send(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception ignored) {
        }
    }

    public void actualizarContrasena(String accessToken, String nuevaContrasena) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalStateException("Tu sesión no tiene un token activo. Inicia sesión nuevamente.");
        }
        try {
            String jsonBody = objectMapper.writeValueAsString(Map.of("password", nuevaContrasena));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(propiedades.getUrl() + "/auth/v1/user"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("apikey", propiedades.getClavePublica())
                    .header("Authorization", "Bearer " + accessToken)
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                JsonNode nodo = response.body() != null && !response.body().isBlank()
                        ? objectMapper.readTree(response.body())
                        : objectMapper.createObjectNode();
                throw new IllegalStateException(extraerMensajeError(nodo, response.statusCode()));
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new IllegalStateException("No se pudo actualizar la contraseña en Supabase: " + e.getMessage(), e);
        }
    }

    private JsonNode enviarPost(String ruta, String apiKey, String bearerToken, Map<String, Object> cuerpo) {
        try {
            String jsonBody = objectMapper.writeValueAsString(cuerpo);
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(propiedades.getUrl() + ruta))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("apikey", apiKey);

            if (bearerToken != null && !bearerToken.isBlank()) {
                builder.header("Authorization", "Bearer " + bearerToken);
            }

            HttpResponse<String> response = httpClient.send(
                    builder.POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build(),
                    HttpResponse.BodyHandlers.ofString()
            );

            JsonNode nodo = response.body() != null && !response.body().isBlank()
                    ? objectMapper.readTree(response.body())
                    : objectMapper.createObjectNode();

            if (response.statusCode() >= 400) {
                String mensaje = extraerMensajeError(nodo, response.statusCode());
                throw new IllegalStateException(mensaje);
            }
            return nodo;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new IllegalStateException("Error de comunicación con Supabase Auth: " + e.getMessage(), e);
        }
    }

    private String extraerMensajeError(JsonNode nodo, int statusCode) {
        String msg = nodo.path("msg").asText("");
        if (msg.isBlank()) {
            msg = nodo.path("error_description").asText("");
        }
        if (msg.isBlank()) {
            msg = nodo.path("message").asText("");
        }
        if (msg.contains("Invalid login credentials")) {
            return "Correo o contraseña incorrectos.";
        }
        if (msg.contains("User already registered") || msg.contains("already been registered")) {
            return "Ya existe una cuenta registrada con ese correo.";
        }
        if (msg.contains("Email not confirmed")) {
            return "Debes confirmar tu correo electrónico antes de iniciar sesión.";
        }
        if (msg.contains("is invalid") || msg.contains("Unable to validate email")) {
            return "El correo electrónico no es válido o su dominio no existe. Usa un correo real (ej. @gmail.com).";
        }
        if (msg.contains("rate limit")) {
            return "Se alcanzó el límite temporal de envíos. Intenta nuevamente en unos minutos.";
        }
        if (msg.contains("Password should be at least")) {
            return "La contraseña debe tener al menos 6 caracteres.";
        }
        return msg.isBlank() ? "Error de autenticación (código " + statusCode + ")." : msg;
    }
}
