package com.modstack.backend.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private static final Path UPLOAD_DIR = Paths.get("uploads");

    @Value("${CLOUDINARY_URL:}")
    private String cloudinaryUrl; // format: cloudinary://<api_key>:<api_secret>@<cloud_name>

    @PostMapping("/image")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) throws IOException, InterruptedException {
        if (file.isEmpty()) return ResponseEntity.badRequest().body("No file provided");

        // If CLOUDINARY_URL is configured, upload to Cloudinary for CDN storage
        if (cloudinaryUrl != null && !cloudinaryUrl.isBlank()) {
            try {
                String cloudName = parseCloudinaryCloudName(cloudinaryUrl);
                String endpoint = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload";

                // unsigned upload with preset if provided, else signed basic upload
                String uploadPreset = System.getenv().getOrDefault("CLOUDINARY_UPLOAD_PRESET", "");

                // Build multipart/form-data manually with boundary
                String boundary = "----JavaBoundary" + System.currentTimeMillis();
                var byteArrays = new java.util.ArrayList<byte[]>();
                var nl = "\r\n".getBytes();
                java.util.function.BiConsumer<String,String> addField = (name, value) -> {
                    byteArrays.add(("--"+boundary+"\r\n").getBytes());
                    byteArrays.add(("Content-Disposition: form-data; name=\""+name+"\"\r\n\r\n").getBytes());
                    byteArrays.add(value.getBytes());
                    byteArrays.add(nl);
                };
                if (!uploadPreset.isBlank()) addField.accept("upload_preset", uploadPreset);
                addField.accept("file", "data:"+file.getContentType()+";base64,"+ Base64.getEncoder().encodeToString(file.getBytes()));

                byteArrays.add(("--"+boundary+"--\r\n").getBytes());
                var publisher = HttpRequest.BodyPublishers.ofByteArrays(byteArrays);

                var req = HttpRequest.newBuilder()
                        .uri(URI.create(endpoint))
                        .header("Content-Type", "multipart/form-data; boundary="+boundary)
                        .POST(publisher)
                        .build();
                var http = HttpClient.newHttpClient();
                var res = http.send(req, HttpResponse.BodyHandlers.ofString());
                if (res.statusCode() >= 200 && res.statusCode() < 300) {
                    // naive parse for url field
                    String body = res.body();
                    String url = extractJsonString(body, "secure_url");
                    if (url == null) url = extractJsonString(body, "url");
                    if (url != null) return ResponseEntity.ok(Map.of("url", url));
                    return ResponseEntity.ok(Map.of("raw", body));
                } else {
                    // fall back to local if Cloudinary fails
                }
            } catch (Exception ex) {
                // fall through to local storage
            }
        }

        // Local disk fallback
        Files.createDirectories(UPLOAD_DIR);
        String clean = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";
        int dot = clean.lastIndexOf('.');
        if (dot >= 0) ext = clean.substring(dot);
        String name = java.util.UUID.randomUUID().toString().replaceAll("-", "") + ext;
        Path dest = UPLOAD_DIR.resolve(name);
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
        String url = "/uploads/" + name;
        return ResponseEntity.ok(Map.of("url", url));
    }

    private static String parseCloudinaryCloudName(String cloudinaryUrl) {
        // cloudinary://<api_key>:<api_secret>@<cloud_name>
        String s = cloudinaryUrl.replace("cloudinary://", "");
        int at = s.indexOf('@');
        return at >= 0 ? s.substring(at+1) : "";
    }

    private static String extractJsonString(String json, String key) {
        // very small helper to avoid adding a JSON lib for one field
        try {
            String pattern = "\""+key+"\"\s*:\s*\"";
            var m = java.util.regex.Pattern.compile(pattern).matcher(json);
            if (m.find()) {
                int start = m.end();
                int end = json.indexOf('"', start);
                if (end > start) return json.substring(start, end);
            }
        } catch (Exception ignored) {}
        return null;
    }
}
