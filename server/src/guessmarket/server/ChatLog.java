package guessmarket.server;

import guessmarket.dto.ChatDeltaDTO;
import guessmarket.dto.ChatLimits;
import guessmarket.dto.ChatMessageDTO;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * In-memory chat journal. Sequence numbers stay monotonic across eviction; only a
 * process restart starts again at zero.
 */
public final class ChatLog {

    private final Deque<ChatMessageDTO> messages = new ArrayDeque<>();
    private long nextSequence;

    public ChatMessageDTO add(String sender, String text, long createdAtEpochMillis) {
        long sequence = ++nextSequence;
        ChatMessageDTO message = new ChatMessageDTO(sequence, sender, createdAtEpochMillis, text);
        messages.addLast(message);
        while (messages.size() > ChatLimits.MAX_CHAT_MESSAGES) {
            messages.removeFirst();
        }
        return message;
    }

    public ChatDeltaDTO delta(long after) {
        List<ChatMessageDTO> out = new ArrayList<>();
        for (ChatMessageDTO message : messages) {
            if (message.getSequence() > after) {
                out.add(new ChatMessageDTO(
                        message.getSequence(),
                        message.getSender(),
                        message.getCreatedAtEpochMillis(),
                        message.getText()));
                if (out.size() >= ChatLimits.MAX_CHAT_DELTA_MESSAGES) {
                    break;
                }
            }
        }
        return new ChatDeltaDTO(out, nextSequence);
    }

    public long latestSequence() {
        return nextSequence;
    }

    public int size() {
        return messages.size();
    }

    public long oldestSequence() {
        ChatMessageDTO oldest = messages.peekFirst();
        return oldest == null ? 0L : oldest.getSequence();
    }
}
