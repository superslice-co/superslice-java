package co.superslice;

import static org.junit.jupiter.api.Assertions.*;

import co.superslice.MockServer.Res;
import co.superslice.types.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SupersliceTest {
    MockServer mock;
    Superslice client;

    static String slice(String id, String status) {
        return "{\"id\":\"" + id + "\",\"status\":\"" + status + "\",\"model\":{\"id\":\"mdl_1\",\"filename\":\"cube.stl\",\"bytes\":1207},"
                + "\"engine\":{\"release\":\"r\",\"slicer\":\"bambu-studio\",\"version\":\"2\",\"profiles\":\"1\"},"
                + "\"preset\":{\"printer\":\"p\",\"process\":\"q\",\"filament\":\"f\",\"plate\":null},\"overrides\":{},"
                + "\"result\":null,\"error\":null,\"price\":null,\"settings_source\":null,\"paired_slice\":null,"
                + "\"metadata\":null,\"created_at\":\"2026-12-03T10:00:00Z\",\"finished_at\":null,\"future_field\":42}";
    }

    static SliceParams fileParams() {
        return SliceParams.builder().slicer("bambu-studio").printer("A1").process("0.20mm").filament("PLA")
                .file("cube.stl", "solid cube\nendsolid".getBytes(StandardCharsets.UTF_8)).build();
    }

    @BeforeEach void up() throws Exception { mock = new MockServer(); client = mock.client(); }
    @AfterEach void down() { mock.close(); }

    @Test void missingKeyFailsAtConstruction() {
        // only meaningful when the variable is unset, which is true in CI and the container
        if (System.getenv("SUPERSLICE_API_KEY") == null) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Superslice.builder().build());
            assertTrue(e.getMessage().contains("SUPERSLICE_API_KEY"));
        }
    }

    @Test void sendsAuthAndUserAgentAndIgnoresUnknownFields() {
        mock.reply(200, slice("job_1", "queued"));
        Slice s = client.slices().get("job_1");
        assertEquals("job_1", s.getId());
        assertEquals("Bearer test-key", mock.last().headers.get("authorization"));
        assertEquals("superslice-java/" + Superslice.VERSION, mock.last().headers.get("user-agent"));
        assertEquals("/v1/slices/job_1", mock.last().rawPath);
    }

    @Test void multipartHasFileAndRequestParts() {
        mock.reply(202, slice("job_1", "queued"));
        client.slices().create(fileParams(), "key-1");
        MockServer.Req r = mock.last();
        assertTrue(r.headers.get("content-type").startsWith("multipart/form-data; boundary="));
        assertEquals("key-1", r.headers.get("idempotency-key"));
        String b = r.bodyText();
        assertTrue(b.contains("name=\"file\"; filename=\"cube.stl\""));
        assertTrue(b.contains("solid cube\nendsolid"));
        assertTrue(b.contains("name=\"request\""));
        assertTrue(b.contains("Content-Type: application/json"));
        assertTrue(b.contains("{\"slicer\":\"bambu-studio\",\"printer\":\"A1\",\"process\":\"0.20mm\",\"filament\":\"PLA\"}"));
        assertFalse(b.contains("\"model\""));
    }

    @Test void jsonBodyForModelIdAndUrlAndPresetRef() {
        mock.reply(202, slice("a", "queued")).reply(202, slice("b", "awaiting_model"));
        client.slices().create(SliceParams.builder().slicer("prusa-slicer").printer("p").processPreset("pst_1")
                .filament("f").modelId("mdl_9").supports(true, "normal", true).build());
        assertEquals("application/json", mock.last().headers.get("content-type"));
        assertTrue(mock.last().bodyText().contains("\"process\":{\"preset_id\":\"pst_1\"}"));
        assertTrue(mock.last().bodyText().contains("\"model\":{\"id\":\"mdl_9\"}"));
        assertTrue(mock.last().bodyText().contains("\"supports\":{\"enabled\":true,\"type\":\"normal\",\"build_plate_only\":true}"));
        client.slices().create(SliceParams.builder().slicer("prusa-slicer").printer("p").process("q").filament("f")
                .modelUrl("https://x.test/a", "a.stl").build());
        assertTrue(mock.last().bodyText().contains("\"model\":{\"source_url\":\"https://x.test/a\",\"filename\":\"a.stl\"}"));
    }

    @Test void paramsNeedAModel() {
        assertThrows(IllegalArgumentException.class, () ->
                SliceParams.builder().slicer("s").printer("p").process("q").filament("f").build());
    }

    @Test void releaseWithAtAndPlusIsEncoded() {
        mock.reply(200, "{\"data\":[{\"name\":\"A1\",\"printer_model\":null,\"plate_types\":[\"Textured PEI\"],\"default_process\":null,\"default_filament\":null,\"unsupported\":null}]}")
                .reply(200, "{\"data\":[{\"name\":\"0.20mm Standard\",\"vendor\":\"BBL\"}]}")
                .reply(200, "{\"data\":[\"Cool Plate\"]}");
        List<Printer> pr = client.engines().printers("bambu-studio@2.6.0+profiles.1");
        assertEquals("/v1/engines/bambu-studio%402.6.0%2Bprofiles.1/printers", mock.last().rawPath);
        assertEquals("Textured PEI", pr.get(0).getPlateTypes().get(0));
        client.engines().processes("bambu-studio@2.6.0+profiles.1", "Bambu Lab A1 0.4 nozzle");
        assertEquals("printer=Bambu%20Lab%20A1%200.4%20nozzle", mock.last().query);
        assertEquals(List.of("Cool Plate"), client.engines().plateTypes("r", "A1+B"));
        assertEquals("printer=A1%2BB", mock.last().query);
    }

    @Test void problemJsonMapsToEachErrorClass() {
        int[] statuses = {400, 413, 401, 402, 403, 404, 409, 410, 429, 503};
        Class<?>[] classes = {InvalidRequestException.class, InvalidRequestException.class, AuthenticationException.class,
                PlanLimitException.class, PermissionException.class, NotFoundException.class, ConflictException.class,
                RetiredException.class, RateLimitException.class, ServerException.class};
        Superslice c = Superslice.builder().apiKey("k").baseUrl(mock.url()).maxRetries(0).build();
        for (int i = 0; i < statuses.length; i++) {
            String body = "{\"type\":\"https://docs.superslice.co/errors#x\",\"title\":\"T\",\"status\":" + statuses[i]
                    + ",\"code\":\"c_" + statuses[i] + "\",\"errors\":[{\"path\":\"printer\",\"message\":\"bad\"}]}";
            mock.reply(new Res(statuses[i], body).header("Content-Type", "application/problem+json").header("Retry-After", "7"));
            SupersliceException e = assertThrows(SupersliceException.class, () -> c.slices().get("x"));
            assertEquals(classes[i], e.getClass(), "status " + statuses[i]);
            assertEquals(statuses[i], e.getStatus());
            assertEquals("c_" + statuses[i], e.getCode());
            assertEquals("T", e.getTitle());
            assertEquals("printer", e.getErrors().get(0).getPath());
            assertEquals(7.0, e.getRetryAfter());
            assertTrue(e.getBody().contains("c_" + statuses[i]));
        }
    }

    @Test void nonJsonErrorBodyStillMaps() {
        Superslice c = Superslice.builder().apiKey("k").baseUrl(mock.url()).maxRetries(0).build();
        mock.reply(404, "<html>nope</html>");
        NotFoundException e = assertThrows(NotFoundException.class, () -> c.slices().get("x"));
        assertEquals(404, e.getStatus());
    }

    @Test void connectionErrorIsWrapped() throws Exception {
        String url = mock.url();
        mock.close();
        Superslice c = Superslice.builder().apiKey("k").baseUrl(url).maxRetries(0).build();
        assertThrows(SupersliceConnectionException.class, () -> c.slices().get("x"));
    }

    @Test void retries429HonouringRetryAfter() {
        mock.reply(new Res(429, "{\"type\":\"t\",\"title\":\"slow\",\"status\":429,\"code\":\"rate_limited\"}").header("Retry-After", "1"))
                .reply(200, slice("job_1", "queued"));
        long t0 = System.nanoTime();
        Slice s = client.slices().get("job_1");
        long ms = (System.nanoTime() - t0) / 1_000_000;
        assertEquals("job_1", s.getId());
        assertEquals(2, mock.requests.size());
        assertTrue(ms >= 950, "waited " + ms + " ms");
    }

    @Test void retries5xxThenGivesUpAfterMaxRetries() {
        mock.reply(502, "{}").reply(500, "{}").reply(503, "{\"title\":\"down\",\"status\":503,\"code\":\"internal_error\",\"type\":\"t\"}");
        assertThrows(ServerException.class, () -> client.slices().get("x"));
        assertEquals(3, mock.requests.size());
    }

    @Test void postSlicesIsNotRetriedWithoutIdempotencyKey() {
        mock.reply(503, "{}").reply(202, slice("job_1", "queued"));
        assertThrows(ServerException.class, () -> client.slices().create(fileParams()));
        assertEquals(1, mock.requests.size());
    }

    @Test void postSlicesIsRetriedWithIdempotencyKey() {
        mock.reply(503, "{}").reply(202, slice("job_1", "queued"));
        Slice s = client.slices().create(fileParams(), "k");
        assertEquals("job_1", s.getId());
        assertEquals(2, mock.requests.size());
        assertEquals("k", mock.requests.get(0).headers.get("idempotency-key"));
        assertEquals("k", mock.requests.get(1).headers.get("idempotency-key"));
    }

    @Test void deleteRetriesFreely() {
        mock.reply(500, "{}").reply(204, "");
        client.presets().delete("pst_1");
        assertEquals(2, mock.requests.size());
        assertEquals("DELETE", mock.last().method);
    }

    @Test void paginationIteratorFollowsCursor() {
        mock.reply(200, "{\"data\":[" + slice("a", "queued") + "," + slice("b", "queued") + "],\"next_cursor\":\"c1\"}")
                .reply(200, "{\"data\":[" + slice("c", "queued") + "],\"next_cursor\":null}");
        List<String> ids = new ArrayList<>();
        for (Slice s : client.slices().listAll(2)) ids.add(s.getId());
        assertEquals(List.of("a", "b", "c"), ids);
        assertEquals("limit=2", mock.requests.get(0).query);
        assertEquals("limit=2&cursor=c1", mock.requests.get(1).query);
    }

    @Test void paginationHandlesEmptyList() {
        mock.reply(200, "{\"data\":[],\"next_cursor\":null}");
        assertFalse(client.slices().listAll().iterator().hasNext());
    }

    @Test void waitPollsUntilDoneAndReturnsFailedWithoutThrowing() {
        mock.reply(200, slice("j", "queued")).reply(200, slice("j", "processing"))
                .reply(200, slice("j", "failed").replace("\"error\":null", "\"error\":{\"code\":\"internal_error\",\"message\":\"boom\"}"));
        Slice s = client.slices().wait("j", Duration.ofMillis(5), Duration.ofSeconds(5));
        assertEquals("failed", s.getStatus());
        assertEquals("internal_error", s.getError().getCode());
        assertEquals(3, mock.requests.size());
    }

    @Test void waitTimesOut() {
        for (int i = 0; i < 50; i++) mock.reply(200, slice("j", "queued"));
        assertThrows(SupersliceTimeoutException.class,
                () -> client.slices().wait("j", Duration.ofMillis(10), Duration.ofMillis(100)));
    }

    @Test void resultAndPriceParse() {
        String json = slice("j", "succeeded").replace("\"result\":null",
                "\"result\":{\"print_time_s\":3600,\"model_time_s\":null,\"silent_time_s\":null,\"filament_g\":12.5,\"filament_mm\":4000.1,"
                        + "\"support\":{\"enabled\":false,\"type\":null,\"build_plate_only\":null,\"filament_g\":null,\"print_time_s\":null},\"plates\":[],\"applied\":{\"a\":\"b\"}}")
                .replace("\"price\":null", "\"price\":{\"currency\":\"USD\",\"total_minor\":1250,\"lines\":[{\"name\":\"Filament\",\"basis\":\"gram\",\"amount\":\"0.1\",\"amount_minor\":125}],\"minimum_adjustment_minor\":0}");
        mock.reply(200, json);
        Slice s = client.slices().get("j");
        assertEquals(3600L, s.getResult().getPrintTimeS());
        assertEquals(12.5, s.getResult().getFilamentG());
        assertEquals(1250L, s.getPrice().getTotalMinor());
        assertEquals("gram", s.getPrice().getLines().get(0).getBasis());
    }

    @Test void presetsCreateMultipartAndPricingRoundTrip() {
        mock.reply(201, "{\"data\":[]}").reply(200, "{\"data\":null}")
                .reply(200, "{\"data\":{\"enabled\":true,\"currency\":\"USD\",\"minimum\":\"2\",\"lines\":[],\"updated_at\":\"x\"}}");
        client.presets().create("p.json", "{}".getBytes(StandardCharsets.UTF_8), "bambu-studio");
        assertTrue(mock.last().bodyText().contains("name=\"slicer\""));
        assertTrue(mock.last().bodyText().contains("name=\"file\"; filename=\"p.json\""));
        assertNull(client.pricing().get());
        PricingRules r = client.pricing().set(new PricingParams(true, "USD", "2",
                List.of(new PricingParams.Line("Filament", "gram", "0.1",
                        List.of(PricingParams.Variation.byName("filament", "bambu-studio", "Bambu PLA Basic", "0.2"),
                                PricingParams.Variation.supports(true, "0.3"))))));
        assertEquals("PUT", mock.last().method);
        assertTrue(mock.last().bodyText().contains("\"variations\":[{\"kind\":\"filament\",\"slicer\":\"bambu-studio\",\"preset\":\"Bambu PLA Basic\",\"amount\":\"0.2\"},"
                + "{\"kind\":\"supports\",\"value\":\"on\",\"amount\":\"0.3\"}]"));
        assertEquals("USD", r.getCurrency());
    }

    @Test void slicersUpdateSendsPut() {
        mock.reply(200, "{\"slicer\":\"bambu-studio\",\"mode\":\"pick\",\"engine_releases\":[\"r1\"],\"default_engine_release\":\"r1\","
            + "\"versions\":[{\"app_version\":\"02.09.01.70\",\"presets\":\"latest\",\"engine_release\":\"r1\"}]}");
        Slicer s = client.slicers().update("bambu-studio", "pick", List.of(SlicerVersionChoice.latest("02.09.01.70")));
        assertEquals("PUT", mock.last().method);
        assertEquals("/v1/slicers/bambu-studio", mock.last().rawPath);
        assertEquals("{\"mode\":\"pick\",\"versions\":[{\"app_version\":\"02.09.01.70\",\"presets\":\"latest\"}]}", mock.last().bodyText());
        assertEquals("r1", s.getDefaultEngineRelease());
        assertEquals("r1", s.getVersions().get(0).getEngineRelease());
    }
}
