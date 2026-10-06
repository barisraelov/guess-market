package guessmarket.client.refresh;

import guessmarket.dto.SnapshotDTO;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Periodic snapshot polling. At most one request is in flight; a tick that arrives while
 * a request is running is skipped. No JavaFX thread hopping is done here.
 */
public final class RefreshScheduler implements AutoCloseable {

    public static final long DEFAULT_PERIOD_MILLIS = 1000L;

    private final Supplier<CompletableFuture<SnapshotDTO>> fetch;
    private final long periodMillis;
    private final ScheduledExecutorService ticks;
    private final AtomicBoolean inFlight = new AtomicBoolean(false);
    private final AtomicLong epoch = new AtomicLong();
    private final Object lock = new Object();

    private volatile boolean running;
    private volatile boolean closed;
    private volatile CompletableFuture<SnapshotDTO> inFlightFuture;
    private ScheduledFuture<?> task;
    private volatile Consumer<SnapshotDTO> onSnapshot = snapshot -> {
    };
    private volatile Consumer<Throwable> onError = error -> {
    };

    public RefreshScheduler(Supplier<CompletableFuture<SnapshotDTO>> fetch) {
        this(fetch, DEFAULT_PERIOD_MILLIS);
    }

    public RefreshScheduler(Supplier<CompletableFuture<SnapshotDTO>> fetch, long periodMillis) {
        this.fetch = fetch;
        this.periodMillis = periodMillis <= 0L ? DEFAULT_PERIOD_MILLIS : periodMillis;
        this.ticks = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "guess-market-refresh");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void setSnapshotListener(Consumer<SnapshotDTO> listener) {
        this.onSnapshot = listener == null ? snapshot -> {
        } : listener;
    }

    public void setErrorListener(Consumer<Throwable> listener) {
        this.onError = listener == null ? error -> {
        } : listener;
    }

    public void start() {
        synchronized (lock) {
            if (closed || running) {
                return;
            }
            running = true;
            long generation = epoch.incrementAndGet();
            task = ticks.scheduleAtFixedRate(() -> tick(generation), 0L, periodMillis, TimeUnit.MILLISECONDS);
        }
    }

    public void stop() {
        CompletableFuture<SnapshotDTO> current;
        synchronized (lock) {
            running = false;
            epoch.incrementAndGet();
            if (task != null) {
                task.cancel(false);
                task = null;
            }
            current = inFlightFuture;
        }
        if (current != null) {
            current.cancel(false);
        }
    }

    public boolean isRunning() {
        return running;
    }

    public boolean hasInFlightRequest() {
        return inFlight.get();
    }

    private void tick(long generation) {
        if (!running || generation != epoch.get()) {
            return;
        }
        if (!inFlight.compareAndSet(false, true)) {
            return;
        }
        try {
            CompletableFuture<SnapshotDTO> future = fetch.get();
            inFlightFuture = future;
            future.whenComplete((snapshot, error) -> {
                if (inFlightFuture == future) {
                    inFlightFuture = null;
                }
                inFlight.set(false);
                if (!running || generation != epoch.get()) {
                    return;
                }
                if (error != null) {
                    Throwable unwrapped = unwrap(error);
                    if (unwrapped instanceof CancellationException) {
                        return;
                    }
                    onError.accept(unwrapped);
                    return;
                }
                onSnapshot.accept(snapshot);
            });
        } catch (RuntimeException ex) {
            inFlight.set(false);
            if (running && generation == epoch.get()) {
                onError.accept(ex);
            }
        }
    }

    private static Throwable unwrap(Throwable error) {
        Throwable current = error;
        while (current.getCause() != null && current != current.getCause()
                && (current instanceof CompletionException || current instanceof ExecutionException)) {
            current = current.getCause();
        }
        return current;
    }

    @Override
    public void close() {
        stop();
        synchronized (lock) {
            closed = true;
        }
        ticks.shutdownNow();
        try {
            ticks.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
