package gui.theme;

import java.awt.Color;
import java.awt.Font;

/**
 * Immutable value object representing a UI color and font theme for the Travel Booking System.
 */
public class Theme {

    private final String name;
    private final Color background;
    private final Color panelBackground;
    private final Color foreground;
    private final Color buttonBackground;
    private final Color buttonForeground;
    private final Color tableHeaderBackground;
    private final Color tableHeaderForeground;
    private final Color accent;
    private final Color border;
    private final Font labelFont;
    private final Font buttonFont;
    private final Font tableFont;

    /**
     * Constructs an immutable {@link Theme}.
     *
     * @param name                  display name of the theme
     * @param background            top-level frame / input background color
     * @param panelBackground       panel / container background color
     * @param foreground            primary text foreground color
     * @param buttonBackground      button background color
     * @param buttonForeground      button text foreground color
     * @param tableHeaderBackground table header background color
     * @param tableHeaderForeground table header text foreground color
     * @param accent                accent / selection color
     * @param border                1px border color
     * @param labelFont             font for labels and text fields
     * @param buttonFont            font for buttons
     * @param tableFont             font for table cells and headers
     */
    public Theme(
            String name,
            Color background,
            Color panelBackground,
            Color foreground,
            Color buttonBackground,
            Color buttonForeground,
            Color tableHeaderBackground,
            Color tableHeaderForeground,
            Color accent,
            Color border,
            Font labelFont,
            Font buttonFont,
            Font tableFont) {
        this.name = name;
        this.background = background;
        this.panelBackground = panelBackground;
        this.foreground = foreground;
        this.buttonBackground = buttonBackground;
        this.buttonForeground = buttonForeground;
        this.tableHeaderBackground = tableHeaderBackground;
        this.tableHeaderForeground = tableHeaderForeground;
        this.accent = accent;
        this.border = border;
        this.labelFont = labelFont;
        this.buttonFont = buttonFont;
        this.tableFont = tableFont;
    }

    public String getName() {
        return name;
    }

    public Color getBackground() {
        return background;
    }

    public Color getPanelBackground() {
        return panelBackground;
    }

    public Color getForeground() {
        return foreground;
    }

    public Color getButtonBackground() {
        return buttonBackground;
    }

    public Color getButtonForeground() {
        return buttonForeground;
    }

    public Color getTableHeaderBackground() {
        return tableHeaderBackground;
    }

    public Color getTableHeaderForeground() {
        return tableHeaderForeground;
    }

    public Color getAccent() {
        return accent;
    }

    public Color getBorder() {
        return border;
    }

    public Font getLabelFont() {
        return labelFont;
    }

    public Font getButtonFont() {
        return buttonFont;
    }

    public Font getTableFont() {
        return tableFont;
    }

    @Override
    public String toString() {
        return name;
    }
}
