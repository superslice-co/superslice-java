package co.superslice;

import static org.junit.jupiter.api.Assertions.*;

import co.superslice.types.WebhookEvent;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

class WebhooksTest {
    static final String SECRET = "whsec_test";
    static final String BODY = "{\"event\":\"slice.completed\",\"event_id\":\"evt_1\",\"created_at\":\"2026-12-03T10:00:04Z\","
            + "\"data\":{\"id\":\"job_1\",\"status\":\"succeeded\",\"result\":{\"print_time_s\":60,\"filament_g\":1.5}}}";
    static final long NOW = 1_763_028_004L;

    static String sig(String secret, long t, String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] d = mac.doFinal((t + "." + body).getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : d) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    static WebhookEvent verify(String header, String body) {
        return Webhooks.verify(SECRET, header, body.getBytes(StandardCharsets.UTF_8), 300, NOW);
    }

    @Test void validSignatureReturnsEvent() throws Exception {
        WebhookEvent e = verify("t=" + NOW + ",v1=" + sig(SECRET, NOW, BODY), BODY);
        assertEquals("slice.completed", e.getEvent());
        assertEquals("evt_1", e.getEventId());
        assertEquals(60L, e.slice().getResult().getPrintTimeS());
    }

    @Test void tamperedBodyFails() throws Exception {
        String h = "t=" + NOW + ",v1=" + sig(SECRET, NOW, BODY);
        assertThrows(SignatureVerificationException.class, () -> verify(h, BODY.replace("60", "61")));
    }

    @Test void wrongSecretFails() throws Exception {
        String h = "t=" + NOW + ",v1=" + sig("other", NOW, BODY);
        assertThrows(SignatureVerificationException.class, () -> verify(h, BODY));
    }

    @Test void oldTimestampFails() throws Exception {
        long old = NOW - 301;
        String h = "t=" + old + ",v1=" + sig(SECRET, old, BODY);
        assertThrows(SignatureVerificationException.class, () -> verify(h, BODY));
        long edge = NOW - 300;
        assertNotNull(verify("t=" + edge + ",v1=" + sig(SECRET, edge, BODY), BODY));
    }

    @Test void futureTimestampFails() throws Exception {
        long future = NOW + 301;
        assertThrows(SignatureVerificationException.class,
                () -> verify("t=" + future + ",v1=" + sig(SECRET, future, BODY), BODY));
    }

    @Test void anyOfTwoV1ValuesMatches() throws Exception {
        String h = "t=" + NOW + ",v1=" + "0".repeat(64) + ",v1=" + sig(SECRET, NOW, BODY);
        assertNotNull(verify(h, BODY));
        String h2 = "t=" + NOW + ",v1=" + sig(SECRET, NOW, BODY) + ", v1=" + "0".repeat(64);
        assertNotNull(verify(h2, BODY));
    }

    @Test void malformedHeadersFail() {
        for (String h : new String[] {null, "", "v1=abc", "t=" + NOW, "t=abc,v1=abc", "garbage"}) {
            assertThrows(SignatureVerificationException.class, () -> verify(h, BODY), String.valueOf(h));
        }
    }

    @Test void publicOverloadUsesTheClock() throws Exception {
        long now = System.currentTimeMillis() / 1000;
        assertNotNull(Webhooks.verify(SECRET, "t=" + now + ",v1=" + sig(SECRET, now, BODY), BODY));
        assertThrows(SignatureVerificationException.class,
                () -> Webhooks.verify(SECRET, "t=" + (now - 1000) + ",v1=" + sig(SECRET, now - 1000, BODY), BODY));
    }
}
