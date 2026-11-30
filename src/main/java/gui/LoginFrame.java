package gui;

import gui.theme.Theme;
import gui.theme.ThemeApplier;
import gui.theme.ThemeManager;
import model.User;
import service.CustomerRegistryService;
import service.PasswordUtil;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

/**
 * Login and registration view for authentication in the Travel Booking System.
 * Supports role-based authentication (ADMIN and CUSTOMER), rate-limited login throttling,
 * password complexity policy enforcement, and integration with {@code ds.CustomerHashTable}.
 */
public class LoginFrame extends JFrame implements ActionListener {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;
    private final CustomerRegistryService customerService = new CustomerRegistryService();

    private int failedAttempts = 0;
    private Timer throttleTimer = null;
    private int throttleSecondsRemaining = 0;

    /**
     * Constructs and initializes the LoginFrame window and components.
     */
    public LoginFrame() {
        setTitle("Travel Booking System - Login");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        URL iconUrl = getClass().getResource("/assets/app_icon.png");
        if (iconUrl != null) {
            this.setIconImage(new ImageIcon(iconUrl).getImage());
        } else {
            System.err.println("Warning: /assets/app_icon.png resource not found.");
        }

        loadUsersIntoHashTable();
        initUI();
        ThemeManager.getInstance().addListener(this::applyTheme);
        applyTheme(ThemeManager.getInstance().getCurrentTheme());
    }

    private void applyTheme(Theme t) {
        ThemeApplier.apply(this, t);
    }

    /**
     * Loads existing users from the MySQL database into the hash table cache via {@link CustomerRegistryService}.
     */
    private void loadUsersIntoHashTable() {
        try {
            customerService.loadUsersIntoCache();
        } catch (Exception ex) {
            ThemeApplier.showMessageDialog(this, "Database Connection Error: " + ex.getMessage());
        }
    }

    /**
     * Initializes absolute-positioned Swing UI elements.
     */
    private void initUI() {
        JLabel lblTitle = new JLabel("TRAVEL BOOKING SYSTEM LOGIN");
        lblTitle.setBounds(110, 30, 250, 30);
        add(lblTitle);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(80, 90, 80, 25);
        add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(170, 90, 180, 25);
        add(txtUsername);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(80, 135, 80, 25);
        add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(170, 135, 180, 25);
        add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(100, 190, 110, 30);
        btnLogin.addActionListener(this);
        add(btnLogin);

        btnRegister = new JButton("Register");
        btnRegister.setBounds(230, 190, 100, 30);
        btnRegister.addActionListener(this);
        add(btnRegister);

        // Bind Enter key as default trigger for the Login button
        getRootPane().setDefaultButton(btnLogin);
    }

    /**
     * Triggers the 30-second brute-force throttling lockout on the login button.
     */
    private void triggerThrottleLockout() {
        btnLogin.setEnabled(false);
        throttleSecondsRemaining = 30;
        btnLogin.setText("Login (" + throttleSecondsRemaining + "s)");

        if (throttleTimer != null && throttleTimer.isRunning()) {
            throttleTimer.stop();
        }

        throttleTimer = new Timer(1000, e -> {
            throttleSecondsRemaining--;
            if (throttleSecondsRemaining <= 0) {
                throttleTimer.stop();
                btnLogin.setText("Login");
                btnLogin.setEnabled(true);
                failedAttempts = 0;
            } else {
                btnLogin.setText("Login (" + throttleSecondsRemaining + "s)");
            }
        });
        throttleTimer.start();

        ThemeApplier.showMessageDialog(this,
                "Too many failed login attempts (3). Login temporarily locked for 30 seconds.",
                "Security Alert: Throttling Active",
                JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Handles user interaction events for login and registration buttons.
     *
     * @param e the ActionEvent triggered by clicking login or register
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnLogin) {
            String user = txtUsername.getText().trim();
            char[] passChars = txtPassword.getPassword();
            String pass = new String(passChars).trim();

            User u = null;
            try {
                u = customerService.authenticate(user, pass);
            } catch (Exception ignored) {}

            if (u != null) {
                failedAttempts = 0;
                if (throttleTimer != null && throttleTimer.isRunning()) {
                    throttleTimer.stop();
                }
                ThemeApplier.showMessageDialog(this, "Login Successful! Welcome " + u.getUsername());
                MainFrame mainFrame = new MainFrame(u.getUsername(), u.getRole());
                mainFrame.setVisible(true);
                this.dispose();
            } else {
                failedAttempts++;
                if (failedAttempts >= 3) {
                    triggerThrottleLockout();
                } else {
                    int remaining = 3 - failedAttempts;
                    ThemeApplier.showMessageDialog(this,
                            "Invalid credentials! (" + remaining + " attempt" + (remaining > 1 ? "s" : "") + " remaining before lockout)",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (e.getSource() == btnRegister) {
            String user = txtUsername.getText().trim();
            char[] passChars = txtPassword.getPassword();
            String pass = new String(passChars).trim();

            if (user.isEmpty() || pass.isEmpty()) {
                ThemeApplier.showMessageDialog(this, "Fields cannot be empty.");
                return;
            }

            // Enforce registration password strength policy
            String policyError = PasswordUtil.validatePasswordStrength(user, pass);
            if (policyError != null) {
                ThemeApplier.showMessageDialog(this, policyError, "Password Strength Requirement", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                customerService.registerCustomer(user, pass);

                txtUsername.setText("");
                txtPassword.setText("");
                ThemeApplier.showMessageDialog(this, "Customer Registered Successfully!");
            } catch (Exception ex) {
                ThemeApplier.showMessageDialog(this, "Registration failed or user exists: " + ex.getMessage());
            }
        }
    }
}
