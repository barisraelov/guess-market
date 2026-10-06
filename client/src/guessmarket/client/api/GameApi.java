package guessmarket.client.api;

import guessmarket.client.http.HttpJsonClient;
import guessmarket.client.refresh.ChatRefreshScheduler;
import guessmarket.client.refresh.RefreshScheduler;
import guessmarket.dto.ChatDeltaDTO;
import guessmarket.dto.ChatLimits;
import guessmarket.dto.ChatMessageDTO;
import guessmarket.dto.ChatPostRequest;
import guessmarket.dto.CloseRequest;
import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.DepositRequest;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.LoginRequest;
import guessmarket.dto.LmsrBuyRequest;
import guessmarket.dto.OpenResultDTO;
import guessmarket.dto.OrderResultDTO;
import guessmarket.dto.PlaceOrderRequest;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.dto.SideDTO;
import guessmarket.dto.SnapshotDTO;
import guessmarket.dto.UploadResultDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserNameLimits;
import guessmarket.dto.UserSummaryDTO;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Asynchronous Guess Market HTTP API. Every public method returns a
 * {@link CompletableFuture} and performs I/O only on the client executors.
 */
public final class GameApi implements AutoCloseable {

    public static final String DEFAULT_BASE_URL = HttpJsonClient.DEFAULT_BASE_URL;
    public static final long MAX_UPLOAD_BYTES = 5L * 1024L * 1024L;

    static final String LOCAL_REJECTED = "The Guess Market client could not run the request. Please try again.";

    private static final int MAX_UPLOAD_READ = (int) MAX_UPLOAD_BYTES + 1;

    private final HttpJsonClient http;
    private final ExecutorService io;
    private final ExecutorService session;
    private final RefreshScheduler refresh;
    private final ChatRefreshScheduler chatRefresh;
    private final AtomicLong chatAfter = new AtomicLong();
    private volatile Consumer<ChatDeltaDTO> chatListener = delta -> {
    };
    private volatile boolean closed;

    public GameApi() {
        this(DEFAULT_BASE_URL);
    }

    public GameApi(String baseUrl) {
        this(baseUrl, RefreshScheduler.DEFAULT_PERIOD_MILLIS);
    }

    public GameApi(String baseUrl, long refreshPeriodMillis) {
        this.http = new HttpJsonClient(baseUrl);
        this.io = newBoundedPool(2, 8);
        this.session = newBoundedPool(1, 4);
        this.refresh = new RefreshScheduler(this::snapshot, refreshPeriodMillis);
        this.chatRefresh = new ChatRefreshScheduler(this::pollChat, refreshPeriodMillis);
        this.chatRefresh.setDeltaListener(this::onPolledChat);
    }

    public void setSnapshotListener(Consumer<SnapshotDTO> listener) {
        refresh.setSnapshotListener(listener);
    }

    public void setRefreshErrorListener(Consumer<Throwable> listener) {
        refresh.setErrorListener(listener);
    }

    public boolean isRefreshing() {
        return refresh.isRunning();
    }

    public boolean hasInFlightSnapshot() {
        return refresh.hasInFlightRequest();
    }

    public void setChatListener(Consumer<ChatDeltaDTO> listener) {
        this.chatListener = listener == null ? delta -> {
        } : listener;
    }

    public void setChatErrorListener(Consumer<Throwable> listener) {
        chatRefresh.setErrorListener(listener);
    }

    public boolean isChatRefreshing() {
        return chatRefresh.isRunning();
    }

    public boolean hasInFlightChat() {
        return chatRefresh.hasInFlightRequest();
    }

    public long chatCursor() {
        return chatAfter.get();
    }

    /**
     * Rewinds the chat cursor to 0 so the already-running poller will fetch the
     * full history on its next tick. Does not start a second poller or a new thread.
     */
    public void replayChatFromStart() {
        chatAfter.set(0L);
    }

    /**
     * Stops polling, cancels in-flight HTTP and drops the session cookie without
     * closing the client. Used after 401 so the same instance can sign in again.
     */
    public void detachSession() {
        refresh.stop();
        chatRefresh.stop();
        http.cancelInFlight();
        http.clearCookies();
    }

    public CompletableFuture<UserSummaryDTO> login(String userName) {
        return submit(session, () -> {
            String stripped = UserNameLimits.stripped(userName);
            if (stripped.isEmpty()) {
                throw new ApiException(400, UserNameLimits.EMPTY);
            }
            if (UserNameLimits.tooLong(stripped)) {
                throw new ApiException(400, UserNameLimits.TOO_LONG);
            }
            UserSummaryDTO account = http.postJson("/login", new LoginRequest(stripped), UserSummaryDTO.class);
            chatAfter.set(0L);
            refresh.start();
            chatRefresh.start();
            return account;
        });
    }

    public CompletableFuture<Void> logout() {
        refresh.stop();
        chatRefresh.stop();
        return submit(session, () -> {
            refresh.stop();
            chatRefresh.stop();
            http.cancelInFlight();
            try {
                http.postJson("/logout", Collections.emptyMap(), Void.class);
            } catch (ApiException ex) {
                if (ex.status() != 401) {
                    restartPollersIfOpen();
                }
                throw ex;
            } catch (NetworkException ex) {
                restartPollersIfOpen();
                throw ex;
            }
            return null;
        });
    }

    public CompletableFuture<ChatMessageDTO> postChat(String text) {
        return submit(io, () -> {
            String stripped = ChatLimits.stripped(text);
            if (stripped.isEmpty()) {
                throw new ApiException(400, ChatLimits.EMPTY_MESSAGE);
            }
            if (ChatLimits.tooLong(stripped)) {
                throw new ApiException(400, ChatLimits.TOO_LONG);
            }
            return http.postJson("/chat", new ChatPostRequest(stripped), ChatMessageDTO.class);
        });
    }

    public CompletableFuture<ChatDeltaDTO> chatDelta(long after) {
        return submit(io, () -> http.get("/chat?after=" + after, ChatDeltaDTO.class));
    }

    public CompletableFuture<SnapshotDTO> snapshot() {
        return submit(io, () -> http.get("/snapshot", SnapshotDTO.class));
    }

    public CompletableFuture<EventDetailsDTO> getEvent(int eventId) {
        return submit(io, () -> http.get("/events/" + eventId, EventDetailsDTO.class));
    }

    public CompletableFuture<UserDetailsDTO> me() {
        return submit(io, () -> http.get("/me", UserDetailsDTO.class));
    }

    public CompletableFuture<UserDetailsDTO> depositWholeDollars(long dollars) {
        return submit(io, () -> {
            if (dollars <= 0L) {
                throw new ApiException(400, "Deposit amount must be a positive whole number of dollars.");
            }
            long cents;
            try {
                cents = Math.multiplyExact(dollars, 100L);
            } catch (ArithmeticException ex) {
                throw new ApiException(400, "Deposit amount is too large.");
            }
            return http.postJson("/me/deposit", new DepositRequest(cents), UserDetailsDTO.class);
        });
    }

    public CompletableFuture<UploadResultDTO> uploadEvents(Path file) {
        return submit(io, () -> {
            if (file == null) {
                throw new ApiException(400, "A file is required.");
            }
            Path fileNamePath = file.getFileName();
            String fileName = fileNamePath == null ? "events.xml" : fileNamePath.toString();
            long size;
            try {
                size = Files.size(file);
            } catch (IOException ex) {
                throw new ApiException(400, "The events file could not be read.");
            }
            if (size == 0L) {
                throw new ApiException(400, "The uploaded file is empty.");
            }
            if (size > MAX_UPLOAD_BYTES) {
                throw new ApiException(413, "The uploaded file exceeds the 5MB limit.");
            }
            byte[] bytes = readBounded(file);
            if (bytes.length == 0) {
                throw new ApiException(400, "The uploaded file is empty.");
            }
            if (bytes.length > MAX_UPLOAD_BYTES) {
                throw new ApiException(413, "The uploaded file exceeds the 5MB limit.");
            }
            return http.postMultipart("/events/upload", "file", fileName, bytes, UploadResultDTO.class);
        });
    }

    public CompletableFuture<OpenResultDTO> openEvent(int eventId) {
        return submit(io, () -> http.postJson("/events/" + eventId + "/open",
                Collections.emptyMap(), OpenResultDTO.class));
    }

    public CompletableFuture<CloseResultDTO> closeEvent(int eventId, int winningOptionNumber) {
        return submit(io, () -> http.postJson("/events/" + eventId + "/close",
                new CloseRequest(winningOptionNumber), CloseResultDTO.class));
    }

    public CompletableFuture<PurchaseResultDTO> buyLmsrShares(int eventId, int optionNumber, long quantity) {
        return submit(io, () -> http.postJson("/events/" + eventId + "/lmsr/buy",
                new LmsrBuyRequest(optionNumber, quantity), PurchaseResultDTO.class));
    }

    public CompletableFuture<OrderResultDTO> placeOrder(int eventId,
                                                        int optionNumber,
                                                        SideDTO side,
                                                        long quantity,
                                                        long priceCents) {
        return submit(io, () -> http.postJson("/events/" + eventId + "/orders",
                new PlaceOrderRequest(optionNumber, side, quantity, priceCents), OrderResultDTO.class));
    }

    public CompletableFuture<OrderResultDTO> cancelOrder(int eventId, long orderId) {
        return submit(io, () -> http.postJson("/events/" + eventId + "/orders/" + orderId + "/cancel",
                Collections.emptyMap(), OrderResultDTO.class));
    }

    @Override
    public void close() {
        closed = true;
        refresh.stop();
        chatRefresh.stop();
        http.cancelInFlight();
        refresh.close();
        chatRefresh.close();
        io.shutdownNow();
        session.shutdownNow();
        awaitPool(io);
        awaitPool(session);
        http.close();
    }

    private void restartPollersIfOpen() {
        if (closed) {
            return;
        }
        refresh.start();
        chatRefresh.start();
    }

    private CompletableFuture<ChatDeltaDTO> pollChat() {
        return chatDelta(chatAfter.get());
    }

    private void onPolledChat(ChatDeltaDTO delta) {
        if (delta != null && delta.getMessages() != null && !delta.getMessages().isEmpty()) {
            long min = Long.MAX_VALUE;
            long max = 0L;
            for (ChatMessageDTO message : delta.getMessages()) {
                if (message == null) {
                    continue;
                }
                if (message.getSequence() < min) {
                    min = message.getSequence();
                }
                if (message.getSequence() > max) {
                    max = message.getSequence();
                }
            }
            if (max > 0L) {
                final long highest = max;
                chatAfter.updateAndGet(previous -> Math.max(previous, highest));
            }
        }
        chatListener.accept(delta);
    }

    private <T> CompletableFuture<T> submit(ExecutorService executor, Supplier<T> task) {
        if (closed) {
            return CompletableFuture.failedFuture(new NetworkException(LOCAL_REJECTED));
        }
        try {
            return CompletableFuture.supplyAsync(task, executor);
        } catch (RejectedExecutionException ex) {
            return CompletableFuture.failedFuture(new NetworkException(LOCAL_REJECTED, ex));
        }
    }

    private static byte[] readBounded(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            return in.readNBytes(MAX_UPLOAD_READ);
        } catch (IOException ex) {
            throw new ApiException(400, "The events file could not be read.");
        }
    }

    private static ExecutorService newBoundedPool(int threads, int queueCapacity) {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                threads,
                threads,
                1L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queueCapacity),
                runnable -> {
                    Thread thread = new Thread(runnable, "guess-market-api");
                    thread.setDaemon(true);
                    return thread;
                },
                new ThreadPoolExecutor.AbortPolicy());
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    private static void awaitPool(ExecutorService pool) {
        try {
            pool.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
