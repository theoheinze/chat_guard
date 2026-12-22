package chat_guard.logic;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

public class ChatMessage {

    public record ResponseOption(ResponseType responseType, String replyText, String hint) {
        public ResponseOption {
            if (responseType == null) {
                throw new IllegalArgumentException("responseType darf nicht null sein.");
            }
            replyText = replyText != null ? replyText : "";
            hint = hint != null ? hint : "";
        }
    }

    private final String id;
    private final String roomId;
    private final String senderName;
    private final String text;
    private final ResponseType correctResponse;
    private final Map<ResponseType, ResponseOption> acceptedResponses;
    private final String preparedReply;
    private final String explanation;
    private final int timeLimitMs;

    public ChatMessage(String id,
                       String roomId,
                       String senderName,
                       String text,
                       ResponseType correctResponse,
                       String preparedReply,
                       String explanation,
                       int timeLimitMs) {
        this(id, roomId, senderName, text, correctResponse,
                singleOptionMap(correctResponse, preparedReply),
                preparedReply, explanation, timeLimitMs);
    }

    private ChatMessage(String id,
                        String roomId,
                        String senderName,
                        String text,
                        ResponseType correctResponse,
                        Map<ResponseType, ResponseOption> acceptedResponses,
                        String preparedReply,
                        String explanation,
                        int timeLimitMs) {
        this.id = id;
        this.roomId = roomId;
        this.senderName = senderName;
        this.text = text;
        this.correctResponse = correctResponse;
        this.acceptedResponses = acceptedResponses;
        this.preparedReply = preparedReply != null ? preparedReply : "";
        this.explanation = explanation != null ? explanation : "";
        this.timeLimitMs = timeLimitMs;
    }

    private static Map<ResponseType, ResponseOption> singleOptionMap(ResponseType primary, String reply) {
        EnumMap<ResponseType, ResponseOption> map = new EnumMap<>(ResponseType.class);
        if (primary != null) {
            map.put(primary, new ResponseOption(primary, reply, ""));
        }
        return Collections.unmodifiableMap(map);
    }

    public ChatMessage withAllowedResponse(ResponseType responseType, String replyText, String hint) {
        if (responseType == null) {
            throw new IllegalArgumentException("responseType darf nicht null sein.");
        }
        EnumMap<ResponseType, ResponseOption> copy = new EnumMap<>(ResponseType.class);
        copy.putAll(acceptedResponses);
        copy.put(responseType, new ResponseOption(responseType, replyText, hint));
        String primaryReply = (responseType == correctResponse && replyText != null)
                ? replyText
                : preparedReply;
        return new ChatMessage(id, roomId, senderName, text, correctResponse,
                Collections.unmodifiableMap(copy), primaryReply, explanation, timeLimitMs);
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

    public ResponseOption getAcceptedResponse(ResponseType responseType) {
        return responseType != null ? acceptedResponses.get(responseType) : null;
    }

    public boolean isAcceptableResponse(ResponseType responseType) {
        return responseType != null && acceptedResponses.containsKey(responseType);
    }

    public boolean hasSecondaryResponse() {
        return acceptedResponses.size() > 1;
    }

    public String formatAcceptedResponses() {
        return acceptedResponses.keySet().stream()
                .map(ResponseType::getLabel)
                .collect(Collectors.joining(" oder "));
    }

    public String getPreparedReplyFor(ResponseType chosenResponse) {
        ResponseOption option = getAcceptedResponse(chosenResponse);
        if (option != null && !option.replyText().isBlank()) {
            return option.replyText();
        }
        return preparedReply;
    }

    public String getExplanation() {
        return explanation;
    }

    public int getTimeLimitMs() {
        return timeLimitMs;
    }
}
