package guessmarket.dto;

import java.io.Serializable;

/**
 * JSON error body. Messages are English. Immutable after construction.
 */
public final class ErrorResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String error;

    public ErrorResponse() {
    }

    public ErrorResponse(String error) {
        this.error = error;
    }

    public String getError() {
        return error;
    }
}
