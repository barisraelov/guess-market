package guessmarket.client.http;

import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * In-memory cookie store that lasts for the lifetime of one client application instance.
 */
final class SessionCookieJar implements CookieJar {

    private final List<Cookie> cookies = new ArrayList<>();

    @Override
    public synchronized void saveFromResponse(HttpUrl url, List<Cookie> incoming) {
        for (Cookie cookie : incoming) {
            removeByName(cookie.name());
            if (cookie.expiresAt() > System.currentTimeMillis()) {
                cookies.add(cookie);
            }
        }
    }

    @Override
    public synchronized List<Cookie> loadForRequest(HttpUrl url) {
        long now = System.currentTimeMillis();
        List<Cookie> matching = new ArrayList<>();
        Iterator<Cookie> iterator = cookies.iterator();
        while (iterator.hasNext()) {
            Cookie cookie = iterator.next();
            if (cookie.expiresAt() <= now) {
                iterator.remove();
                continue;
            }
            if (cookie.matches(url)) {
                matching.add(cookie);
            }
        }
        return matching;
    }

    private void removeByName(String name) {
        cookies.removeIf(cookie -> cookie.name().equals(name));
    }

    synchronized void clear() {
        cookies.clear();
    }
}
