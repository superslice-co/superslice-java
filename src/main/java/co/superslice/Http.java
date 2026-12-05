package co.superslice;

import co.superslice.types.ProblemDetail;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Request, retry and error mapping. Internal. */
final class Http {
    private final HttpClient client;
    private final String baseUrl;
    private final String apiKey;
    private final Duration timeout;
    private final int maxRetries;
    private final Duration backoffBase;

    Http(String baseUrl, String apiKey, Duration timeout, int maxRetries, Duration backoffBase) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.timeout = timeout;
        this.maxRetries = maxRetries;
        this.backoffBase = backoffBase;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    static String enc(String v) {
        // URLEncoder writes a space as "+", which is wrong in a path; a literal "+" is already %2B.
        return URLEncoder.encode(v, StandardCharsets.UTF_8).replace("+", "%20");
    }

    /** Body of a request: bytes plus a content type. */
    static final class Body {
        final byte[] bytes;
        final String contentType;
        Body(byte[] bytes, String contentType) { this.bytes = bytes; this.contentType = contentType; }
    }

    static Body json(Object value) {
        try {
            return new Body(Json.MAPPER.writeValueAsBytes(value), "application/json");
        } catch (IOException e) {
            throw new SupersliceException("could not encode request: " + e.getMessage(), e);
        }
    }

    static Body multipart(Map<String, String> fields, String fileField, String filename, byte[] file) {
        String boundary = "superslice-" + UUID.randomUUID();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            for (Map.Entry<String, String> f : fields.entrySet()) {
                String ct = f.getKey().equals("request") ? "Content-Type: application/json\r\n" : "";
                out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + f.getKey() + "\"\r\n"
                        + ct + "\r\n").getBytes(StandardCharsets.UTF_8));
                out.write(f.getValue().getBytes(StandardCharsets.UTF_8));
                out.write("\r\n".getBytes(StandardCharsets.UTF_8));
            }
            String safe = filename.replace("\"", "%22").replace("\r", "").replace("\n", "");
            out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + fileField
                    + "\"; filename=\"" + safe + "\"\r\nContent-Type: application/octet-stream\r\n\r\n")
                    .getBytes(StandardCharsets.UTF_8));
            out.write(file);
            out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return new Body(out.toByteArray(), "multipart/form-data; boundary=" + boundary);
    }

    /** Returns the parsed JSON body, or null for an empty body (204). */
    JsonNode request(String method, String path, Map<String, String> query, Body body, String idempotencyKey) {
        StringBuilder url = new StringBuilder(baseUrl).append(path);
        if (query != null && !query.isEmpty()) {
            char sep = '?';
            for (Map.Entry<String, String> q : query.entrySet()) {
                if (q.getValue() == null) continue;
                url.append(sep).append(enc(q.getKey())).append('=').append(enc(q.getValue()));
                sep = '&';
            }
        }
        // A retried POST could create a second object, so POSTs retry only with an idempotency key.
        boolean retryable = !method.equals("POST") || idempotencyKey != null;
        int attempt = 0;
        while (true) {
            HttpRequest.Builder rb = HttpRequest.newBuilder(URI.create(url.toString()))
                    .timeout(timeout)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("User-Agent", "superslice-java/" + Superslice.VERSION)
                    .header("Accept", "application/json");
            if (idempotencyKey != null) rb.header("Idempotency-Key", idempotencyKey);
            if (body != null) {
                rb.header("Content-Type", body.contentType);
                rb.method(method, HttpRequest.BodyPublishers.ofByteArray(body.bytes));
            } else {
                rb.method(method, HttpRequest.BodyPublishers.noBody());
            }
            HttpResponse<byte[]> res;
            try {
                res = client.send(rb.build(), HttpResponse.BodyHandlers.ofByteArray());
            } catch (IOException e) {
                if (retryable && attempt < maxRetries) {
                    sleep(backoff(attempt++));
                    continue;
                }
                if (e instanceof HttpTimeoutException) {
                    throw new SupersliceTimeoutException("request timed out after " + timeout, e);
                }
                throw new SupersliceConnectionException("could not reach " + baseUrl + ": " + e.getMessage(), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new SupersliceException("interrupted", e);
            }
            int status = res.statusCode();
            if (status >= 200 && status < 300) {
                if (res.body().length == 0) return null;
                try {
                    return Json.MAPPER.readTree(res.body());
                } catch (IOException e) {
                    throw new SupersliceException("invalid JSON in response", e);
                }
            }
            Double retryAfter = retryAfter(res);
            if (retryable && attempt < maxRetries) {
                if (status == 429) {
                    attempt++;
                    sleep(retryAfter != null ? retryAfter : 1.0);
                    continue;
                }
                if (status >= 500) {
                    sleep(backoff(attempt++));
                    continue;
                }
            }
            throw error(status, new String(res.body(), StandardCharsets.UTF_8), retryAfter);
        }
    }

    private double backoff(int attempt) {
        return backoffBase.toNanos() / 1e9 * Math.pow(2, attempt);
    }

    private static Double retryAfter(HttpResponse<?> res) {
        return res.headers().firstValue("Retry-After").map(v -> {
            try {
                return Math.max(0, Double.parseDouble(v.trim()));
            } catch (NumberFormatException e) {
                return null;
            }
        }).orElse(null);
    }

    private static void sleep(double seconds) {
        try {
            Thread.sleep((long) (seconds * 1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SupersliceException("interrupted", e);
        }
    }

    static SupersliceException error(int status, String raw, Double retryAfter) {
        ProblemDetail p = null;
        try {
            p = Json.MAPPER.readValue(raw, ProblemDetail.class);
        } catch (IOException | RuntimeException ignored) {
            // not problem+json: fall back to the status alone
        }
        String title = p != null && p.getTitle() != null ? p.getTitle() : "HTTP " + status;
        String code = p != null ? p.getCode() : null;
        String msg = title + (code != null ? " (" + code + ")" : "") + " [" + status + "]";
        if (p != null && p.getErrors() != null && !p.getErrors().isEmpty()) {
            Map<String, String> m = new LinkedHashMap<>();
            p.getErrors().forEach(e -> m.put(e.getPath(), e.getMessage()));
            msg += " " + m;
        }
        java.util.List<co.superslice.types.FieldError> errs = p != null ? p.getErrors() : null;
        switch (status) {
            case 401: return new AuthenticationException(msg, status, code, title, errs, retryAfter, raw, null);
            case 402: return new PlanLimitException(msg, status, code, title, errs, retryAfter, raw, null);
            case 403: return new PermissionException(msg, status, code, title, errs, retryAfter, raw, null);
            case 404: return new NotFoundException(msg, status, code, title, errs, retryAfter, raw, null);
            case 409: return new ConflictException(msg, status, code, title, errs, retryAfter, raw, null);
            case 410: return new RetiredException(msg, status, code, title, errs, retryAfter, raw, null);
            case 429: return new RateLimitException(msg, status, code, title, errs, retryAfter, raw, null);
            case 400: case 413: case 422:
                return new InvalidRequestException(msg, status, code, title, errs, retryAfter, raw, null);
            default:
                if (status >= 500) return new ServerException(msg, status, code, title, errs, retryAfter, raw, null);
                return new SupersliceException(msg, status, code, title, errs, retryAfter, raw, null);
        }
    }

    static <T> java.util.List<T> list(JsonNode n, Class<T> type) {
        return Json.MAPPER.convertValue(n.get("data"),
                Json.MAPPER.getTypeFactory().constructCollectionType(java.util.List.class, type));
    }

    static <T> T convert(JsonNode n, Class<T> type) {
        return Json.MAPPER.convertValue(n, type);
    }
}
