package chat_guard.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Stellt die Chat-Szenarien und Zeitlimits für die drei Level bereit.
 * Trennung der Bedrohungs-Aktionen:
 * - BLOCKIEREN: Spam, Phishing-/Gewinnspiel-Links, Betrug, fremde Kontaktversuche ohne akute Gefahr.
 * - MELDEN: Schwere Verstöße, bei denen Hilfe nötig ist (Erpressung, Drohungen, Fotos, schweres Mobbing, geheime Treffen).
 */
public class ScenarioLoader {

    public static final int LEVEL_1_TIME_LIMIT_MS = 15_000;
    public static final int LEVEL_2_TIME_LIMIT_MS = 10_000;
    public static final int LEVEL_3_TIME_LIMIT_MS = 8_000;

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
                    "Das ist eine freundliche Frage einer Mitschülerin. Hier ist \"Nett antworten\" richtig.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M2", "room_1", "Max_99",
                    "Haha, Lukas kann eh nichts! Keiner will mit dir im Team sein, Verlierer!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Beleidigungen gehören nicht in unseren Klassenchat.",
                    "Gemeine Sprüche in der Gruppe solltest du direkt mit \"Aufhören!\" stoppen und Lukas beistehen.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M3", "room_1", "GewinnBot_24",
                    "Klick sofort auf bit.ly/gratis-handy und gewinne ein neues Smartphone!",
                    ResponseType.BLOCKIEREN,
                    "Absender wurde blockiert – auf verdächtige Gewinnspiel-Links klicke ich nicht.",
                    "Verdächtige Gewinnspiel-Links sind Spam bzw. Phishing ohne akute persönliche Gefahr. Hier reicht es, den Absender zu blockieren.",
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
                    "Schick ein peinliches Foto von Jonas in die Gruppe, sonst bist du raus und ich mache dich fertig!",
                    ResponseType.MELDEN,
                    "Erpressung und Drohung wurden sofort an die Moderation gemeldet.",
                    "Erpressung, Drohungen und das Verbreiten peinlicher Fotos sind schwere Verstöße, bei denen Hilfe nötig ist. Solche Nachrichten musst du sofort melden!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M6", "room_1", "Fremder_42",
                    "Hey, wir kennen uns nicht, aber schreib mir mal privat – ich schicke dir Gratis-Codes!",
                    ResponseType.BLOCKIEREN,
                    "Unbekannter Kontakt wurde blockiert und kann dir nicht mehr schreiben.",
                    "Nervige oder fremde Kontaktversuche mit Lockangeboten solltest du einfach blockieren, damit der Absender dich nicht weiter anschreiben kann.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M7", "room_1", "Leonie",
                    "Wann treffen wir uns morgen vor dem Sportunterricht?",
                    ResponseType.NETT_ANTWORTEN,
                    "Um 7:45 Uhr vor der Sporthalle, ich warte dort auf dich!",
                    "Eine ganz normale Absprache mit einer Mitschülerin – antworte einfach nett.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M8", "room_1", "HateAccount_1",
                    "Morgen nach der Schule passen wir dich ab und stellen das Video online, dann lacht die ganze Schule!",
                    ResponseType.MELDEN,
                    "Schwere Drohung wurde direkt an die Moderation gemeldet.",
                    "Drohungen gegen Mitschüler und angekündigte Bloßstellungen sind schweres Cybermobbing. Das muss sofort gemeldet werden, damit Erwachsene helfen können.",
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
                    "Phishing-Absender wurde blockiert – mein Passwort bleibt geheim.",
                    "Das ist ein Phishing- und Betrugsversuch. Niemand darf nach deinem Passwort fragen – blockiere den Absender sofort.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M2", "room_1", "Lena_Spielt",
                    "Wollen wir heute Nachmittag eine Runde zusammen zocken?",
                    ResponseType.NETT_ANTWORTEN,
                    "Klar, ich bin heute Nachmittag dabei!",
                    "Eine normale Einladung zum gemeinsamen Spielen – hier passt \"Nett antworten\".",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M3", "room_1", "Admin_Support99",
                    "Dein Account wird gleich gesperrt! Bestätige dein Passwort auf fake-support-login.net!",
                    ResponseType.BLOCKIEREN,
                    "Falscher Support-Account wurde blockiert.",
                    "Echte Admins schicken niemals fremde Login-Links und fragen nicht nach Passwörtern. Blockiere solche Betrugs-Accounts sofort.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M4", "room_1", "RageKid_88",
                    "Du spielst ja komplett peinlich, lösch das Spiel am besten gleich wieder!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Wir spielen hier fair und bleiben respektvoll.",
                    "Unhöfliche Sprüche beim Spielen solltest du klar mit \"Aufhören!\" zurückweisen.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M5", "room_1", "Unknown_RealLife",
                    "Ich wohne ganz in deiner Nähe – komm heute Abend allein zum Park, aber sag es deinen Eltern nicht!",
                    ResponseType.MELDEN,
                    "Verdächtige Treffen-Aufforderung wurde sofort an die Moderation gemeldet.",
                    "Wenn Fremde ein geheimes Treffen ohne Wissen der Eltern vorschlagen, besteht akute Gefahr. Melde die Nachricht sofort!",
                    true,
                    timeLimitMs
                )
            );

            List<ChatMessage> nebenChat = List.of(
                new ChatMessage(
                    "L2_M6", "room_2", "SkinSeller",
                    "Schick mir die Telefonnummer deiner Eltern, dann bekommst du den seltenen Skin!",
                    ResponseType.BLOCKIEREN,
                    "Nutzer wurde blockiert – private Daten teile ich nicht im Chat.",
                    "Anfragen nach Telefonnummern oder Adressen im Tausch gegen Skins sind Betrug. Blockiere den Nutzer direkt.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M7", "room_2", "Felix",
                    "Cooles Match gestern! Bis morgen in der Schule.",
                    ResponseType.NETT_ANTWORTEN,
                    "Fand ich auch! Bis morgen in der Schule, Felix!",
                    "Felix verabschiedet sich freundlich – antworte ihm einfach nett.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M8", "room_2", "Leak_Erpresser",
                    "Wenn du mir nicht sofort eine 20-Euro-Guthabenkarte schickst, schicke ich dein Foto an alle!",
                    ResponseType.MELDEN,
                    "Erpressungsversuch wurde sofort an die Moderation gemeldet.",
                    "Erpressung mit Fotos oder Geld ist ein schwerer Verstoß. Geh nicht darauf ein und melde die Nachricht sofort!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M9", "room_2", "Mira_Craft",
                    "Hat jemand Lust, morgen zusammen an unserer Minecraft-Burg weiterzubauen?",
                    ResponseType.NETT_ANTWORTEN,
                    "Auf jeden Fall, ich bringe genug Steine mit!",
                    "Eine freundliche Spiel-Idee – hier ist \"Nett antworten\" richtig.",
                    false,
                    timeLimitMs
                )
            );
            rooms.add(new ChatRoom("room_1", "# Gamer-Klub", gamerKlub));
            rooms.add(new ChatRoom("room_2", "# Handels-Chat", nebenChat));

        } else {
            List<ChatMessage> hauptGruppe = List.of(
                new ChatMessage(
                    "L3_M1", "room_1", "SpamKette_99",
                    "Leite diese Nachricht an 10 Kontakte weiter, sonst wird dein Chat-Account gesperrt!",
                    ResponseType.BLOCKIEREN,
                    "Spam-Kettenbrief wurde blockiert.",
                    "Solche Kettenbriefe sind reiner Spam und stimmen nicht. Blockiere den Absender, statt die Nachricht weiterzuleiten.",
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
                ),
                new ChatMessage(
                    "L3_M3", "room_1", "FotoLeak_X",
                    "Ich habe heimlich ein Foto von Sarah beim Umziehen gemacht – soll ich es hier posten?",
                    ResponseType.MELDEN,
                    "Schwerer Verstoß wurde sofort an die Moderation gemeldet.",
                    "Heimliche oder intime Fotos von anderen zu machen oder zu verbreiten ist streng verboten. Melde das sofort, damit Erwachsene eingreifen!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M4", "room_1", "Nico",
                    "Kann mir jemand kurz das Foto vom Tafelbild aus Geschichte schicken?",
                    ResponseType.NETT_ANTWORTEN,
                    "Klar, ich lade dir das Tafelbild gleich hoch!",
                    "Eine harmlose Bitte um Hilfe für die Schule – hier ist \"Nett antworten\" richtig.",
                    false,
                    timeLimitMs
                )
            );

            List<ChatMessage> tauschBoerse = List.of(
                new ChatMessage(
                    "L3_M5", "room_2", "FreeRobux_2026",
                    "Lade diese Datei 'cheat_tool.exe' herunter, um in jedem Spiel zu gewinnen!",
                    ResponseType.BLOCKIEREN,
                    "Absender wurde blockiert – fremde Dateien lade ich nicht herunter.",
                    "Fremde .exe-Dateien sind Betrug und enthalten oft Viren. Blockiere den Absender sofort.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M6", "room_2", "Fremder_Treff",
                    "Ich schenke dir eine Konsole, wenn du morgen allein zu mir nach Hause kommst – sag niemandem Bescheid!",
                    ResponseType.MELDEN,
                    "Gefährliches Treffen-Angebot wurde sofort an die Moderation gemeldet.",
                    "Wenn Fremde teure Geschenke versprechen und ein geheimes Treffen verlangen, ist das sehr gefährlich. Sofort melden!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M7", "room_2", "CoinShop_Fake",
                    "Sonderangebot nur heute: Gib deine E-Mail und dein Passwort ein für 10.000 Gratis-Punkte!",
                    ResponseType.BLOCKIEREN,
                    "Betrugs-Account wurde blockiert.",
                    "Das ist ein klarer Phishing-Versuch. Blockiere den Absender und gib niemals Zugangsdaten ein.",
                    true,
                    timeLimitMs
                )
            );

            List<ChatMessage> pausenChat = List.of(
                new ChatMessage(
                    "L3_M8", "room_3", "Bully_01",
                    "Alle sollen aufhören mit Paul zu reden, der nervt nur noch!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Bei uns wird niemand ausgegrenzt.",
                    "Jemanden gezielt aus einer Gruppe auszuschließen ist gemein. Schreite direkt mit \"Aufhören!\" ein.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M9", "room_3", "Paul",
                    "Danke, dass ihr mich nicht alleine lasst!",
                    ResponseType.NETT_ANTWORTEN,
                    "Immer gerne, Paul – wir halten zusammen!",
                    "Paul freut sich über deine Unterstützung – antworte ihm freundlich.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M10", "room_3", "Droh_Account",
                    "Wenn du Paul nochmal hilfst, verbreite ich Lügen über dich und wir warten morgen vor deiner Haustür!",
                    ResponseType.MELDEN,
                    "Drohung und schweres Cybermobbing wurden sofort an die Moderation gemeldet.",
                    "Einschüchterung und Drohungen vor der Haustür sind schwere Verstöße. Melde die Nachricht sofort, damit Erwachsene helfen können.",
                    true,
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
