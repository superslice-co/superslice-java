package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class SliceList {
    private List<Slice> data;
    private String nextCursor;

    public List<Slice> getData() { return data; }
    public String getNextCursor() { return nextCursor; }
}
