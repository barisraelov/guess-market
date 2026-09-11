package guessmarket.engine.model;

import guessmarket.engine.exception.UserNotFoundException;
import guessmarket.engine.money.Cents;

import java.io.Serializable;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every user in the system, kept in file order and looked up by normalised name.
 */
public class UserRegistry implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Map<String, User> usersByKey;

    public UserRegistry() {
        this.usersByKey = new LinkedHashMap<>();
    }

    /**
     * Adds a user.
     *
     * @return the user already registered under the same normalised name, or {@code null}
     *         when the name was free - which is how the loader detects a duplicate
     */
    public User add(User user) {
        return usersByKey.putIfAbsent(user.getKey(), user);
    }

    public boolean contains(String name) {
        return usersByKey.containsKey(Names.key(name));
    }

    /** The user with this name, however it happens to be capitalised or padded. */
    public User require(String name) {
        User user = usersByKey.get(Names.key(name));
        if (user == null) {
            throw new UserNotFoundException(Names.display(name));
        }
        return user;
    }

    public User find(String name) {
        return usersByKey.get(Names.key(name));
    }

    public List<User> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(usersByKey.values()));
    }

    public int getUserCount() {
        return usersByKey.size();
    }

    /** Every user's cash added together, for the money conservation checks. */
    public long getTotalCashCents() {
        long total = 0L;
        for (User user : usersByKey.values()) {
            total = Cents.plus(total, user.getCashCents());
        }
        return total;
    }
}
