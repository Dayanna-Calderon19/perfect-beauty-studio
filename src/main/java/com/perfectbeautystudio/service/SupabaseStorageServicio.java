package com.perfectbeautystudio.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfectbeautystudio.configuration.PropiedadesSupabase;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class SupabaseStorageServicio {

    private static final long TAMANO_MAXIMO = 5L * 1024 * 1024;
    private static final Set<String> TIPOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");

    private final PropiedadesSupabase propiedades;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public SupabaseStorageServicio(PropiedadesSupabase propiedades, ObjectMapper objectMapper) {
        this.propiedades = propiedades;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String subirImagenServicio(MultipartFile archivo) {
        if (!propiedades.tieneServiceRole()) {
            throw new IllegalStateException("Falta configurar SUPABASE_SERVICE_ROLE_KEY para subir imágenes a Storage.");
        }
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Selecciona un archivo de imagen.");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("La imagen no debe superar los 5 MB.");
        }

        String contentType = archivo.getContentType();
        if (contentType == null || !TIPOS_PERMITIDOS.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Formato no permitido. Usa JPG, PNG o WEBP.");
        }

        String bucket = propiedades.getStorageBucket();
        asegurarBucketPublico(bucket);

        String extension = switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String rutaObjeto = "catalogo/" + UUID.randomUUID() + extension;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(propiedades.getUrl() + "/storage/v1/object/" + bucket + "/" + rutaObjeto))
                    .timeout(Duration.ofSeconds(30))
                    .header("apikey", propiedades.getServiceRoleKey())
                    .header("Authorization", "Bearer " + propiedades.getServiceRoleKey())
                    .header("Content-Type", contentType)
                    .header("x-upsert", "true")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(archivo.getBytes()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new IllegalStateException("Error al subir imagen a Supabase Storage (código " + response.statusCode() + ").");
            }

            return propiedades.getUrl() + "/storage/v1/object/public/" + bucket + "/" + rutaObjeto;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new IllegalStateException("Error al subir la imagen: " + e.getMessage(), e);
        }
    }

    private void asegurarBucketPublico(String bucket) {
        try {
            HttpRequest getReq = HttpRequest.newBuilder()
                    .uri(URI.create(propiedades.getUrl() + "/storage/v1/bucket/" + bucket))
                    .timeout(Duration.ofSeconds(10))
                    .header("apikey", propiedades.getServiceRoleKey())
                    .header("Authorization", "Bearer " + propiedades.getServiceRoleKey())
                    .GET()
                    .build();

            HttpResponse<String> getRes = httpClient.send(getReq, HttpResponse.BodyHandlers.ofString());
            if (getRes.statusCode() == 200) {
                return;
            }

            Map<String, Object> cuerpo = Map.of(
                    "id", bucket,
                    "name", bucket,
                    "public", true,
                    "file_size_limit", TAMANO_MAXIMO,
                    "allowed_mime_types", List.of("image/jpeg", "image/png", "image/webp")
            );
            String json = objectMapper.writeValueAsString(cuerpo);

            HttpRequest postReq = HttpRequest.newBuilder()
                    .uri(URI.create(propiedades.getUrl() + "/storage/v1/bucket"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("apikey", propiedades.getServiceRoleKey())
                    .header("Authorization", "Bearer " + propiedades.getServiceRoleKey())
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> postRes = httpClient.send(postReq, HttpResponse.BodyHandlers.ofString());
            if (postRes.statusCode() >= 400 && postRes.statusCode() != 409) {
                throw new IllegalStateException("No se pudo crear el bucket '" + bucket + "' en Supabase Storage.");
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new IllegalStateException("Error al verificar el bucket de Storage: " + e.getMessage(), e);
        }
    }
}
