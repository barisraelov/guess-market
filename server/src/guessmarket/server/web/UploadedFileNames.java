package guessmarket.server.web;

/**
 * Display-only basename for an uploaded events file. Never used to build a
 * {@code File} or {@code Path} or to touch the filesystem.
 */
final class UploadedFileNames {

    static final String FALLBACK = "events.xml";

    private UploadedFileNames() {
    }

    static String displayBasename(String submitted) {
        if (submitted == null) {
            return FALLBACK;
        }
        String name = submitted.trim().replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.replace("\0", "").trim();
        if (name.isEmpty() || ".".equals(name) || "..".equals(name) || name.contains("..")) {
            return FALLBACK;
        }
        return name;
    }
}
