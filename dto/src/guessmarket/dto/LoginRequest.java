package guessmarket.dto;

import java.io.Serializable;

/**
 * JSON body for {@code POST /login}. Gson needs a no-argument constructor and setters.
 */
public final class LoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userName;

    public LoginRequest() {
    }

    public LoginRequest(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
