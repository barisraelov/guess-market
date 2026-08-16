package guessmarket.engine.persistence;

import guessmarket.engine.exception.StatePersistenceException;
import guessmarket.engine.model.GuessMarketSystem;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Keeps system snapshots as plain Java serialization, which is enough here because the
 * whole model is already serializable.
 */
public class SerializedSystemStateRepository implements SystemStateRepository {

    private static final String STATE_EXTENSION = ".gm";

    @Override
    public String resolveFullPath(String pathWithoutExtension) {
        String path = pathWithoutExtension == null ? "" : pathWithoutExtension.trim();
        if (path.isEmpty()) {
            throw new StatePersistenceException(
                    "No path was supplied. Please give a full path and file name, without an extension.");
        }
        return path + STATE_EXTENSION;
    }

    @Override
    public String save(GuessMarketSystem system, String pathWithoutExtension) {
        String fullPath = resolveFullPath(pathWithoutExtension);
        Path target = toPath(fullPath);
        createParentFolder(target, fullPath);

        try (OutputStream fileStream = Files.newOutputStream(target);
             ObjectOutputStream out = new ObjectOutputStream(fileStream)) {
            out.writeObject(system);
        } catch (IOException e) {
            throw new StatePersistenceException(
                    "The system state could not be saved to \"" + fullPath + "\": " + reason(e)
                            + ". Please check that the folder exists and is writable.", e);
        }
        return fullPath;
    }

    @Override
    public GuessMarketSystem load(String pathWithoutExtension) {
        String fullPath = resolveFullPath(pathWithoutExtension);
        File file = new File(fullPath);
        if (!file.exists() || file.isDirectory()) {
            throw new StatePersistenceException(
                    "No saved system state was found at \"" + fullPath + "\". "
                            + "Please give the same path and file name you saved with, without an extension.");
        }

        Object restored;
        try (InputStream fileStream = Files.newInputStream(file.toPath());
             ObjectInputStream in = new ObjectInputStream(fileStream)) {
            restored = in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new StatePersistenceException(
                    "The file \"" + fullPath + "\" could not be read as a saved Guess Market state: "
                            + reason(e) + ".", e);
        }

        if (!(restored instanceof GuessMarketSystem)) {
            throw new StatePersistenceException(
                    "The file \"" + fullPath + "\" does not contain a saved Guess Market state.");
        }
        return (GuessMarketSystem) restored;
    }

    private Path toPath(String fullPath) {
        try {
            return Paths.get(fullPath);
        } catch (RuntimeException e) {
            throw new StatePersistenceException("\"" + fullPath + "\" is not a valid file path.", e);
        }
    }

    private void createParentFolder(Path target, String fullPath) {
        Path parent = target.getParent();
        if (parent == null) {
            return;
        }
        try {
            Files.createDirectories(parent);
        } catch (IOException e) {
            throw new StatePersistenceException(
                    "The folder for \"" + fullPath + "\" could not be created: " + reason(e) + ".", e);
        }
    }

    private String reason(Exception e) {
        String message = e.getMessage();
        return message == null || message.isEmpty() ? e.getClass().getSimpleName() : message;
    }
}
