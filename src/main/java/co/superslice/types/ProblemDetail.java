package co.superslice.types;

import java.util.List;

/** Response object. Unknown fields from the API are ignored. */
public class ProblemDetail {
    private String type;
    private String title;
    private Integer status;
    private String code;
    private List<FieldError> errors;

    public String getType() { return type; }
    public String getTitle() { return title; }
    public Integer getStatus() { return status; }
    public String getCode() { return code; }
    public List<FieldError> getErrors() { return errors; }
}
