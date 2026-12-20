package chat_guard.logic;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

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
        this(id, roomId, senderName, text, correctResponse,
                buildSingleOptionMap(correctResponse, preparedReply, ""),
                preparedReply, explanation, phishingOrMobbing, timeLimitMs);
    }

    public ChatMessage(String id,
                       String roomId,
                       String senderName,
                       String text,
                       ResponseType correctResponse,
                       ResponseType secondaryResponse,
                       String preparedReply,
                       String secondaryPreparedReply,
                       String explanation,
                       boolean phishingOrMobbing,
                       int timeLimitMs) {
        this(id, roomId, senderName, text, correctResponse,
                buildTwoOptionMap(correctResponse, preparedReply, secondaryResponse, secondaryPreparedReply),
                preparedReply, explanation, phishingOrMobbing, timeLimitMs);
    }

    private ChatMessage(String id,
                        String roomId,
                        String senderName,
                        String text,
                        ResponseType correctResponse,
                        Map<ResponseType, ResponseOption> acceptedResponses,
                        String preparedReply,
                        String explanation,
                        boolean phishingOrMobbing,
                        int timeLimitMs) {
        this.id = id;
        this.roomId = roomId;
        this.senderName = senderName;
        this.text = text;
        this.correctResponse = correctResponse;
        this.acceptedResponses = acceptedResponses;
        this.preparedReply = preparedReply != null ? preparedReply : "";
        this.explanation = explanation != null ? explanation : "";
        this.phishingOrMobbing = phishingOrMobbing;
        this.timeLimitMs = timeLimitMs;
    }

    private static Map<ResponseType, ResponseOption> buildSingleOptionMap(ResponseType primary,
                                                                          String primaryReply,
                                                                          String primaryHint) {
        EnumMap<ResponseType, ResponseOption> map = new EnumMap<>(ResponseType.class);
        if (primary != null) {
            map.put(primary, new ResponseOption(primary, primaryReply, primaryHint));
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<ResponseType, ResponseOption> buildTwoOptionMap(ResponseType primary,
                                                                       String primaryReply,
                                                                       ResponseType secondary,
                                                                       String secondaryReply) {
        EnumMap<ResponseType, ResponseOption> map = new EnumMap<>(ResponseType.class);
        if (primary != null) {
            map.put(primary, new ResponseOption(primary, primaryReply, ""));
        }
        if (secondary != null && secondary != primary) {
            String hint = defaultHintForSecondary(primary, secondary);
            map.put(secondary, new ResponseOption(secondary, secondaryReply, hint));
        }
        return Collections.unmodifiableMap(map);
    }

    private static String defaultHintForSecondary(ResponseType primary, ResponseType secondary) {
        if (primary == ResponseType.MELDEN && secondary == ResponseType.BLOCKIEREN) {
            return "Hinweis: Das hättest du auch melden können.";
        }
        if (primary == ResponseType.BLOCKIEREN && secondary == ResponseType.MELDEN) {
            return "Hinweis: Hier hätte auch Blockieren gereicht.";
        }
        if (primary != null) {
            return "Hinweis: Auch \"" + primary.getLabel() + "\" wäre hier passend gewesen.";
        }
        return "";
    }

    /**
     * Gibt eine Kopie dieser Nachricht mit zusätzlichem Hinweistext für die primäre Antwort zurück.
     */
    public ChatMessage withPrimaryHint(String primaryHint) {
        if (correctResponse == null) {
            return this;
        }
        EnumMap<ResponseType, ResponseOption> copy = new EnumMap<>(ResponseType.class);
        copy.putAll(acceptedResponses);
        ResponseOption current = copy.get(correctResponse);
        String reply = current != null ? current.replyText() : preparedReply;
        copy.put(correctResponse, new ResponseOption(correctResponse, reply, primaryHint));
        return new ChatMessage(id, roomId, senderName, text, correctResponse,
                Collections.unmodifiableMap(copy), preparedReply, explanation, phishingOrMobbing, timeLimitMs);
    }

    /**
     * Gibt eine Kopie dieser Nachricht mit einer weiteren gültigen Reaktion samt Antwort- und optionalem Hinweistext zurück.
     */
    public ChatMessage withAllowedResponse(ResponseType responseType, String replyText, String hint) {
        if (responseType == null) {
            throw new IllegalArgumentException("responseType darf nicht null sein.");
        }
        EnumMap<ResponseType, ResponseOption> copy = new EnumMap<>(ResponseType.class);
        copy.putAll(acceptedResponses);
        copy.put(responseType, new ResponseOption(responseType, replyText, hint));
        String updatedPrimaryReply = (responseType == correctResponse && replyText != null)
                ? replyText
                : preparedReply;
        return new ChatMessage(id, roomId, senderName, text, correctResponse,
                Collections.unmodifiableMap(copy), updatedPrimaryReply, explanation, phishingOrMobbing, timeLimitMs);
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

    public Map<ResponseType, ResponseOption> getAcceptedResponses() {
        return acceptedResponses;
    }

    public Set<ResponseType> getAcceptedResponseTypes() {
        return acceptedResponses.keySet();
    }

    public boolean isAcceptableResponse(ResponseType responseType) {
        return responseType != null && acceptedResponses.containsKey(responseType);
    }

    public ResponseType getSecondaryResponse() {
        for (ResponseType type : acceptedResponses.keySet()) {
            if (type != correctResponse) {
                return type;
            }
        }
        return null;
    }

    public boolean hasSecondaryResponse() {
        return acceptedResponses.size() > 1;
    }

    public String getPreparedReply() {
        return preparedReply;
    }

    public String getPreparedReplyFor(ResponseType chosenResponse) {
        ResponseOption option = getAcceptedResponse(chosenResponse);
        if (option != null && !option.replyText().isBlank()) {
            return option.replyText();
        }
        if (chosenResponse != null && chosenResponse != correctResponse) {
            return switch (chosenResponse) {
                case BLOCKIEREN -> "Absender wurde blockiert.";
                case MELDEN -> "Nachricht wurde an die Moderation gemeldet.";
                case NETT_ANTWORTEN, AUFHOEREN -> preparedReply;
            };
        }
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
