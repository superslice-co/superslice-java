package co.superslice;

import co.superslice.types.Model;

public final class Models {
    private final Http http;

    Models(Http http) { this.http = http; }

    public Model get(String id) {
        return Http.convert(http.request("GET", "/v1/models/" + Http.enc(id), null, null, null), Model.class);
    }

    public Model delete(String id) {
        return Http.convert(http.request("DELETE", "/v1/models/" + Http.enc(id), null, null, null), Model.class);
    }
}
