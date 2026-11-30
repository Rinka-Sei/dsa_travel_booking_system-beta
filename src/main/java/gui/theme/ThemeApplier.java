package gui.theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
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

    /**
     * Applies the given {@link Theme} to a {@link JDialog} and all nested components.
     *
     * @param dialog target dialog
     * @param theme  theme to apply
     */
    public static void apply(JDialog dialog, Theme theme) {
        if (dialog == null) {
            return;
        }
        Theme t = (theme != null) ? theme : ThemeCatalog.DEFAULT;
        boolean isDefault = (t.getBackground() == null);
        dialog.setBackground(isDefault ? null : t.getPanelBackground());
        dialog.getContentPane().setBackground(isDefault ? null : t.getPanelBackground());
        applyToChildren(dialog.getContentPane(), t, isDefault);
        dialog.repaint();
    }

    /**
     * Displays a themed {@link JOptionPane} information message dialog using the active theme.
     *
     * @param parentComponent parent component for dialog positioning
     * @param message         message to display
     */
    public static void showMessageDialog(Component parentComponent, Object message) {
        showMessageDialog(parentComponent, message, "Message", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Displays a themed {@link JOptionPane} message dialog using the active theme.
     *
     * @param parentComponent parent component for dialog positioning
     * @param message         message to display
     * @param title           dialog window title
     * @param messageType     {@link JOptionPane} message type constant
     */
    public static void showMessageDialog(Component parentComponent, Object message, String title, int messageType) {
        JOptionPane pane = new JOptionPane(message, messageType);
        JDialog dialog = pane.createDialog(parentComponent, title);
        apply(dialog, ThemeManager.getInstance().getCurrentTheme());
        dialog.setVisible(true);
        dialog.dispose();
    }

    /**
     * Displays a themed {@link JOptionPane} confirmation dialog using the active theme.
     *
     * @param parentComponent parent component for dialog positioning
     * @param message         confirmation message to display
     * @param title           dialog window title
     * @param optionType      {@link JOptionPane} option type constant
     * @param messageType     {@link JOptionPane} message type constant
     * @return user-selected option integer, or {@link JOptionPane#CLOSED_OPTION}
     */
    public static int showConfirmDialog(Component parentComponent, Object message, String title, int optionType, int messageType) {
        JOptionPane pane = new JOptionPane(message, messageType, optionType);
        JDialog dialog = pane.createDialog(parentComponent, title);
        apply(dialog, ThemeManager.getInstance().getCurrentTheme());
        dialog.setVisible(true);
        dialog.dispose();
        Object selectedValue = pane.getValue();
        if (selectedValue instanceof Integer val) {
            return val;
        }
        return JOptionPane.CLOSED_OPTION;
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
        } else if (comp instanceof JTextArea textArea) {
            textArea.setBackground(isDefault ? null : t.getBackground());
            textArea.setForeground(isDefault ? null : t.getForeground());
        } else if (comp instanceof JPasswordField || comp instanceof JTextField) {
            comp.setBackground(isDefault ? null : t.getBackground());
            comp.setForeground(isDefault ? null : t.getForeground());
            comp.setFont(isDefault ? null : t.getLabelFont());
            if (comp instanceof JComponent jc) {
                applyPreservingDefaultBorder(jc, t, isDefault);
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
            applyPreservingDefaultBorder(sp, t, isDefault);
        } else if (comp instanceof JTabbedPane tabs) {
            tabs.setBackground(isDefault ? null : t.getPanelBackground());
            tabs.setForeground(isDefault ? null : t.getForeground());
            tabs.setFont(isDefault ? null : t.getButtonFont());
            int selectedIndex = tabs.getSelectedIndex();
            for (int i = 0; i < tabs.getTabCount(); i++) {
                if (isDefault) {
                    tabs.setBackgroundAt(i, null);
                    tabs.setForegroundAt(i, null);
                } else {
                    tabs.setBackgroundAt(i, t.getButtonBackground());
                    // Metal LAF paints the selected tab with a light highlight, so use dark text on it.
                    tabs.setForegroundAt(i, (i == selectedIndex) ? new Color(15, 23, 42) : t.getForeground());
                }
            }
        } else if (comp instanceof JOptionPane pane) {
            pane.setBackground(isDefault ? null : t.getPanelBackground());
            pane.setForeground(isDefault ? null : t.getForeground());
        } else if (comp instanceof JPanel p) {
            p.setBackground(isDefault ? null : t.getPanelBackground());
            p.setForeground(isDefault ? null : t.getForeground());
        }
    }

    private static void applyPreservingDefaultBorder(JComponent jc, Theme t, boolean isDefault) {
        if (!Boolean.TRUE.equals(jc.getClientProperty("tbs.default.border.saved"))) {
            jc.putClientProperty("tbs.default.border", jc.getBorder());
            jc.putClientProperty("tbs.default.border.saved", Boolean.TRUE);
        }
        if (isDefault) {
            jc.setBorder((Border) jc.getClientProperty("tbs.default.border"));
        } else {
            jc.setBorder(BorderFactory.createLineBorder(t.getBorder(), 1));
        }
    }
}
