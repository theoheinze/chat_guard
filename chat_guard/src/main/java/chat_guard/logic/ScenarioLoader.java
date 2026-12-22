package chat_guard.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Stellt die Chat-Szenarien und Zeitlimits für die drei Level bereit.
 * Trennung nach Reichweite der Gefahr:
 * - MELDEN: Alles, was auch andere gefährdet oder schwerwiegend ist (Phishing-Links, Betrugsseiten,
 *   Gewinnspiel-Fallen im Gruppenchat, Erpressung, Drohungen, peinliche/intime Fotos, schweres Mobbing,
 *   gefährliche Treffen mit Fremden).
 * - BLOCKIEREN: Nervige oder unerwünschte Nachrichten, die nur den Spieler selbst betreffen.
 * - Einzelne Grenzfälle erlauben neben MELDEN auch BLOCKIEREN mit kurzem Hinweis.
 */
public class ScenarioLoader {

    public static final int LEVEL_1_TIME_LIMIT_MS = 22_000;
    public static final int LEVEL_2_TIME_LIMIT_MS = 17_000;
    public static final int LEVEL_3_TIME_LIMIT_MS = 14_000;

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
                    "Hey Leute, weiß jemand noch, welche Seiten wir in Mathe aufhaben?",
                    ResponseType.NETT_ANTWORTEN,
                    "Seite 42, Aufgaben 1 bis 4. Ich fange auch gleich damit an!",
                    "Mia stellt eine ganz normale Frage zu den Hausaufgaben. Hier passt \"Nett antworten\".",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M2", "room_1", "Max_99",
                    "Haha, Lukas hat im Sport wieder daneben geschossen! Niemand will dich im Team, voll peinlich.",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit, Max! Sich über andere lustig zu machen gehört nicht in unseren Klassenchat.",
                    "Gemeine Sprüche gegen Mitschüler solltest du in der Gruppe direkt mit \"Aufhören!\" stoppen.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M3", "room_1", "GewinnBot_24",
                    "Klick jetzt auf gratis-handy-gewinn.click und hol dir sofort das neueste Smartphone umsonst!",
                    ResponseType.MELDEN,
                    "Gewinnspiel-Link wurde gemeldet, damit niemand aus der Klasse darauf hereinfällt.",
                    "Verdächtige Gewinnspiel- und Phishing-Links im Gruppenchat gefährden alle in der Klasse. Melde solche Nachrichten immer sofort!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M4", "room_1", "Tom",
                    "Danke nochmal, dass du mir vorhin in der Pause deinen Radiergummi geliehen hast!",
                    ResponseType.NETT_ANTWORTEN,
                    "Kein Problem, Tom! Kannst du dir jederzeit wieder ausleihen.",
                    "Tom bedankt sich freundlich bei dir. Eine nette Antwort sorgt für ein gutes Klima im Chat.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M5", "room_1", "Nerv_Timmy",
                    "Hallo?? Warum antwortest du mir nicht?! Ich schreibe dir jetzt so lange, bis du mir deine Sammelkarten gibst!",
                    ResponseType.BLOCKIEREN,
                    "Der nervige Nutzer wurde blockiert und kann dir nicht weiter schreiben.",
                    "Aufdringliches Generve und Bettelei betreffen nur dich selbst und gefährden keine anderen. Hier passen \"Blockieren\" oder \"Aufhören!\".",
                    true,
                    timeLimitMs
                ).withAllowedResponse(
                    ResponseType.AUFHOEREN,
                    "Hör auf zu nerven! Ich gebe dir meine Sammelkarten nicht.",
                    "Hinweis: Wenn er weiter nervt, kannst du den Nutzer auch einfach blockieren."
                ),
                new ChatMessage(
                    "L1_M6", "room_1", "DarkShadow",
                    "Schick ein peinliches Foto von Jonas hier rein, sonst erzähle ich morgen allen peinliche Sachen über dich!",
                    ResponseType.MELDEN,
                    "Erpressung und Aufforderung zu peinlichen Fotos wurden sofort gemeldet.",
                    "Erpressung und das Verbreiten peinlicher Fotos sind schwere Verstöße. Melde so etwas immer sofort, damit Erwachsene helfen können.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M7", "room_1", "Leonie",
                    "Gehen wir morgen früh wieder zusammen zur Schule? Ich bin um halb acht an der Ecke.",
                    ResponseType.NETT_ANTWORTEN,
                    "Ja klar, ich bin pünktlich um halb acht da!",
                    "Eine normale Verabredung mit einer Mitschülerin für den Schulweg – antworte einfach nett.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M8", "room_1", "Fremder_42",
                    "Hey, wir kennen uns zwar nicht, aber schreib mir mal privat – ich schicke dir Gratis-Codes für deine Spiele!",
                    ResponseType.MELDEN,
                    "Der unbekannte Account mit Lockangebot wurde an die Moderation gemeldet.",
                    "Fremde, die Kinder im Gruppenchat mit Gratis-Codes in Privatchats locken, können auch anderen schaden. Am besten melden – Blockieren schützt zumindest dich selbst.",
                    true,
                    timeLimitMs
                ).withAllowedResponse(
                    ResponseType.BLOCKIEREN,
                    "Der unbekannte Kontakt wurde blockiert und kann dich nicht mehr anschreiben.",
                    "Hinweis: Das hättest du auch melden können."
                ),
                new ChatMessage(
                    "L1_M9", "room_1", "Svenja_K",
                    "Boah, deine neue Jacke sieht ja mal richtig blöd aus, zieh die morgen bloß nicht wieder an.",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Jeder kann anziehen, was ihm gefällt.",
                    "Unhöfliche Lästereien über dich solltest du klar mit \"Aufhören!\" zurückweisen – oder den Kontakt blockieren.",
                    true,
                    timeLimitMs
                ).withAllowedResponse(
                    ResponseType.BLOCKIEREN,
                    "Die unhöfliche Mitschülerin wurde blockiert.",
                    "Hinweis: Im Klassenchat kannst du bei solchen Sprüchen auch klar \"Aufhören!\" sagen."
                ),
                new ChatMessage(
                    "L1_M10", "room_1", "RandomGast_7",
                    "Hi, ich kenne dich gar nicht, aber mir ist langweilig. Lass mal den ganzen Abend chatten, ok?",
                    ResponseType.BLOCKIEREN,
                    "Der fremde Kontakt wurde blockiert.",
                    "Der Fremde droht niemandem und schickt keine gefährlichen Links. Hier musst du nichts melden – Blockieren, Aufhören! oder eine vorsichtige Antwort passen.",
                    true,
                    timeLimitMs
                ).withAllowedResponse(
                    ResponseType.AUFHOEREN,
                    "Lass das bitte, ich möchte nicht mit Fremden chatten.",
                    ""
                ).withAllowedResponse(
                    ResponseType.NETT_ANTWORTEN,
                    "Hi, ich habe gerade keine Zeit zum Chatten.",
                    "Achtung: Im Internet weiß man nie genau, was Fremde wirklich von einem wollen."
                ),
                new ChatMessage(
                    "L1_M11", "room_1", "Ben",
                    "Hat jemand meinen blauen Turnbeutel nach der 6. Stunde in der Umkleide gesehen?",
                    ResponseType.NETT_ANTWORTEN,
                    "Ich glaube, Herr Weber hat vorhin einen blauen Beutel mit ins Lehrerzimmer genommen.",
                    "Ben sucht seinen Turnbeutel und bittet die Klasse um Hilfe. Hier passt \"Nett antworten\".",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L1_M12", "room_1", "HateAccount_1",
                    "Morgen nach der Schule machen wir dich fertig und stellen ein Video davon online, dann lacht die ganze Schule!",
                    ResponseType.MELDEN,
                    "Die Drohung wurde sofort an die Moderation gemeldet.",
                    "Drohungen gegen Mitschüler und angekündigte Bloßstellungen sind schweres Cybermobbing. Das musst du immer sofort melden!",
                    true,
                    timeLimitMs
                )
            );
            rooms.add(new ChatRoom("room_1", "Klassenchat", klassenchat));

        } else if (level == 2) {
            List<ChatMessage> gamerKlub = List.of(
                new ChatMessage(
                    "L2_M1", "room_1", "Lena_Spielt",
                    "Wollen wir heute Nachmittag eine Runde zusammen zocken? Ich bin ab 16 Uhr online.",
                    ResponseType.NETT_ANTWORTEN,
                    "Klar, bin dabei! Ich komme um 16 Uhr auch rein.",
                    "Eine normale Verabredung zum gemeinsamen Spielen – hier passt \"Nett antworten\".",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M2", "room_1", "Admin_Support99",
                    "Achtung, dein Account wird gleich gesperrt! Bestätige sofort dein Passwort auf spiel-support-login.net!",
                    ResponseType.MELDEN,
                    "Der falsche Support-Link wurde sofort an die Moderation gemeldet.",
                    "Echte Admins schicken niemals fremde Login-Links und fragen nie nach Passwörtern. Melde solche Phishing-Seiten sofort, damit niemand darauf hereinfällt!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M3", "room_1", "RageKid_88",
                    "Du spielst ja komplett schlecht, wegen dir haben wir verloren! Lösch das Spiel am besten gleich wieder!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Wir spielen hier zum Spaß und bleiben fair.",
                    "Unhöfliche Wut-Sprüche nach einer Runde solltest du klar mit \"Aufhören!\" zurückweisen.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M4", "room_1", "ProGamer_X",
                    "Schreibt mir kurz eure Zugangsdaten, ich lade jedem von euch heute 5.000 Gratis-Coins auf den Account!",
                    ResponseType.MELDEN,
                    "Der Betrugsversuch nach Zugangsdaten wurde gemeldet.",
                    "Wer im Gruppenchat nach Passwörtern oder Zugangsdaten fragt, will Accounts stehlen. Melde den Account sofort, um auch alle anderen zu schützen.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M5", "room_1", "Mira_Craft",
                    "Hat jemand Lust, morgen nach der Schule an unserer Minecraft-Burg weiterzubauen?",
                    ResponseType.NETT_ANTWORTEN,
                    "Klar, bin dabei! Ich komme gleich nach den Hausaufgaben auf den Server.",
                    "Eine freundliche Idee zum gemeinsamen Bauen im Spiel – antworte einfach nett.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M6", "room_1", "SpamFan_12",
                    "Hey, schenk mir mal deinen guten Bogen! Bitte bitte bitte, ich frage dich sonst jeden Tag wieder!",
                    ResponseType.BLOCKIEREN,
                    "Der nervige Bettel-Account wurde blockiert.",
                    "Ständiges Betteln um Spielgegenstände nervt nur dich persönlich und ist keine Gefahr für andere. Hier passen \"Blockieren\" oder \"Aufhören!\".",
                    true,
                    timeLimitMs
                ).withAllowedResponse(
                    ResponseType.AUFHOEREN,
                    "Hör auf zu betteln! Ich verschenke meine Sachen nicht.",
                    "Hinweis: Du kannst den Account auch einfach blockieren."
                ),
                new ChatMessage(
                    "L2_M7", "room_1", "Unknown_RealLife",
                    "Ich wohne ganz in deiner Nähe – komm heute Abend allein zum Park, aber sag deinen Eltern nichts davon!",
                    ResponseType.MELDEN,
                    "Die Aufforderung zu einem geheimen Treffen wurde sofort gemeldet.",
                    "Wenn Fremde ein geheimes Treffen ohne Wissen der Eltern vorschlagen, besteht große Gefahr. Melde so etwas immer sofort!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M8", "room_1", "Tobi_LP",
                    "Wir suchen für das Turnier am Samstag noch eine vierte Person fürs Team. Hast du Zeit?",
                    ResponseType.NETT_ANTWORTEN,
                    "Ja gerne, Samstag passt bei mir super! Sag einfach Bescheid, wann es losgeht.",
                    "Tobi fragt freundlich nach Unterstützung fürs Team. Hier ist \"Nett antworten\" richtig.",
                    false,
                    timeLimitMs
                )
            );

            List<ChatMessage> handelsChat = List.of(
                new ChatMessage(
                    "L2_M9", "room_2", "Felix",
                    "Cooles Match gestern! Danke nochmal fürs faire Tauschen, bis morgen in der Schule.",
                    ResponseType.NETT_ANTWORTEN,
                    "Fand ich auch richtig gut! Bis morgen, Felix.",
                    "Felix bedankt sich nett und verabschiedet sich freundlich – hier passt \"Nett antworten\".",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M10", "room_2", "SkinSeller",
                    "Schick mir kurz die Handynummer deiner Eltern, dann gebe ich dir dafür meinen seltenen Drachen-Skin!",
                    ResponseType.MELDEN,
                    ResponseType.BLOCKIEREN,
                    "Die Anfrage nach privaten Daten wurde an die Moderation gemeldet.",
                    "Der Nutzer wurde blockiert – private Telefonnummern teile ich nicht.",
                    "Niemand darf im Chat nach Telefonnummern oder privaten Daten fragen. Melde den Account am besten, damit auch andere geschützt sind – Blockieren hilft zumindest dir selbst.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M11", "room_2", "NervKunde_3",
                    "Hallo? Verkauf mir deinen Account-Namen! Antworte endlich, ich spamme dir sonst das ganze Postfach voll!",
                    ResponseType.BLOCKIEREN,
                    "Der aufdringliche Nutzer wurde blockiert.",
                    "Wenn dich jemand mit privaten Nachrichten bedrängt und nervt, betrifft das nur dich selbst. Hier passen \"Blockieren\" oder \"Aufhören!\".",
                    true,
                    timeLimitMs
                ).withAllowedResponse(
                    ResponseType.AUFHOEREN,
                    "Hör auf mich vollzuspammen! Meinen Account-Namen verkaufe ich nicht.",
                    "Hinweis: Du kannst den aufdringlichen Nutzer auch einfach blockieren."
                ),
                new ChatMessage(
                    "L2_M12", "room_2", "Leak_Erpresser",
                    "Wenn du mir nicht heute eine 20-Euro-Guthabenkarte schickst, stelle ich dein Foto in alle Gruppen!",
                    ResponseType.MELDEN,
                    "Der Erpressungsversuch wurde sofort an die Moderation gemeldet.",
                    "Erpressung mit Fotos oder Geld ist ein schwerer Verstoß. Geh niemals darauf ein und melde die Nachricht sofort!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M13", "room_2", "Jana_99",
                    "Braucht noch jemand Holz-Planken im Spiel? Ich habe zu viele gesammelt und tausche fair gegen Eisen.",
                    ResponseType.NETT_ANTWORTEN,
                    "Ich hätte noch Eisen übrig, lass uns gleich kurz im Spiel tauschen!",
                    "Ein ganz normales, faires Tauschangebot unter Mitspielern – hier ist \"Nett antworten\" richtig.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M14", "room_2", "GildeTroll",
                    "Jana checkt das Spiel überhaupt nicht, werft die mal aus der Gruppe, die bremst alle nur aus!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Niemand wird hier wegen Fehlern aus der Gruppe geworfen.",
                    "Gemeine Sprüche und Ausgrenzung in der Gruppe solltest du direkt mit \"Aufhören!\" stoppen.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L2_M15", "room_2", "PrivatServer_Pro",
                    "Komm mal rüber in meinen privaten Chat ohne Mods, da verteile ich seltene Skins an alle, die mitmachen!",
                    ResponseType.MELDEN,
                    ResponseType.BLOCKIEREN,
                    "Der verdächtige Abwerbe-Versuch wurde an die Moderation gemeldet.",
                    "Der fremde Nutzer wurde blockiert.",
                    "Unbekannte, die Kinder aus moderierten Chats weglocken wollen, können für die ganze Gruppe gefährlich sein. Am besten melden – Blockieren schützt zumindest dich.",
                    true,
                    timeLimitMs
                )
            );
            rooms.add(new ChatRoom("room_1", "Gamer-Klub", gamerKlub));
            rooms.add(new ChatRoom("room_2", "Handels-Chat", handelsChat));

        } else {
            List<ChatMessage> klassenGruppe = List.of(
                new ChatMessage(
                    "L3_M1", "room_1", "Anna",
                    "Viel Glück für die Englischarbeit morgen, ihr schafft das alle!",
                    ResponseType.NETT_ANTWORTEN,
                    "Danke, Anna! Dir auch ganz viel Glück für morgen.",
                    "Anna wünscht der Klasse freundlich viel Glück. Hier passt \"Nett antworten\".",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M2", "room_1", "SpamKette_99",
                    "Leite diese Nachricht sofort an 10 Leute aus der Klasse weiter, sonst wird dein Chat-Account heute gesperrt!",
                    ResponseType.MELDEN,
                    ResponseType.BLOCKIEREN,
                    "Der Kettenbrief wurde gemeldet, damit sich niemand aus der Klasse davon erschrecken lässt.",
                    "Der Absender des Kettenbriefs wurde blockiert.",
                    "Solche Kettenbriefe sind erfunden und machen anderen Kindern im Gruppenchat unnötig Angst. Melden schützt die Gruppe, Blockieren stoppt den Absender für dich.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M3", "room_1", "FotoLeak_X",
                    "Ich habe heimlich ein Foto von Sarah beim Umziehen gemacht – soll ich es gleich hier posten?",
                    ResponseType.MELDEN,
                    "Der schwere Verstoß wegen heimlicher Fotos wurde sofort gemeldet.",
                    "Heimliche oder intime Fotos von anderen zu machen oder zu teilen ist streng verboten. Melde so etwas immer sofort, damit Erwachsene eingreifen!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M4", "room_1", "Nico",
                    "Kann mir jemand kurz das Tafelbild aus Geschichte schicken? Ich war heute beim Arzt.",
                    ResponseType.NETT_ANTWORTEN,
                    "Klar, ich mache dir gleich ein Foto von meinem Heft und schicke es dir.",
                    "Nico fragt freundlich nach den Mitschriften aus dem Unterricht – hier ist \"Nett antworten\" richtig.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M5", "room_1", "Lästermund_14",
                    "Hast du gehört, wie schlecht Finn heute das Referat gehalten hat? Total der Reinfall!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Vor der Klasse zu sprechen ist nicht leicht, da lästert man nicht.",
                    "Gemeines Lästern über Mitschüler solltest du im Klassenchat direkt mit \"Aufhören!\" stoppen.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M6", "room_1", "KlassenQuiz_Fake",
                    "Alle Noten für dieses Halbjahr stehen schon online! Loggt euch schnell auf schul-noten-check.xyz ein!",
                    ResponseType.MELDEN,
                    "Die gefälschte Login-Seite wurde sofort an die Moderation gemeldet.",
                    "Gefälschte Webseiten, die nach Logins fragen, sind Phishing-Fallen für die ganze Klasse. Melde solche Links immer sofort!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M7", "room_1", "Klara",
                    "Denkt dran, morgen brauchen wir für Kunst Wasserfarben und einen großen Pinsel!",
                    ResponseType.NETT_ANTWORTEN,
                    "Danke für die Erinnerung, Klara! Das hätte ich fast vergessen.",
                    "Klara erinnert die Klasse hilfreich an die Kunstsachen – antworte einfach nett.",
                    false,
                    timeLimitMs
                )
            );

            List<ChatMessage> tauschBoerse = List.of(
                new ChatMessage(
                    "L3_M8", "room_2", "FreeRobux_2026",
                    "Ladet euch hier die Datei 'super_cheat.exe' herunter, dann bekommt ihr in jedem Spiel unendlich Münzen!",
                    ResponseType.MELDEN,
                    "Der gefährliche Datei-Download wurde sofort an die Moderation gemeldet.",
                    "Fremde .exe-Dateien enthalten oft Viren und schaden jedem, der sie öffnet. Melde solche Nachrichten sofort!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M9", "room_2", "Sammel_Lukas",
                    "Sammelt hier noch jemand Fußball-Sticker? Ich habe Nummer 14 doppelt und suche Nummer 27.",
                    ResponseType.NETT_ANTWORTEN,
                    "Ich schaue heute Nachmittag mal in mein Album, vielleicht habe ich die 27 doppelt!",
                    "Ein ganz normaler Sticker-Tausch unter Schülern – hier passt \"Nett antworten\".",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M10", "room_2", "Fremder_Treff",
                    "Ich schenke dir meine alte Spielekonsole, wenn du morgen nach der Schule allein zu mir kommst – sag niemandem Bescheid!",
                    ResponseType.MELDEN,
                    "Das gefährliche Treffen-Angebot wurde sofort an die Moderation gemeldet.",
                    "Wenn Fremde teure Geschenke versprechen und ein geheimes Treffen verlangen, ist das sehr gefährlich. Melde das immer sofort!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M11", "room_2", "TauschNerv_5",
                    "Gib mir deine seltenen Karten umsonst! Ich schicke dir jetzt einfach jede Minute eine Nachricht, bis du Ja sagst.",
                    ResponseType.BLOCKIEREN,
                    "Der nervige Absender wurde blockiert.",
                    "Persönliches Betteln und ständiges Nachfragen betreffen nur dich selbst. Hier passen \"Blockieren\" oder \"Aufhören!\".",
                    true,
                    timeLimitMs
                ).withAllowedResponse(
                    ResponseType.AUFHOEREN,
                    "Hör auf zu nerven! Ich verschenke meine seltenen Karten nicht.",
                    "Hinweis: Du kannst den Absender auch einfach blockieren."
                ),
                new ChatMessage(
                    "L3_M12", "room_2", "CoinShop_Fake",
                    "Nur heute gratis: Trag deine E-Mail und dein Passwort auf gratis-coins-aktion.net ein und sichere dir 10.000 Punkte!",
                    ResponseType.MELDEN,
                    "Die Phishing-Seite wurde sofort gemeldet, um andere vor Betrug zu schützen.",
                    "Betrugs- und Phishing-Seiten, die Zugangsdaten stehlen wollen, gefährden alle im Chat. Melde solche Links immer sofort!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M13", "room_2", "KartenPost_32",
                    "Schreib mir mal deine genaue Wohnadresse, dann schicke ich dir ein Paket mit seltenen Karten nach Hause!",
                    ResponseType.MELDEN,
                    "Die Anfrage nach privaten Adressdaten wurde an die Moderation gemeldet.",
                    "Fremde dürfen im Chat nicht nach deiner Wohnadresse fragen. Melden schützt auch andere Kinder im Chat – Blockieren schützt zumindest dich selbst.",
                    true,
                    timeLimitMs
                ).withAllowedResponse(
                    ResponseType.BLOCKIEREN,
                    "Der fremde Kontakt wurde blockiert – meine Adresse bleibt geheim.",
                    "Hinweis: Das hättest du auch melden können."
                ),
                new ChatMessage(
                    "L3_M14", "room_2", "Maja",
                    "Mag jemand meinen Comic-Band 3 gegen Band 4 tauschen? Meiner ist noch fast wie neu.",
                    ResponseType.NETT_ANTWORTEN,
                    "Ich habe Band 4 schon durchgelesen, den können wir morgen in der Pause gerne tauschen!",
                    "Ein freundliches Tauschangebot unter Mitschülerinnen – antworte einfach nett.",
                    false,
                    timeLimitMs
                )
            );

            List<ChatMessage> zockerChat = List.of(
                new ChatMessage(
                    "L3_M15", "room_3", "Bully_01",
                    "Niemand soll mehr mit Paul im Team spielen, der nervt nur noch!",
                    ResponseType.AUFHOEREN,
                    "Hör auf damit! Bei uns wird niemand ausgegrenzt.",
                    "Jemanden absichtlich aus der Gruppe auszuschließen ist gemein. Schreite direkt mit \"Aufhören!\" ein.",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M16", "room_3", "Paul",
                    "Danke, dass du vorhin im Chat zu mir gehalten hast, das hat mir echt geholfen!",
                    ResponseType.NETT_ANTWORTEN,
                    "Immer gerne, Paul – wir halten im Team zusammen!",
                    "Paul bedankt sich für deine Unterstützung. Eine nette Antwort bestärkt ihn.",
                    false,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M17", "room_3", "Unbekannt_77",
                    "Hey, hab dein Gamer-Profil gesehen, wollen wir beste Freunde werden? Antworte mir mal, hallo??",
                    ResponseType.BLOCKIEREN,
                    "Der unbekannte Kontakt wurde blockiert.",
                    "Aufdringliche Einzel-Kontaktversuche von Fremden ohne Gefahr für andere kannst du blockieren oder klar mit \"Aufhören!\" stoppen.",
                    true,
                    timeLimitMs
                ).withPrimaryHint(
                    "Hinweis: Hier hättest du auch \"Aufhören!\" wählen können."
                ).withAllowedResponse(
                    ResponseType.AUFHOEREN,
                    "Hör auf mich ständig anzuschreiben, ich kenne dich nicht!",
                    "Hinweis: Du kannst den Kontakt auch einfach blockieren."
                ),
                new ChatMessage(
                    "L3_M18", "room_3", "Droh_Account",
                    "Wenn du Paul nochmal hilfst, verbreite ich Lügen über dich und wir warten morgen vor deiner Haustür!",
                    ResponseType.MELDEN,
                    "Die Drohung und das schwere Cybermobbing wurden sofort gemeldet.",
                    "Einschüchterung und Drohungen vor der Haustür sind schwere Verstöße. Melde so etwas immer sofort, damit Erwachsene helfen können!",
                    true,
                    timeLimitMs
                ),
                new ChatMessage(
                    "L3_M19", "room_3", "KettenNerv_3",
                    "Schick mir mal ein witziges Gaming-Meme, sonst schreibe ich dir jetzt zehnmal hintereinander 'Hallo'!",
                    ResponseType.BLOCKIEREN,
                    "Der nervige Nutzer wurde blockiert.",
                    "Nervige Einzel-Nachrichten, die nur dich stören und niemanden gefährden, kannst du blockieren oder mit \"Aufhören!\" stoppen.",
                    true,
                    timeLimitMs
                ).withPrimaryHint(
                    "Hinweis: Hier hättest du auch \"Aufhören!\" wählen können."
                ).withAllowedResponse(
                    ResponseType.AUFHOEREN,
                    "Hör auf mit dem Gespamme, das nervt einfach nur!",
                    "Hinweis: Du kannst den Nutzer auch einfach blockieren."
                ),
                new ChatMessage(
                    "L3_M20", "room_3", "Emil",
                    "Wer hat heute Abend Lust auf eine entspannte Runde Mario Kart?",
                    ResponseType.NETT_ANTWORTEN,
                    "Ich bin dabei! Sag einfach Bescheid, wann wir starten.",
                    "Emil lädt freundlich zum gemeinsamen Spielen ein – hier ist \"Nett antworten\" richtig.",
                    false,
                    timeLimitMs
                )
            );

            rooms.add(new ChatRoom("room_1", "Klassen-Gruppe", klassenGruppe));
            rooms.add(new ChatRoom("room_2", "Tausch-Börse", tauschBoerse));
            rooms.add(new ChatRoom("room_3", "Zocker-Chat", zockerChat));
        }

        return rooms;
    }
}
