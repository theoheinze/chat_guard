package chat_guard.logic;

public class ChatMessage {

    private final String id;
    private final String roomId;
    private final String senderName;
    private final String text;
    private final ResponseType correctResponse;
    private final String preparedReply;
    private final String explanation;
    private final boolean phishingOrMobbing;
    private final int timeLimitMs;

    public ChatMessage(String id,
                       String roomId,
                       String senderName,
                       String text,
                       ResponseType correctResponse,
                       String preparedReply,
                       String explanation,
                       boolean phishingOrMobbing,
                       int timeLimitMs) {
        this.id = id;
        this.roomId = roomId;
        this.senderName = senderName;
        this.text = text;
        this.correctResponse = correctResponse;
        this.preparedReply = preparedReply != null ? preparedReply : "";
        this.explanation = explanation != null ? explanation : "";
        this.phishingOrMobbing = phishingOrMobbing;
        this.timeLimitMs = timeLimitMs;
    }

    public String getId() {
        return id;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getText() {
        return text;
    }

    public ResponseType getCorrectResponse() {
        return correctResponse;
    }

    public String getPreparedReply() {
        return preparedReply;
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean isPhishingOrMobbing() {
        return phishingOrMobbing;
    }

    public int getTimeLimitMs() {
        return timeLimitMs;
    }
}
