package co.superslice;

import co.superslice.types.Engine;
import co.superslice.types.Filament;
import co.superslice.types.Printer;
import co.superslice.types.Process;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** The catalogue. Releases such as {@code bambu-studio@2.6.0+profiles.1} are URL-encoded for you. */
public final class Engines {
    private final Http http;

    Engines(Http http) { this.http = http; }

    public List<Engine> list() {
        return Http.list(http.request("GET", "/v1/engines", null, null, null), Engine.class);
    }

    /** Like {@link #list()}, but also returns retired releases, for a changelog. */
    public List<Engine> listAll() {
        return Http.list(http.request("GET", "/v1/engines", Collections.singletonMap("status", "all"), null, null), Engine.class);
    }

    public List<Printer> printers(String release) {
        return Http.list(http.request("GET", path(release, "printers"), null, null, null), Printer.class);
    }

    public List<Process> processes(String release, String printer) {
        return Http.list(http.request("GET", path(release, "processes"), q(printer), null, null), Process.class);
    }

    public List<Filament> filaments(String release, String printer) {
        return Http.list(http.request("GET", path(release, "filaments"), q(printer), null, null), Filament.class);
    }

    public List<String> plateTypes(String release, String printer) {
        return Http.list(http.request("GET", path(release, "plate-types"), q(printer), null, null), String.class);
    }

    private static String path(String release, String leaf) {
        return "/v1/engines/" + Http.enc(release) + "/" + leaf;
    }

    private static Map<String, String> q(String printer) {
        return Collections.singletonMap("printer", printer);
    }
}
