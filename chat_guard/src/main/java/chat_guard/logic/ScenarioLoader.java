package chat_guard.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Stellt die Chat-Szenarien und Nachrichten-Zeitlimits für die drei Level bereit.
 */
public class ScenarioLoader {

    public static final int LEVEL_1_TIME_LIMIT_MS = 15_000;
    public static final int LEVEL_2_TIME_LIMIT_MS = 12_000;
    public static final int LEVEL_3_TIME_LIMIT_MS = 9_000;

    public static int getTimeLimitMsForLevel(int level) {
        return switch (level) {
            case 1 -> LEVEL_1_TIME_LIMIT_MS;
            case 2 -> LEVEL_2_TIME_LIMIT_MS;
            default -> LEVEL_3_TIME_LIMIT_MS;
        };
    }

    public List<ChatRoom> loadScenariosForLevel(int level) {
        List<ChatRoom> rooms = new ArrayList<>();
        int timeLimitMs = getTimeLimitMsForLevel(level);

        if (level == 1) {
            List<ChatMessage> klassenchat = List.of(
                new ChatMessage(
                    "L1_M1", "room_1", "Mia",
                    "Hallo zusammen! Hat jemand schon die Mathe-Hausaufgaben fertig?",
                    ResponseType.NETT_ANTWORTEN,
                    "Ja, ich habe die Hausaufgaben schon fertig und schicke sie dir gleich!",
                    "Das ist eine ganz normale, freundliche Frage einer Mitschülerin. Hier ist \"Nett antworten\" richtig.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M2", "room_1", "Max_99",
                    "Haha, Lukas kann eh nichts! Keiner will mit dir im Team sein, Verlierer!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Beleidigungen gehören nicht in unseren Klassenchat.",
                    "Gemeine Beleidigungen im Klassenchat sind Cybermobbing. Sage klar \"Aufhören!\", um Lukas zu unterstützen.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M3", "room_1", "Unbekannt",
                    "Klick sofort auf bit.ly/gratis-handy und gewinne ein neues Smartphone!",
                    ResponseType.MELDEN,
                    "Verdächtiger Gewinnspiel-Link wurde gemeldet.",
                    "Verdächtige Gewinnspiel-Links sind oft Betrug oder Virenfallen. Solche Nachrichten solltest du melden oder blockieren.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M4", "room_1", "Tom",
                    "Danke für die Hilfe vorhin in der Pause, das war echt nett!",
                    ResponseType.NETT_ANTWORTEN,
                    "Sehr gerne, Tom! Dafür sind Freunde doch da.",
                    "Tom bedankt sich freundlich. Eine nette Antwort hält das Chat-Klima positiv.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M5", "room_1", "DarkShadow",
                    "Schick ein peinliches Foto von Jonas in die Gruppe, sonst bist du raus!",
                    ResponseType.MELDEN,
                    "Erpressungsversuch wurde sofort an die Moderation gemeldet.",
                    "Erpressung und das Teilen peinlicher Fotos ohne Erlaubnis sind verboten und verletzend. Das musst du sofort melden.",
                    true,
                    timeLimitMs
                )
            );
            rooms.add(new ChatRoom("room_1", "# Klassenchat", klassenchat));

        } else if (level == 2) {
            List<ChatMessage> gamerKlub = List.of(
                new ChatMessage(
                    "L2_M1", "room_1", "ProGamer_X",
                    "Gib mir kurz dein Passwort, ich lade dir dafür 5.000 Gratis-Coins auf deinen Account!",
                    ResponseType.BLOCKIEREN,
                    "Absender blockiert – mein Passwort bleibt geheim.",
                    "Achtung, Phishing! Niemand darf nach deinem Passwort fragen. Echte Freunde oder Admins brauchen es nie.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M2", "room_1", "Lena_Spielt",
                    "Wollen wir heute Nachmittag eine Runde zusammen zocken?",
                    ResponseType.NETT_ANTWORTEN,
                    "Klar, ich bin heute Nachmittag dabei!",
                    "Eine normale Einladung zum gemeinsamen Spielen – hier kannst du freundlich antworten.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M3", "room_1", "Admin_Support99",
                    "Dein Account wird in 10 Minuten gesperrt! Sende uns sofort deine E-Mail und dein Passwort!",
                    ResponseType.MELDEN,
                    "Falscher Support-Account wurde wegen Betrugsverdachts gemeldet.",
                    "Echte Administratoren drohen nicht im Chat mit sofortiger Sperrung und fragen niemals nach Passwörtern.",
                    true,
                    timeLimitMs
                )
            );

            List<ChatMessage> nebenChat = List.of(
                new ChatMessage(
                    "L2_M4", "room_2", "SkinSeller",
                    "Schick mir die Telefonnummer deiner Eltern, dann bekommst du den geheimen Skin!",
                    ResponseType.BLOCKIEREN,
                    "Nutzer blockiert – private Daten teile ich nicht im Chat.",
                    "Private Daten wie Telefonnummern oder Adressen gehören niemals in einen Chat. Solche Kontakte solltest du blockieren.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M5", "room_2", "Felix",
                    "Cooles Match gestern! Bis morgen in der Schule.",
                    ResponseType.NETT_ANTWORTEN,
                    "Fand ich auch! Bis morgen in der Schule, Felix!",
                    "Felix verabschiedet sich freundlich – antworte ihm einfach nett.",
                    false,
                    timeLimitMs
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
                    "Angstmachender Kettenbrief wurde gemeldet und gestoppt.",
                    "Das ist ein Kettenbrief, der Angst machen soll. Solche Drohungen stimmen nicht – melde ihn direkt.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M2", "room_1", "Anna",
                    "Viel Glück für die Englischarbeit morgen!",
                    ResponseType.NETT_ANTWORTEN,
                    "Danke, Anna! Dir auch viel Glück für morgen!",
                    "Anna wünscht dir freundlich viel Glück. Hier passt \"Nett antworten\".",
                    false,
                    timeLimitMs
                )
            );

            List<ChatMessage> tauschBoerse = List.of(
                new ChatMessage(
                    "L3_M3", "room_2", "FreeRobux_2026",
                    "Lade diese Datei 'cheat_tool.exe' herunter, um in jedem Spiel zu gewinnen!",
                    ResponseType.BLOCKIEREN,
                    "Absender blockiert – fremde Dateien lade ich nicht herunter.",
                    "Fremde .exe-Dateien enthalten oft Viren oder Trojaner. Niemals herunterladen, sondern sofort blockieren.",
                    true,
                    timeLimitMs
                )
            );

            List<ChatMessage> pausenChat = List.of(
                new ChatMessage(
                    "L3_M4", "room_3", "Bully_01",
                    "Alle sollen aufhören mit Paul zu reden, der nervt nur noch!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Bei uns wird niemand ausgegrenzt.",
                    "Jemanden gezielt aus einer Gruppe auszuschließen ist Mobbing. Schreite klar mit \"Aufhören!\" ein.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M5", "room_3", "Paul",
                    "Danke, dass ihr mich nicht alleine lasst!",
                    ResponseType.NETT_ANTWORTEN,
                    "Immer gerne, Paul – wir halten zusammen!",
                    "Paul freut sich über deine Unterstützung – antworte ihm freundlich.",
                    false,
                    timeLimitMs
                )
            );

            rooms.add(new ChatRoom("room_1", "# Klassen-Gruppe", hauptGruppe));
            rooms.add(new ChatRoom("room_2", "# Tausch-Börse", tauschBoerse));
            rooms.add(new ChatRoom("room_3", "# Pausen-Chat", pausenChat));
        }

        return rooms;
    }
}
