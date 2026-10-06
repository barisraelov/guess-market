package guessmarket.dto;

import java.io.Serializable;

/**
 * One chat line. Sequence, sender and timestamp are assigned by the server.
 */
public final class ChatMessageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long sequence;
    private String sender;
    private long createdAtEpochMillis;
    private String text;

    public ChatMessageDTO() {
    }

    public ChatMessageDTO(long sequence, String sender, long createdAtEpochMillis, String text) {
        this.sequence = sequence;
        this.sender = sender;
        this.createdAtEpochMillis = createdAtEpochMillis;
        this.text = text;
    }

    public long getSequence() {
        return sequence;
    }

    public String getSender() {
        return sender;
    }

    public long getCreatedAtEpochMillis() {
        return createdAtEpochMillis;
    }

    public String getText() {
        return text;
    }
}
