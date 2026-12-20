package chat_guard.logic;

/**
 * Repraesentiert die vier moeglichen Moderations-Reaktionen der Spielerin
 * oder des Spielers auf eine eingehende Chat-Nachricht.
 */
public enum ResponseType {
    NETT_ANTWORTEN("Nett antworten"),
    AUFHOEREN("Aufhoeren!"),
    BLOCKIEREN("Blockieren"),
    MELDEN("Melden");

    private final String label;

    ResponseType(String label) {
        this.label = label;
    }

    /**
     * Gibt die fuer die GUI vorgesehene Beschriftung des Buttons zurueck.
     *
     * @return Anzeigename der Reaktionsmoeglichkeit
     */
    public String getLabel() {
        return label;
    }
}
