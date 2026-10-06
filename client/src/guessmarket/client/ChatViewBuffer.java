package guessmarket.client;

import guessmarket.dto.ChatLimits;
import guessmarket.dto.ChatMessageDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Client-side chat journal: at most {@link ChatLimits#MAX_CHAT_MESSAGES} unique sequences,
 * newest kept, oldest evicted from both the list and the seen set.
 */
public final class ChatViewBuffer {

    private final List<ChatMessageDTO> messages = new ArrayList<>();
    private final Set<Long> seenSequences = new HashSet<>();

    /**
     * Adds every unseen message, then sorts at most once. Returns {@code true} when the
     * visible list changed.
     */
    public boolean absorb(List<ChatMessageDTO> incoming) {
        if (incoming == null || incoming.isEmpty()) {
            return false;
        }
        boolean added = false;
        for (ChatMessageDTO message : incoming) {
            if (message == null || !seenSequences.add(message.getSequence())) {
                continue;
            }
            messages.add(message);
            added = true;
        }
        if (!added) {
            return false;
        }
        messages.sort(Comparator.comparingLong(ChatMessageDTO::getSequence));
        while (messages.size() > ChatLimits.MAX_CHAT_MESSAGES) {
            ChatMessageDTO oldest = messages.remove(0);
            seenSequences.remove(oldest.getSequence());
        }
        return true;
    }

    public List<ChatMessageDTO> snapshot() {
        return Collections.unmodifiableList(messages);
    }

    public int size() {
        return messages.size();
    }

    public int seenSize() {
        return seenSequences.size();
    }

    public boolean hasSequence(long sequence) {
        return seenSequences.contains(sequence);
    }

    public void clear() {
        messages.clear();
        seenSequences.clear();
    }
}
