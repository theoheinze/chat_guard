package chat_guard.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Verwaltet einen einzelnen Chat-Raum (z. B. "Klassenchat" oder "Gamer-Klub")
 * und liefert die darin enthaltenen Nachrichten der Reihe nach aus.
 */
public class ChatRoom {

    private final String roomId;
    private final String roomName;
    private final List<ChatMessage> messages;
    private int currentIndex;

    /**
     * Erstellt einen neuen Chat-Raum mit einer Liste von Szenario-Nachrichten.
     *
     * @param roomId   Eindeutige Raum-ID
     * @param roomName Anzeigename des Raums in der Seitenleiste
     * @param messages Liste der Nachrichten fuer diesen Raum
     */
    public ChatRoom(String roomId, String roomName, List<ChatMessage> messages) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.messages = new ArrayList<>(messages);
        this.currentIndex = 0;
    }

    /**
     * Liefert die naechste noch nicht ausgespielte Nachricht oder {@code null},
     * falls alle Nachrichten dieses Raums bereits erschienen sind.
     *
     * @return Naechste {@link ChatMessage} oder {@code null}
     */
    public ChatMessage getNextMessage() {
        if (currentIndex < messages.size()) {
            return messages.get(currentIndex++);
        }
        return null;
    }

    /**
     * Prueft, ob in diesem Raum noch weitere Nachrichten ausstehen.
     *
     * @return {@code true}, wenn noch mindestens eine Nachricht vorhanden ist
     */
    public boolean hasMoreMessages() {
        return currentIndex < messages.size();
    }

    /**
     * @return Eindeutige Raum-ID
     */
    public String getRoomId() {
        return roomId;
    }

    /**
     * @return Anzeigename des Raums
     */
    public String getRoomName() {
        return roomName;
    }

    /**
     * @return Unveraenderliche Liste aller Nachrichten dieses Raums
     */
    public List<ChatMessage> getAllMessages() {
        return Collections.unmodifiableList(messages);
    }
}
