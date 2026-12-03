package co.superslice;

import co.superslice.types.Slice;
import co.superslice.types.SliceList;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public final class Slices {
    private final Http http;

    Slices(Http http) { this.http = http; }

    /** Create a slice. Without an idempotency key the request is never retried. */
    public Slice create(SliceParams params) { return create(params, null); }

    public Slice create(SliceParams params, String idempotencyKey) {
        Http.Body body;
        if (params.hasFile()) {
            Map<String, String> fields = new LinkedHashMap<>();
            try {
                fields.put("request", Json.MAPPER.writeValueAsString(params.toMap(false)));
            } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
                throw new SupersliceException("could not encode request: " + e.getMessage(), e);
            }
            body = Http.multipart(fields, "file", params.fileName(), params.fileBytes());
        } else {
            body = Http.json(params.toMap(true));
        }
        return Http.convert(http.request("POST", "/v1/slices", null, body, idempotencyKey), Slice.class);
    }

    public Slice get(String id) {
        return Http.convert(http.request("GET", "/v1/slices/" + Http.enc(id), null, null, null), Slice.class);
    }

    public SliceList list() { return list(null, null); }

    /** One page. Pass the previous page's nextCursor to continue. Either argument may be null. */
    public SliceList list(Integer limit, String cursor) {
        Map<String, String> q = new LinkedHashMap<>();
        if (limit != null) q.put("limit", String.valueOf(limit));
        if (cursor != null) q.put("cursor", cursor);
        return Http.convert(http.request("GET", "/v1/slices", q, null, null), SliceList.class);
    }

    /** Every slice, newest first, fetching pages as you iterate. */
    public Iterable<Slice> listAll() { return listAll(null); }

    public Iterable<Slice> listAll(Integer pageSize) {
        return () -> new Iterator<Slice>() {
            private SliceList page;
            private int i;
            private boolean started;

            private void advance() {
                while (!started || (i >= page.getData().size() && page.getNextCursor() != null)) {
                    page = list(pageSize, started ? page.getNextCursor() : null);
                    started = true;
                    i = 0;
                }
            }

            @Override public boolean hasNext() {
                advance();
                return i < page.getData().size();
            }

            @Override public Slice next() {
                if (!hasNext()) throw new NoSuchElementException();
                return page.getData().get(i++);
            }
        };
    }

    /** Poll every 2 seconds for up to 10 minutes. */
    public Slice wait(String id) { return wait(id, Duration.ofSeconds(2), Duration.ofMinutes(10)); }

    /**
     * Poll until the slice is succeeded or failed and return it. A failed slice is returned, not
     * thrown: read its {@code error}. Throws {@link SupersliceTimeoutException} when time runs out.
     */
    public Slice wait(String id, Duration interval, Duration timeout) {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (true) {
            Slice s = get(id);
            if ("succeeded".equals(s.getStatus()) || "failed".equals(s.getStatus())) return s;
            long left = deadline - System.nanoTime();
            if (left <= 0) {
                throw new SupersliceTimeoutException("slice " + id + " still " + s.getStatus() + " after " + timeout, null);
            }
            try {
                Thread.sleep(Math.min(interval.toMillis(), Math.max(1, left / 1_000_000)));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new SupersliceException("interrupted", e);
            }
        }
    }
}
