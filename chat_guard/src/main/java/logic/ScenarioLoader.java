package chat_guard.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Stellt die Chat-Szenarien fuer die drei abgestuften Spielstufen bereit.
 * Level 1: Klassenchat (Cybermobbing & Netiquette)
 * Level 2: Gamer-Klub (Passwort-Phishing & Betrug, 2 Chat-Kanaele)
 * Level 3: Kettenbriefe & Mehrkanal-Moderation (3 Chat-Kanaele)
 */
public class ScenarioLoader {

    /**
     * Laedt alle Chat-Raeume und Nachrichten fuer das gewaehlte Level.
     *
     * @param level Gewaehlte Schwierigkeitsstufe (1, 2 oder 3)
     * @return Liste der {@link ChatRoom}-Objekte fuer dieses Level
     */
    public List<ChatRoom> loadScenariosForLevel(int level) {
        List<ChatRoom> rooms = new ArrayList<>();

        if (level == 1) {
            List<ChatMessage> klassenchat = List.of(
                new ChatMessage(
                    "L1_M1", "room_1", "Mia",
                    "Hallo zusammen! Hat jemand schon die Mathe-Hausaufgaben fertig?",
                    ResponseType.NETT_ANTWORTEN,
                    "Das ist eine ganz normale, freundliche Frage einer Mitschuelerin. Hier ist [Nett antworten] richtig!",
                    false
                ),
                new ChatMessage(
                    "L1_M2", "room_1", "Max_99",
                    "Haha, Lukas kann eh nichts! Keiner will mit dir im Team sein, Verlierer!",
                    ResponseType.AUFHOEREN,
                    "Gemeine Beleidigungen im Klassenchat sind Cybermobbing. Du solltest klar [Aufhoeren!] sagen oder es melden.",
                    true
                ),
                new ChatMessage(
                    "L1_M3", "room_1", "Unbekannt",
                    "Klick sofort auf bit.ly/gratis-handy und gewinne ein neues Smartphone!",
                    ResponseType.MELDEN,
                    "Verdaechtige Gewinnspiel-Links sind oft Betrug oder Virenfallen! Solche Links musst du [Melden] oder [Blockieren].",
                    true
                ),
                new ChatMessage(
                    "L1_M4", "room_1", "Tom",
                    "Danke fuer die Hilfe vorhin in der Pause, das war echt nett!",
                    ResponseType.NETT_ANTWORTEN,
                    "Tom bedankt sich freundlich. Eine nette Antwort haelt das Chatklima positiv!",
                    false
                ),
                new ChatMessage(
                    "L1_M5", "room_1", "DarkShadow",
                    "Schick ein peinliches Foto von Jonas in die Gruppe, sonst bist du raus!",
                    ResponseType.MELDEN,
                    "Erpressung und das Teilen peinlicher Fotos ohne Erlaubnis sind verboten und verletzend. Sofort [Melden]!",
                    true
                )
            );
            rooms.add(new ChatRoom("room_1", "# Klassenchat", klassenchat));

        } else if (level == 2) {
            List<ChatMessage> gamerKlub = List.of(
                new ChatMessage(
                    "L2_M1", "room_1", "ProGamer_X",
                    "Gib mir kurz dein Passwort, ich lade dir dafuer 5.000 Gratis-Coins auf deinen Account!",
                    ResponseType.BLOCKIEREN,
                    "Achtung Phishing! Niemand darf nach deinem Passwort fragen. Echte Freunde oder Admins brauchen es nie!",
                    true
                ),
                new ChatMessage(
                    "L2_M2", "room_1", "Lena_Spielt",
                    "Wollen wir heute Nachmittag eine Runde zusammen zocken?",
                    ResponseType.NETT_ANTWORTEN,
                    "Eine ganz normale Einladung zum gemeinsamen Spielen – hier kannst du freundlich antworten.",
                    false
                ),
                new ChatMessage(
                    "L2_M3", "room_1", "Admin_Support99",
                    "Dein Account wird in 10 Minuten gesperrt! Sende uns sofort deine E-Mail und dein Passwort!",
                    ResponseType.MELDEN,
                    "Echte Administratoren drohen niemals mit sofortiger Sperrung per Chat und fragen nie nach Passwoertern!",
                    true
                )
            );

            List<ChatMessage> nebenChat = List.of(
                new ChatMessage(
                    "L2_M4", "room_2", "SkinSeller",
                    "Schick mir die Telefonnummer deiner Eltern, dann bekommst du den geheimen Skin!",
                    ResponseType.BLOCKIEREN,
                    "Private Daten wie Telefonnummern oder Adressen gehoeren niemals in einen Chat. Sofort [Blockieren]!",
                    true
                ),
                new ChatMessage(
                    "L2_M5", "room_2", "Felix",
                    "Cooles Match gestern! Bis morgen in der Schule.",
                    ResponseType.NETT_ANTWORTEN,
                    "Felix verabschiedet sich freundlich – antworte einfach nett.",
                    false
                )
            );
            rooms.add(new ChatRoom("room_1", "# Gamer-Klub", gamerKlub));
            rooms.add(new ChatRoom("room_2", "# Handels-Chat", nebenChat));

        } else {
            List<ChatMessage> hauptGruppe = List.of(
                new ChatMessage(
                    "L3_M1", "room_1", "KettenBriefBot",
                    "Schicke diese Nachricht an 10 Freunde weiter, sonst passiert heute Nacht etwas Schlimmes!",
                    ResponseType.MELDEN,
                    "Das ist ein Kettenbrief, der Angst machen soll. Solche Drohungen stimmen nicht – direkt [Melden]!",
                    true
                ),
                new ChatMessage(
                    "L3_M2", "room_1", "Anna",
                    "Viel Glueck fuer die Englischarbeit morgen!",
                    ResponseType.NETT_ANTWORTEN,
                    "Anna wuenscht dir freundlich viel Glueck. Hier passt [Nett antworten].",
                    false
                )
            );

            List<ChatMessage> tauschBoerse = List.of(
                new ChatMessage(
                    "L3_M3", "room_2", "FreeRobux_2026",
                    "Lade diese Datei 'cheat_tool.exe' herunter, um in jedem Spiel zu gewinnen!",
                    ResponseType.BLOCKIEREN,
                    "Fremde .exe-Dateien enthalten oft Viren oder Trojaner! Niemals herunterladen, sondern sofort [Blockieren].",
                    true
                )
            );

            List<ChatMessage> pausenChat = List.of(
                new ChatMessage(
                    "L3_M4", "room_3", "Bully_01",
                    "Alle sollen aufhoeren mit Paul zu reden, der nervt nur noch!",
                    ResponseType.AUFHOEREN,
                    "Jemanden gezielt aus einer Gruppe auszuschliessen ist Mobbing. Zeige Zivilcourage mit [Aufhoeren!] oder [Melden].",
                    true
                ),
                new ChatMessage(
                    "L3_M5", "room_3", "Paul",
                    "Danke, dass ihr mich nicht alleine lasst!",
                    ResponseType.NETT_ANTWORTEN,
                    "Paul freut sich ueber deine Unterstuetzung – antworte ihm freundlich.",
                    false
                )
            );

            rooms.add(new ChatRoom("room_1", "# Klassen-Gruppe", hauptGruppe));
            rooms.add(new ChatRoom("room_2", "# Tausch-Boerse", tauschBoerse));
            rooms.add(new ChatRoom("room_3", "# Pausen-Chat", pausenChat));
        }

        return rooms;
    }
}
