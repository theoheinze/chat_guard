package chat_guard.logic;

/**
 * Repraesentiert eine einzelne Chat-Nachricht innerhalb eines Chat-Raums.
 * Enthaelt neben Absender und Text auch die korrekte Moderationsreaktion
 * sowie eine kindgerechte Erklaerung fuer das Lern-Pop-up.
 */
public class ChatMessage {

    private final String id;
    private final String senderName;
    private final String text;
    private final ResponseType correctResponse;
    private final String explanation;
    private final boolean phishingOrMobbing;
    private final String roomId;

    /**
     * Erstellt eine neue Chat-Nachricht.
     *
     * @param id                Eindeutige Nachrichten-ID
     * @param roomId            ID des zugehoerigen Chat-Raums
     * @param senderName        Name des Absenders im Chat
     * @param text              Nachrichteninhalt
     * @param correctResponse   Erwartete korrekte Reaktion
     * @param explanation       Kindgerechte Erklaerung bei Fehlentscheidung
     * @param phishingOrMobbing {@code true}, wenn es sich um eine Bedrohung handelt
     */
    public ChatMessage(String id,
                       String roomId,
                       String senderName,
                       String text,
                       ResponseType correctResponse,
                       String explanation,
                       boolean phishingOrMobbing) {
        this.id = id;
        this.roomId = roomId;
        this.senderName = senderName;
        this.text = text;
        this.correctResponse = correctResponse;
        this.explanation = explanation;
        this.phishingOrMobbing = phishingOrMobbing;
    }

    /**
     * @return Eindeutige ID der Nachricht
     */
    public String getId() {
        return id;
    }

    /**
     * @return ID des Chat-Raums, in dem die Nachricht erscheint
     */
    public String getRoomId() {
        return roomId;
    }

    /**
     * @return Name des Absenders
     */
    public String getSenderName() {
        return senderName;
    }

    /**
     * @return Inhalt der Chat-Nachricht
     */
    public String getText() {
        return text;
    }

    /**
     * @return Die fuer diese Nachricht vorgesehene korrekte Reaktion
     */
    public ResponseType getCorrectResponse() {
        return correctResponse;
    }

    /**
     * @return Kindgerechte Erklaerung fuer das Lern-Feedback-Pop-up
     */
    public String getExplanation() {
        return explanation;
    }

    /**
     * @return {@code true}, wenn die Nachricht eine Gefahr (Phishing, Betrug, Mobbing) darstellt
     */
    public boolean isPhishingOrMobbing() {
        return phishingOrMobbing;
    }
}
