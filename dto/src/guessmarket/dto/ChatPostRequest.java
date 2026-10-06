package guessmarket.dto;

import java.io.Serializable;

/**
 * JSON body for {@code POST /chat}. Only {@code text} is used. Gson needs a
 * no-argument constructor and a setter.
 */
public final class ChatPostRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String text;

    public ChatPostRequest() {
    }

    public ChatPostRequest(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
