package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * Incremental chat pull: messages after a cursor, plus the latest sequence on the server.
 */
public final class ChatDeltaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<ChatMessageDTO> messages;
    private long latestSequence;

    public ChatDeltaDTO() {
    }

    public ChatDeltaDTO(List<ChatMessageDTO> messages, long latestSequence) {
        this.messages = DtoLists.copy(messages);
        this.latestSequence = latestSequence;
    }

    public List<ChatMessageDTO> getMessages() {
        return DtoLists.view(messages);
    }

    public long getLatestSequence() {
        return latestSequence;
    }
}
