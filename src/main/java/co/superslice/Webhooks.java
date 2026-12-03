package co.superslice;

import co.superslice.types.WebhookEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Callback signature check. Pass the raw request body, before any JSON parsing. */
public final class Webhooks {
    static final long DEFAULT_TOLERANCE_SECONDS = 300;
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    public static WebhookEvent verify(String secret, String signatureHeader, String rawBody) {
        return verify(secret, signatureHeader, rawBody.getBytes(StandardCharsets.UTF_8), DEFAULT_TOLERANCE_SECONDS);
    }

    public static WebhookEvent verify(String secret, String signatureHeader, byte[] rawBody) {
        return verify(secret, signatureHeader, rawBody, DEFAULT_TOLERANCE_SECONDS);
    }

    public static WebhookEvent verify(String secret, String signatureHeader, byte[] rawBody, long toleranceSeconds) {
        return verify(secret, signatureHeader, rawBody, toleranceSeconds, System.currentTimeMillis() / 1000);
    }

    static WebhookEvent verify(String secret, String header, byte[] rawBody, long tolerance, long now) {
        Long t = null;
        List<String> signatures = new ArrayList<>();
        for (String part : (header == null ? "" : header).split(",")) {
            String[] kv = part.trim().split("=", 2);
            if (kv.length < 2) continue;
            if (kv[0].equals("t") && kv[1].matches("\\d+")) t = Long.parseLong(kv[1]);
            if (kv[0].equals("v1") && !kv[1].isEmpty()) signatures.add(kv[1]);
        }
        if (t == null || signatures.isEmpty()) {
            throw new SignatureVerificationException("missing or malformed Superslice-Signature header");
        }
        if (Math.abs(now - t) > tolerance) {
            throw new SignatureVerificationException("timestamp is outside the tolerance of " + tolerance + " seconds");
        }
        byte[] expected = hex(hmac(secret, t, rawBody)).getBytes(StandardCharsets.UTF_8);
        boolean ok = false;
        for (String s : signatures) {
            // isEqual is constant-time; every candidate is checked
            ok |= MessageDigest.isEqual(s.getBytes(StandardCharsets.UTF_8), expected);
        }
        if (!ok) throw new SignatureVerificationException("no matching signature");
        try {
            return Json.MAPPER.readValue(rawBody, WebhookEvent.class);
        } catch (IOException e) {
            throw new SignatureVerificationException("body is not valid JSON");
        }
    }

    private static byte[] hmac(String secret, long t, byte[] body) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            mac.update((t + ".").getBytes(StandardCharsets.UTF_8));
            return mac.doFinal(body);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String hex(byte[] b) {
        char[] c = new char[b.length * 2];
        for (int i = 0; i < b.length; i++) {
            c[i * 2] = HEX[(b[i] >> 4) & 0xf];
            c[i * 2 + 1] = HEX[b[i] & 0xf];
        }
        return new String(c);
    }
}
