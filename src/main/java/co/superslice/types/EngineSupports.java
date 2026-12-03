package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class EngineSupports {
    private List<String> types;

    public List<String> getTypes() { return types; }
}
