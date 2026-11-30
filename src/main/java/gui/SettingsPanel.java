package gui;

import gui.theme.Theme;
import gui.theme.ThemeApplier;
import gui.theme.ThemeCatalog;
import gui.theme.ThemeManager;
import gui.theme.ThemePreviewUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Settings panel allowing users to select, preview, apply, and reset predefined UI themes.
 */
public class SettingsPanel extends JPanel implements ActionListener {

    private final MainFrame parentFrame;
    private final JComboBox<Theme> cmbThemes;
    private final JButton btnApply;
    private final JButton btnReset;
    private final JLabel lblActiveTheme;
    private final JLabel lblPersistenceNote;
    private JPanel previewContainer;

    /**
     * Constructs the SettingsPanel using absolute layout ({@code setLayout(null)}).
     *
     * @param parent the parent {@link MainFrame} dashboard container
     */
    public SettingsPanel(MainFrame parent) {
        this.parentFrame = parent;
        setLayout(null);
        setBounds(0, 0, 1005, 595);

        JLabel lblTitle = new JLabel("Appearance & Theme Settings");
        lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, 15f));
        lblTitle.setBounds(30, 25, 320, 28);
        add(lblTitle);

        JLabel lblSelect = new JLabel("Select Theme:");
        lblSelect.setBounds(30, 70, 110, 26);
        add(lblSelect);

        cmbThemes = new JComboBox<>(ThemeCatalog.getAll().toArray(new Theme[0]));
        cmbThemes.setBounds(145, 70, 240, 26);
        cmbThemes.setSelectedItem(ThemeManager.getInstance().getCurrentTheme());
        cmbThemes.addActionListener(e -> refreshPreview((Theme) cmbThemes.getSelectedItem()));
        add(cmbThemes);

        btnApply = new JButton("Apply Theme");
        btnApply.setBounds(400, 70, 130, 26);
        btnApply.addActionListener(this);
        add(btnApply);

        btnReset = new JButton("Reset to Default");
        btnReset.setBounds(542, 70, 150, 26);
        btnReset.addActionListener(this);
        add(btnReset);

        lblActiveTheme = new JLabel("Active Theme: " + ThemeManager.getInstance().getCurrentTheme().getName());
        lblActiveTheme.setBounds(30, 112, 400, 24);
        add(lblActiveTheme);

        lblPersistenceNote = new JLabel("Theme is saved automatically and restored on next launch.");
        lblPersistenceNote.setBounds(30, 142, 480, 24);
        add(lblPersistenceNote);

        JLabel lblPreviewTitle = new JLabel("Theme Preview:");
        lblPreviewTitle.setBounds(30, 185, 160, 24);
        add(lblPreviewTitle);

        previewContainer = ThemePreviewUtil.preview((Theme) cmbThemes.getSelectedItem());
        previewContainer.setBounds(30, 215, 300, 120);
        add(previewContainer);

        ThemeManager.getInstance().addListener(this::applyTheme);
        applyTheme(ThemeManager.getInstance().getCurrentTheme());
    }

    private void refreshPreview(Theme selected) {
        if (previewContainer != null) {
            remove(previewContainer);
        }
        previewContainer = ThemePreviewUtil.preview(selected);
        previewContainer.setBounds(30, 215, 300, 120);
        add(previewContainer);
        revalidate();
        repaint();
    }

    private void applyTheme(Theme t) {
        Theme active = (t != null) ? t : ThemeCatalog.DEFAULT;
        lblActiveTheme.setText("Active Theme: " + active.getName());
        ThemeApplier.apply(this, active);
        refreshPreview((Theme) cmbThemes.getSelectedItem());
    }

    /**
     * Handles Apply Theme and Reset to Default button clicks.
     *
     * @param e the ActionEvent triggered
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnApply) {
            Theme selected = (Theme) cmbThemes.getSelectedItem();
            if (selected == null) {
                selected = ThemeCatalog.DEFAULT;
            }
            ThemeManager.getInstance().applyTheme(selected);
            ThemeManager.getInstance().savePreference(selected.getName());
            if (parentFrame != null) {
                parentFrame.updateStatusBar();
            }
            ThemeApplier.showMessageDialog(this,
                    "Theme applied: " + selected.getName(),
                    "Theme Updated",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (e.getSource() == btnReset) {
            cmbThemes.setSelectedItem(ThemeCatalog.DEFAULT);
            ThemeManager.getInstance().applyTheme(ThemeCatalog.DEFAULT);
            ThemeManager.getInstance().savePreference(ThemeCatalog.DEFAULT.getName());
            if (parentFrame != null) {
                parentFrame.updateStatusBar();
            }
            ThemeApplier.showMessageDialog(this,
                    "Theme reset to " + ThemeCatalog.DEFAULT.getName() + ".",
                    "Theme Reset",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
