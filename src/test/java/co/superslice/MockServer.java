package co.superslice;

import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/** Records every request and answers from a queue of canned responses. */
final class MockServer implements AutoCloseable {
    static final class Req {
        String method, rawPath, query;
        Map<String, String> headers = new LinkedHashMap<>();
        byte[] body;
        String bodyText() { return new String(body, StandardCharsets.UTF_8); }
    }

    static final class Res {
        final int status; final String body; final Map<String, String> headers = new LinkedHashMap<>();
        Res(int status, String body) { this.status = status; this.body = body; }
        Res header(String k, String v) { headers.put(k, v); return this; }
    }

    final List<Req> requests = Collections.synchronizedList(new ArrayList<>());
    private final Queue<Res> queue = new LinkedList<>();
    private final HttpServer server;

    MockServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ex -> {
            Req r = new Req();
            r.method = ex.getRequestMethod();
            r.rawPath = ex.getRequestURI().getRawPath();
            r.query = ex.getRequestURI().getRawQuery();
            ex.getRequestHeaders().forEach((k, v) -> r.headers.put(k.toLowerCase(), v.get(0)));
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            ex.getRequestBody().transferTo(bo);
            r.body = bo.toByteArray();
            requests.add(r);
            Res res;
            synchronized (queue) { res = queue.isEmpty() ? new Res(500, "{}") : queue.poll(); }
            byte[] out = res.body.getBytes(StandardCharsets.UTF_8);
            res.headers.forEach((k, v) -> ex.getResponseHeaders().add(k, v));
            if (!res.headers.containsKey("Content-Type")) ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(res.status, out.length == 0 ? -1 : out.length);
            if (out.length > 0) ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
    }

    MockServer reply(int status, String body) { synchronized (queue) { queue.add(new Res(status, body)); } return this; }
    MockServer reply(Res r) { synchronized (queue) { queue.add(r); } return this; }

    String url() { return "http://127.0.0.1:" + server.getAddress().getPort(); }

    Superslice client() {
        return Superslice.builder().apiKey("test-key").baseUrl(url()).backoffBase(java.time.Duration.ofMillis(5)).build();
    }

    Req last() { return requests.get(requests.size() - 1); }

    @Override public void close() { server.stop(0); }
}
