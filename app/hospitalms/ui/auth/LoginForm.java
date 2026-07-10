package hospitalms.ui.auth;

import hospitalms.config.AppConfig;
import hospitalms.controller.AuthController;
import hospitalms.model.User;
import hospitalms.security.SecurityManager;
import hospitalms.service.TelegramService;
import hospitalms.ui.dashboard.Dashboard;
import hospitalms.ui.theme.ThemeManager;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

public class LoginForm extends JFrame {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    public LoginForm() {
        super(AppConfig.APP_NAME + " - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 500);
        setResizable(false);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }
    private void buildUI() {
        JPanel panel = new JPanel(new BorderLayout());
        ThemeManager.setRole(panel, ThemeManager.ROLE_APP);

        //LEFT PANEL 
        JPanel left = new JPanel();
        ThemeManager.setRole(left, ThemeManager.ROLE_PRIMARY);
        left.setPreferredSize(new Dimension(320, 0));
        left.setLayout(new GridBagLayout());
        left.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // ICON
        ImageIcon rawIcon = new ImageIcon("c:\\Users\\Asus\\Downloads\\streamline-emojis--hospital.png");
        Image scaledImage = rawIcon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
        JLabel icon = new JLabel(new ImageIcon(scaledImage));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        // TITLE
        JLabel title = new JLabel("Hospital Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        ThemeManager.setRole(title, ThemeManager.ROLE_INVERSE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // SUBTITLE
        JLabel subtitle = new JLabel("Secure • Smart • Reliable");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ThemeManager.setRole(subtitle, ThemeManager.ROLE_INVERSE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // DESCRIPTION
        JLabel desc = new JLabel("<html><center>Centralized patient, doctor,<br>billing and appointment management.</center></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ThemeManager.setRole(desc, ThemeManager.ROLE_INVERSE);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        // STACK CONTENT
        JPanel leftContent = new JPanel();
        leftContent.setOpaque(false);
        leftContent.setLayout(new BoxLayout(leftContent, BoxLayout.Y_AXIS));

        leftContent.add(icon);
        leftContent.add(Box.createVerticalStrut(15));
        leftContent.add(title);
        leftContent.add(Box.createVerticalStrut(8));
        leftContent.add(subtitle);
        leftContent.add(Box.createVerticalStrut(20));
        leftContent.add(desc);

        left.add(leftContent);

        // RIGHT PANEL
        JPanel right = new JPanel(new GridBagLayout());
        ThemeManager.setRole(right, ThemeManager.ROLE_SURFACE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Administrator Login");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel userLabel = new JLabel("Username");
        JLabel passLabel = new JLabel("Password");

        usernameField.setPreferredSize(new Dimension(260, 40));
        passwordField.setPreferredSize(new Dimension(260, 40));

        JButton loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(120, 40));
        ThemeManager.setRole(loginButton, ThemeManager.ROLE_PRIMARY);
        loginButton.setFocusPainted(false);

        JButton clearButton = new JButton("Clear");
        clearButton.setPreferredSize(new Dimension(120, 40));
        clearButton.setFocusPainted(false);

        JLabel hint = new JLabel("Secure Hospital Management System");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        ThemeManager.setRole(hint, ThemeManager.ROLE_MUTED);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        right.add(heading, gbc);
        gbc.gridy = 1;
        right.add(new JLabel("Welcome back. Sign in to continue."), gbc);
 
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        right.add(userLabel, gbc);
        gbc.gridx = 1;
        right.add(usernameField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        right.add(passLabel, gbc);
        gbc.gridx = 1;
        right.add(passwordField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(loginButton);
        buttons.add(clearButton);
        right.add(buttons, gbc);
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        right.add(hint, gbc);

        loginButton.addActionListener(e -> performLogin());
        clearButton.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
        });

        panel.add(left, BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);
        setContentPane(panel);
        ThemeManager.applyToWindow(this);
    }
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }
        try {
            AuthController authController = new AuthController();
            User user = authController.login(username, password);
            if (user != null) {
                SecurityManager.login(user);
                String time = LocalDateTime.now()
                        .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                TelegramService.sendMessageAsync(
                        "🔐 User Logged In"+
                        "\nUsername:  " + username + 
                        "\nTime:            " + time
                );
                JOptionPane.showMessageDialog(this,
                        "Welcome, " + user.getFullname() + "!");
                dispose();
                javax.swing.SwingUtilities.invokeLater(() -> {
                    Dashboard dashboard = new Dashboard();
                    dashboard.setLocationRelativeTo(null);
                    dashboard.setVisible(true);
                });
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Authentication error: " + ex.getMessage());
        }
    }
}
