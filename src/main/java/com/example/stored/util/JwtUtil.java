package com.example.stored.util;

import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Component
public class JwtUtil {
    private static final String SECRET = "StoredLuxuryStoreJwtSecretForCourseworkDemo2026";
    private static final long EXPIRY_SECONDS = 60 * 60 * 4;

    public String generateToken(String email, String role) {
        long exp = Instant.now().getEpochSecond() + EXPIRY_SECONDS;
        String header = jsonBase64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = jsonBase64("{\"sub\":\"" + escape(email) + "\",\"role\":\"" + escape(role) + "\",\"exp\":" + exp + "}");
        return header + "." + payload + "." + sign(header + "." + payload);
    }

    public boolean isValid(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;
            if (!sign(parts[0] + "." + parts[1]).equals(parts[2])) return false;
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            long exp = Long.parseLong(value(payload, "exp"));
            return exp > Instant.now().getEpochSecond();
        } catch (Exception e) { return false; }
    }

    public String getEmail(String token) {
        String payload = new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]), StandardCharsets.UTF_8);
        return value(payload, "sub");
    }

    private String jsonBase64(String json) { return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8)); }
    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException("Token signing failed"); }
    }
    private String escape(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\""); }
    private String value(String json, String key) {
        String marker = "\"" + key + "\":";
        int start = json.indexOf(marker) + marker.length();
        if (start < marker.length()) return "";
        if (json.charAt(start) == '\"') {
            int end = json.indexOf('"', start + 1);
            return json.substring(start + 1, end);
        }
        int end = json.indexOf(',', start);
        if (end < 0) end = json.indexOf('}', start);
        return json.substring(start, end);
    }
}
