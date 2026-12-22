package chat_guard.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Zentrale Farbpalette und Schriftart-Verwaltung für alle GUI-Komponenten von Chat-Guard.
 * Jede Signalfarbe existiert genau einmal; helle Flächenfarben werden direkt daraus abgeleitet.
 */
public final class UiTheme {

    public static final String FONT_REGULAR_RESOURCE = "/fonts/Rubik-Regular.ttf";
    public static final String FONT_BOLD_RESOURCE = "/fonts/Rubik-Bold.ttf";

    // Vier feste Grundfarben (jeweils genau ein Farbton)
    public static final Color PRIMARY_BLUE = new Color(31, 78, 121);
    public static final Color SUCCESS_GREEN = new Color(38, 138, 62);
    public static final Color WARNING_ORANGE = new Color(214, 118, 22);
    public static final Color DANGER_RED = new Color(198, 55, 47);

    // Schlichte Neutraltöne für Hintergründe, Flächen, Rahmen und Text
    public static final Color SURFACE_WHITE = Color.WHITE;
    public static final Color BACKGROUND_LIGHT = new Color(243, 245, 248);
    public static final Color NEUTRAL_SURFACE = new Color(227, 231, 237);
    public static final Color BORDER_NEUTRAL = new Color(201, 208, 218);
    public static final Color TEXT_MUTED = new Color(90, 100, 112);
    public static final Color TEXT_DARK = new Color(34, 40, 49);

    // Dezente Flächen- und Kontrasttöne, direkt aus den vier Grundfarben abgeleitet
    public static final Color TINT_BLUE = tint(PRIMARY_BLUE, 0.11);
    public static final Color TINT_GREEN = tint(SUCCESS_GREEN, 0.11);
    public static final Color TINT_ORANGE = tint(WARNING_ORANGE, 0.12);
    public static final Color TINT_RED = tint(DANGER_RED, 0.10);
    public static final Color HEADER_SUBTITLE = tint(PRIMARY_BLUE, 0.22);
    public static final Color HEADER_ACCENT = tint(WARNING_ORANGE, 0.55);

    private static final Font BASE_REGULAR;
    private static final Font BASE_BOLD;
    private static final boolean CUSTOM_FONT_LOADED;

    static {
        Font regular = loadResourceFont(FONT_REGULAR_RESOURCE);
        Font bold = loadResourceFont(FONT_BOLD_RESOURCE);
        if (regular != null && bold != null) {
            BASE_REGULAR = regular;
            BASE_BOLD = bold;
            CUSTOM_FONT_LOADED = true;
            registerFontSafely(regular);
            registerFontSafely(bold);
        } else {
            String fallbackFamily = resolveFallbackFamily();
            BASE_REGULAR = new Font(fallbackFamily, Font.PLAIN, 14);
            BASE_BOLD = new Font(fallbackFamily, Font.BOLD, 14);
            CUSTOM_FONT_LOADED = false;
        }
    }

    private UiTheme() {
    }

    public static Font fontRegular(float size) {
        return BASE_REGULAR.deriveFont(size);
    }

    public static Font fontBold(float size) {
        return BASE_BOLD.deriveFont(size);
    }

    public static Font fontItalic(float size) {
        return BASE_REGULAR.deriveFont(Font.ITALIC, size);
    }

    public static boolean isCustomFontLoaded() {
        return CUSTOM_FONT_LOADED;
    }

    public static String getFontFamilyName() {
        return BASE_REGULAR.getFamily();
    }

    /**
     * Mischt eine Grundfarbe dezent mit Weiß (weight = Anteil der Grundfarbe zwischen 0 und 1).
     */
    public static Color tint(Color base, double weight) {
        double w = Math.max(0.0, Math.min(1.0, weight));
        int r = (int) Math.round(base.getRed() * w + 255 * (1.0 - w));
        int g = (int) Math.round(base.getGreen() * w + 255 * (1.0 - w));
        int b = (int) Math.round(base.getBlue() * w + 255 * (1.0 - w));
        return new Color(r, g, b);
    }

    /**
     * Gibt dieselbe Grundfarbe mit angepasster Deckkraft zurück.
     */
    public static Color withAlpha(Color base, int alpha) {
        int clamped = Math.max(0, Math.min(255, alpha));
        return new Color(base.getRed(), base.getGreen(), base.getBlue(), clamped);
    }

    private static Font loadResourceFont(String resourcePath) {
        try (InputStream stream = UiTheme.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                return null;
            }
            return Font.createFont(Font.TRUETYPE_FONT, stream);
        } catch (IOException | FontFormatException ignored) {
            return null;
        }
    }

    private static void registerFontSafely(Font font) {
        try {
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
        } catch (Exception ignored) {
            // Im Headless-Modus oder bei eingeschränkter Grafik-Umgebung genügt das direkte Ableiten
        }
    }

    private static String resolveFallbackFamily() {
        try {
            Set<String> available = Arrays.stream(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
            ).collect(Collectors.toSet());
            for (String candidate : new String[]{"Segoe UI", "DejaVu Sans", "Liberation Sans"}) {
                if (available.contains(candidate)) {
                    return candidate;
                }
            }
        } catch (Exception ignored) {
        }
        return Font.SANS_SERIF;
    }
}
