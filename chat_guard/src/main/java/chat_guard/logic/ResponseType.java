package chat_guard.logic;

public enum ResponseType {
    NETT_ANTWORTEN("Nett antworten"),
    AUFHOEREN("Aufhören!"),
    BLOCKIEREN("Blockieren"),
    MELDEN("Melden");

    private final String label;

    ResponseType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
