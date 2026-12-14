package com.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TokenUtil {
    private static final long EXPIRY_SECONDS = 7L * 24 * 60 * 60;
    private static final byte[] SECRET_KEY = initSecret();
    private static final Set<String> REVOKED_TOKENS = ConcurrentHashMap.newKeySet();

    private TokenUtil() {
    }

    private static byte[] initSecret() {
        String envSecret = System.getenv("SKILLSYNC_AUTH_SECRET");
        if (envSecret != null && !envSecret.isBlank()) {
            return envSecret.getBytes(StandardCharsets.UTF_8);
        }
        byte[] generated = new byte[32];
        new SecureRandom().nextBytes(generated);
        return generated;
    }

    public static String issueToken(int userId) {
        long expiresAt = Instant.now().getEpochSecond() + EXPIRY_SECONDS;
        String payload = userId + "." + expiresAt;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return encodedPayload + "." + signature;
    }

    public static Integer verifyToken(String token) {
        if (token == null || token.isBlank() || REVOKED_TOKENS.contains(token)) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            return null;
        }
        String expectedSig = sign(parts[0]);
        if (!MessageDigest.isEqual(
                expectedSig.getBytes(StandardCharsets.UTF_8),
                parts[1].getBytes(StandardCharsets.UTF_8))) {
            return null;
        }
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String[] fields = decoded.split("\\.");
            if (fields.length != 2) {
                return null;
            }
            int userId = Integer.parseInt(fields[0]);
            long expiresAt = Long.parseLong(fields[1]);
            if (Instant.now().getEpochSecond() > expiresAt) {
                return null;
            }
            return userId;
        } catch (Exception e) {
            return null;
        }
    }

    public static void revokeToken(String token) {
        if (token != null && !token.isBlank()) {
            REVOKED_TOKENS.add(token);
        }
    }

    private static String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET_KEY, "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Token signing failed.", e);
        }
    }
}
