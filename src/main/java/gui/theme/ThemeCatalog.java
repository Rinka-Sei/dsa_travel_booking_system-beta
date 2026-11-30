package gui.theme;

import java.awt.Color;
import java.awt.Font;
import java.util.List;

/**
 * Catalog of predefined {@link Theme} instances available in the Travel Booking System.
 */
public final class ThemeCatalog {

    private static final Font SANS_PLAIN = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font SANS_BOLD = new Font("SansSerif", Font.BOLD, 12);

    /** Default unmodified JDK theme (all overrides null). */
    public static final Theme DEFAULT = new Theme(
            "Default (No Style)",
            null, null, null,
            null, null,
            null, null,
            null, null,
            null, null, null
    );

    /** Clean light theme. */
    public static final Theme LIGHT = new Theme(
            "Light",
            new Color(248, 250, 252),
            new Color(241, 245, 249),
            new Color(15, 23, 42),
            new Color(226, 232, 240),
            new Color(15, 23, 42),
            new Color(203, 213, 225),
            new Color(15, 23, 42),
            new Color(37, 99, 235),
            new Color(148, 163, 184),
            SANS_PLAIN, SANS_BOLD, SANS_PLAIN
    );

    /** Clean dark theme. */
    public static final Theme DARK = new Theme(
            "Dark",
            new Color(30, 32, 38),
            new Color(38, 41, 49),
            new Color(230, 234, 240),
            new Color(55, 60, 72),
            new Color(240, 244, 248),
            new Color(48, 52, 64),
            new Color(230, 234, 240),
            new Color(96, 165, 250),
            new Color(75, 82, 99),
            SANS_PLAIN, SANS_BOLD, SANS_PLAIN
    );

    /** Solarized Light palette. */
    public static final Theme SOLARIZED_LIGHT = new Theme(
            "Solarized Light",
            new Color(253, 246, 227),
            new Color(238, 232, 213),
            new Color(101, 123, 131),
            new Color(238, 232, 213),
            new Color(88, 110, 117),
            new Color(211, 203, 184),
            new Color(88, 110, 117),
            new Color(38, 139, 210),
            new Color(147, 161, 161),
            SANS_PLAIN, SANS_BOLD, SANS_PLAIN
    );

    /** Solarized Dark palette. */
    public static final Theme SOLARIZED_DARK = new Theme(
            "Solarized Dark",
            new Color(0, 43, 54),
            new Color(7, 54, 66),
            new Color(147, 161, 161),
            new Color(7, 54, 66),
            new Color(238, 232, 213),
            new Color(12, 70, 84),
            new Color(238, 232, 213),
            new Color(38, 139, 210),
            new Color(88, 110, 117),
            SANS_PLAIN, SANS_BOLD, SANS_PLAIN
    );

    /** Gruvbox Light palette. */
    public static final Theme GRUVBOX_LIGHT = new Theme(
            "Gruvbox Light",
            new Color(251, 241, 199),
            new Color(235, 219, 178),
            new Color(60, 56, 54),
            new Color(213, 196, 161),
            new Color(40, 40, 40),
            new Color(189, 174, 147),
            new Color(40, 40, 40),
            new Color(214, 93, 14),
            new Color(168, 153, 132),
            SANS_PLAIN, SANS_BOLD, SANS_PLAIN
    );

    /** Gruvbox Dark palette. */
    public static final Theme GRUVBOX_DARK = new Theme(
            "Gruvbox Dark",
            new Color(40, 40, 40),
            new Color(60, 56, 54),
            new Color(235, 219, 178),
            new Color(80, 73, 69),
            new Color(251, 241, 199),
            new Color(102, 92, 84),
            new Color(251, 241, 199),
            new Color(254, 128, 25),
            new Color(124, 111, 100),
            SANS_PLAIN, SANS_BOLD, SANS_PLAIN
    );

    /** Dracula palette. */
    public static final Theme DRACULA = new Theme(
            "Dracula",
            new Color(40, 42, 54),
            new Color(52, 55, 70),
            new Color(248, 248, 242),
            new Color(68, 71, 90),
            new Color(248, 248, 242),
            new Color(98, 114, 164),
            new Color(248, 248, 242),
            new Color(189, 147, 249),
            new Color(98, 114, 164),
            SANS_PLAIN, SANS_BOLD, SANS_PLAIN
    );

    /** Nord palette. */
    public static final Theme NORD = new Theme(
            "Nord",
            new Color(46, 52, 64),
            new Color(59, 66, 82),
            new Color(236, 239, 244),
            new Color(67, 76, 94),
            new Color(236, 239, 244),
            new Color(76, 86, 106),
            new Color(236, 239, 244),
            new Color(136, 192, 208),
            new Color(76, 86, 106),
            SANS_PLAIN, SANS_BOLD, SANS_PLAIN
    );

    private static final List<Theme> ALL = List.of(
            DEFAULT,
            LIGHT,
            DARK,
            SOLARIZED_LIGHT,
            SOLARIZED_DARK,
            GRUVBOX_LIGHT,
            GRUVBOX_DARK,
            DRACULA,
            NORD
    );

    private ThemeCatalog() {
    }

    /**
     * Returns all available predefined themes, with {@link #DEFAULT} first.
     *
     * @return unmodifiable list of themes
     */
    public static List<Theme> getAll() {
        return ALL;
    }

    /**
     * Looks up a theme by its display name.
     *
     * @param name theme display name
     * @return matching {@link Theme}, or {@link #DEFAULT} if not found
     */
    public static Theme getByName(String name) {
        if (name == null) {
            return DEFAULT;
        }
        for (Theme theme : ALL) {
            if (theme.getName().equals(name)) {
                return theme;
            }
        }
        return DEFAULT;
    }
}
