package gui.theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;

/**
 * Helper utility that builds a compact live-preview panel for a selected {@link Theme}.
 */
public final class ThemePreviewUtil {

    private ThemePreviewUtil() {
    }

    /**
     * Builds a 300x120 preview {@link JPanel} using absolute positioning ({@code setLayout(null)})
     * displaying the theme's background, foreground, button, and table-header colors.
     *
     * @param theme the theme to preview
     * @return configured preview {@link JPanel}
     */
    public static JPanel preview(Theme theme) {
        Theme t = (theme != null) ? theme : ThemeCatalog.DEFAULT;
        boolean isDefault = (t.getBackground() == null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setSize(300, 120);
        if (!isDefault) {
            panel.setBackground(t.getPanelBackground());
            panel.setBorder(BorderFactory.createLineBorder(t.getBorder(), 1));
        } else {
            panel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        }

        JLabel headerPreview = new JLabel("  Table Header Preview");
        headerPreview.setBounds(10, 10, 280, 24);
        headerPreview.setOpaque(true);
        if (!isDefault) {
            headerPreview.setBackground(t.getTableHeaderBackground());
            headerPreview.setForeground(t.getTableHeaderForeground());
            headerPreview.setFont(t.getButtonFont());
        }
        panel.add(headerPreview);

        JLabel textPreview = new JLabel("Sample foreground text");
        textPreview.setBounds(10, 44, 280, 22);
        if (!isDefault) {
            textPreview.setForeground(t.getForeground());
            textPreview.setFont(t.getLabelFont());
        }
        panel.add(textPreview);

        JButton btnPreview = new JButton("Sample Button");
        btnPreview.setBounds(10, 76, 150, 28);
        btnPreview.setEnabled(false);
        if (!isDefault) {
            btnPreview.setBackground(t.getButtonBackground());
            btnPreview.setForeground(t.getButtonForeground());
            btnPreview.setFont(t.getButtonFont());
        }
        panel.add(btnPreview);

        return panel;
    }
}
