package gui.theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;

/**
 * Recursive component-styling helper that applies a {@link Theme} to Swing frames,
 * panels, and child controls without altering layout or bounds.
 */
public final class ThemeApplier {

    private ThemeApplier() {
    }

    /**
     * Applies the given {@link Theme} to a {@link JFrame} and all nested components.
     * When {@code theme} is {@link ThemeCatalog#DEFAULT} (or has null overrides),
     * colors and fonts are reset to {@code null} to restore JDK defaults.
     *
     * @param frame target frame
     * @param theme theme to apply
     */
    public static void apply(JFrame frame, Theme theme) {
        if (frame == null) {
            return;
        }
        Theme t = (theme != null) ? theme : ThemeCatalog.DEFAULT;
        boolean isDefault = (t.getBackground() == null);
        frame.getContentPane().setBackground(isDefault ? null : t.getBackground());
        applyToChildren(frame.getContentPane(), t, isDefault);
        frame.repaint();
    }

    /**
     * Applies the given {@link Theme} to a {@link JPanel} and all nested components.
     *
     * @param panel target panel
     * @param theme theme to apply
     */
    public static void apply(JPanel panel, Theme theme) {
        if (panel == null) {
            return;
        }
        Theme t = (theme != null) ? theme : ThemeCatalog.DEFAULT;
        boolean isDefault = (t.getBackground() == null);
        panel.setBackground(isDefault ? null : t.getPanelBackground());
        panel.setForeground(isDefault ? null : t.getForeground());
        applyToChildren(panel, t, isDefault);
        panel.repaint();
    }

    private static void applyToChildren(Container container, Theme t, boolean isDefault) {
        for (Component comp : container.getComponents()) {
            applyToComponent(comp, t, isDefault);
            if (comp instanceof Container childContainer) {
                applyToChildren(childContainer, t, isDefault);
            }
        }
    }

    private static void applyToComponent(Component comp, Theme t, boolean isDefault) {
        if (comp instanceof JButton btn) {
            btn.setBackground(isDefault ? null : t.getButtonBackground());
            btn.setForeground(isDefault ? null : t.getButtonForeground());
            btn.setFont(isDefault ? null : t.getButtonFont());
        } else if (comp instanceof JLabel lbl) {
            lbl.setForeground(isDefault ? null : t.getForeground());
            lbl.setFont(isDefault ? null : t.getLabelFont());
        } else if (comp instanceof JPasswordField || comp instanceof JTextField) {
            comp.setBackground(isDefault ? null : t.getBackground());
            comp.setForeground(isDefault ? null : t.getForeground());
            comp.setFont(isDefault ? null : t.getLabelFont());
            if (comp instanceof JComponent jc) {
                jc.setBorder(isDefault ? null : BorderFactory.createLineBorder(t.getBorder(), 1));
            }
        } else if (comp instanceof JComboBox<?> combo) {
            combo.setBackground(isDefault ? null : t.getButtonBackground());
            combo.setForeground(isDefault ? null : t.getButtonForeground());
            combo.setFont(isDefault ? null : t.getLabelFont());
        } else if (comp instanceof JTable table) {
            table.setBackground(isDefault ? null : t.getBackground());
            table.setForeground(isDefault ? null : t.getForeground());
            table.setFont(isDefault ? null : t.getTableFont());
            table.setGridColor(isDefault ? Color.LIGHT_GRAY : t.getBorder());
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                header.setBackground(isDefault ? null : t.getTableHeaderBackground());
                header.setForeground(isDefault ? null : t.getTableHeaderForeground());
                header.setFont(isDefault ? null : t.getButtonFont());
            }
        } else if (comp instanceof JScrollPane sp) {
            sp.setBackground(isDefault ? null : t.getPanelBackground());
            sp.getViewport().setBackground(isDefault ? null : t.getBackground());
            sp.setBorder(isDefault ? null : BorderFactory.createLineBorder(t.getBorder(), 1));
        } else if (comp instanceof JTabbedPane tabs) {
            tabs.setBackground(isDefault ? null : t.getPanelBackground());
            tabs.setForeground(isDefault ? null : t.getForeground());
            tabs.setFont(isDefault ? null : t.getButtonFont());
        } else if (comp instanceof JPanel p) {
            p.setBackground(isDefault ? null : t.getPanelBackground());
            p.setForeground(isDefault ? null : t.getForeground());
        }
    }
}
