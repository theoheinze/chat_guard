package chat_guard.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatRoom {

    private final String roomId;
    private final String roomName;
    private final List<ChatMessage> messages;
    private int currentIndex;

    public ChatRoom(String roomId, String roomName, List<ChatMessage> messages) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.messages = new ArrayList<>(messages);
        this.currentIndex = 0;
    }

    public ChatMessage getNextMessage() {
        if (currentIndex < messages.size()) {
            return messages.get(currentIndex++);
        }
        return null;
    }

    public boolean hasMoreMessages() {
        return currentIndex < messages.size();
    }

    public String getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public List<ChatMessage> getAllMessages() {
        return Collections.unmodifiableList(messages);
    }
}
