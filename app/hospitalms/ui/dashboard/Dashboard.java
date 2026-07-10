package hospitalms.ui.dashboard;

import hospitalms.config.AppConfig;
import hospitalms.controller.AdmissionController;
import hospitalms.controller.AppointmentController;
import hospitalms.controller.BillingController;
import hospitalms.controller.DoctorController;
import hospitalms.controller.LabController;
import hospitalms.controller.MedicineController;
import hospitalms.controller.PatientController;
import hospitalms.controller.PaymentController;
import hospitalms.controller.ReportController;
import hospitalms.controller.UserController;
import hospitalms.controller.WardController;
import hospitalms.domain.Admission;
import hospitalms.domain.WardOccupancy;
import hospitalms.model.User;
import hospitalms.security.SecurityManager;
import hospitalms.ui.appointment.AppointmentPanel;
import hospitalms.ui.auth.LoginForm;
import hospitalms.ui.billing.BillingPanel;
import hospitalms.ui.doctor.DoctorPanel;
import hospitalms.ui.lab.LabPanel;
import hospitalms.ui.patient.PatientPanel;
import hospitalms.ui.payment.PaymentPanel;
import hospitalms.ui.pharmacy.PharmacyPanel;
import hospitalms.ui.report.ReportPanel;
import hospitalms.ui.settings.SettingsPanel;
import hospitalms.ui.theme.ThemeAware;
import hospitalms.ui.theme.ThemeManager;
import hospitalms.ui.user.UserPanel;
import hospitalms.ui.ward.WardPanel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

public class Dashboard extends JFrame implements ThemeAware {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final PatientPanel patientPanel = new PatientPanel();
    private final DoctorPanel doctorPanel = new DoctorPanel();
    private final AppointmentPanel appointmentPanel = new AppointmentPanel();
    private final BillingPanel billingPanel = new BillingPanel();
    private final PharmacyPanel pharmacyPanel = new PharmacyPanel();
    private final LabPanel labPanel = new LabPanel();
    private final PaymentPanel paymentPanel = new PaymentPanel();
    private final WardPanel wardPanel = new WardPanel();
    private final ReportPanel reportPanel = new ReportPanel();
    private final SettingsPanel settingsPanel = new SettingsPanel();
    private final UserPanel userPanel = new UserPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private JButton activeNavButton;
    private JPanel rootPanel;
    private JPanel sidebarPanel;
    private JPanel mainPanel;
    private JPanel headerPanel;
    private JLabel sidebarTitle;
    private JLabel welcomeLabel;
    private JLabel headerSubtitle;

    public Dashboard() {
        super(AppConfig.APP_NAME + " - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 780);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        rootPanel = new JPanel(new BorderLayout());
        ThemeManager.setRole(rootPanel, ThemeManager.ROLE_APP);

        sidebarPanel = new JPanel();
        ThemeManager.setRole(sidebarPanel, ThemeManager.ROLE_NAV);
        sidebarPanel.setPreferredSize(new Dimension(250, 0));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));

        sidebarTitle = new JLabel("Hospital Menu");
        ThemeManager.setRole(sidebarTitle, ThemeManager.ROLE_INVERSE);
        sidebarTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        sidebarPanel.add(sidebarTitle);
        sidebarPanel.add(Box.createVerticalStrut(20));

        addNavButton(sidebarPanel, "Overview", "dashboard");
        addNavButton(sidebarPanel, "Patients", "patients");
        addNavButton(sidebarPanel, "Doctors", "doctors");
        addNavButton(sidebarPanel, "Appointments", "appointments");
        addNavButton(sidebarPanel, "Billing", "billing");
        addNavButton(sidebarPanel, "Pharmacy", "pharmacy");
        addNavButton(sidebarPanel, "Laboratory", "laboratory");
        addNavButton(sidebarPanel, "Payment", "payment");
        addNavButton(sidebarPanel, "Wards & Beds", "ward");
        addNavButton(sidebarPanel, "Reports", "reports");
        addNavButton(sidebarPanel, "Users", "users");
        addNavButton(sidebarPanel, "Settings", "settings");
        sidebarPanel.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("Logout");
        ThemeManager.setRole(logoutButton, ThemeManager.ROLE_DANGER);
        logoutButton.setFocusPainted(false);
        logoutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.addActionListener(e -> {
            SecurityManager.logout();
            dispose();
            new LoginForm().setVisible(true);
        });
        sidebarPanel.add(logoutButton);

        mainPanel = new JPanel(new BorderLayout());
        ThemeManager.setRole(mainPanel, ThemeManager.ROLE_APP);

        headerPanel = new JPanel(new BorderLayout());
        ThemeManager.setRole(headerPanel, ThemeManager.ROLE_SURFACE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        User currentUser = SecurityManager.getCurrentUser();
        String displayName = currentUser == null ? "Admin" : currentUser.getFullname();
        String role = currentUser == null ? "ADMIN" : currentUser.getRole();
        welcomeLabel = new JLabel("Welcome back, " + displayName);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerSubtitle = new JLabel(role + " workspace");
        ThemeManager.setRole(headerSubtitle, ThemeManager.ROLE_MUTED);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(headerSubtitle, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        contentPanel.add(createOverviewPanel(), "dashboard");
        contentPanel.add(patientPanel, "patients");
        contentPanel.add(doctorPanel, "doctors");
        contentPanel.add(appointmentPanel, "appointments");
        contentPanel.add(billingPanel, "billing");
        contentPanel.add(pharmacyPanel, "pharmacy");
        contentPanel.add(labPanel, "laboratory");
        contentPanel.add(paymentPanel, "payment");
        contentPanel.add(wardPanel, "ward");
        contentPanel.add(settingsPanel, "settings");
        contentPanel.add(reportPanel, "reports");
        contentPanel.add(userPanel, "users");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        rootPanel.add(sidebarPanel, BorderLayout.WEST);
        rootPanel.add(mainPanel, BorderLayout.CENTER);
        setContentPane(rootPanel);

        showPanel("dashboard");
        ThemeManager.applyToWindow(this);
    }

    private void addNavButton(JPanel sidebar, String label, String key) {
        if (!canAccess(key)) {
            return;
        }
        JButton button = new JButton(label);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        ThemeManager.setRole(button, ThemeManager.ROLE_NAV);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.addActionListener(e -> showPanel(key));
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(6));
        navButtons.put(key, button);
    }

    private void showPanel(String key) {
        if (!canAccess(key)) {
            key = "dashboard";
        }
        cardLayout.show(contentPanel, key);
        JButton target = navButtons.get(key);
        if (target != null) {
            if (activeNavButton != null) {
                ThemeManager.setRole(activeNavButton, ThemeManager.ROLE_NAV);
            }
            ThemeManager.setRole(target, ThemeManager.ROLE_NAV_ACTIVE);
            activeNavButton = target;
            applyTheme();
        }
    }

    private JPanel card(String title, String value, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        ThemeManager.setRole(panel, ThemeManager.ROLE_SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.getPalette().border),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        JLabel count = new JLabel(value, SwingConstants.CENTER);
        count.setFont(new Font("Segoe UI", Font.BOLD, 24));
        count.setForeground(color);
        JLabel name = new JLabel(title, SwingConstants.CENTER);
        ThemeManager.setRole(name, ThemeManager.ROLE_MUTED);
        panel.add(count, BorderLayout.CENTER);
        panel.add(name, BorderLayout.SOUTH);
        return panel;
    }

    private boolean canAccess(String key) {
        if ("dashboard".equals(key)) {
            return true;
        }
        if (SecurityManager.isAdmin()) {
            return true;
        }

        switch (key) {
            case "patients":
                return SecurityManager.hasRole("RECEPTIONIST", "DOCTOR", "NURSE");
            case "doctors":
                return SecurityManager.hasRole("RECEPTIONIST");
            case "appointments":
                return SecurityManager.hasRole("RECEPTIONIST", "DOCTOR", "NURSE");
            case "billing":
                return SecurityManager.hasRole("ACCOUNTANT", "RECEPTIONIST");
            case "pharmacy":
                return SecurityManager.hasRole("PHARMACY");
            case "laboratory":
                return SecurityManager.hasRole("LAB", "DOCTOR", "NURSE");
            case "payment":
                return SecurityManager.hasRole("ACCOUNTANT");
            case "ward":
                return SecurityManager.hasRole("NURSE", "RECEPTIONIST");
            case "reports":
                return SecurityManager.hasRole("ACCOUNTANT", "DOCTOR");
            case "settings":
            case "users":
                return false;
            default:
                return false;
        }
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        ThemeManager.setRole(panel, ThemeManager.ROLE_SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Hospital Management Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel subtitle = new JLabel("Live summary of operations and key records");
        ThemeManager.setRole(subtitle, ThemeManager.ROLE_MUTED);
        top.add(title, BorderLayout.NORTH);
        top.add(subtitle, BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);

        JPanel summaryGrid = new JPanel(new GridLayout(3, 4, 16, 16));
        summaryGrid.setOpaque(false);
        AdmissionController admissionController = new AdmissionController();
        int activeAdmissions = 0;
        for (Admission admission : admissionController.getAdmissions()) {
            if ("Admitted".equals(admission.getStatus())) {
                activeAdmissions++;
            }
        }
        int openBeds = 0;
        for (WardOccupancy occupancy : admissionController.getWardOccupancy()) {
            openBeds += occupancy.getAvailableBeds();
        }
        summaryGrid.add(card("Patients", String.valueOf(new PatientController().getPatients().size()), new Color(34, 139, 230)));
        summaryGrid.add(card("Doctors", String.valueOf(new DoctorController().getDoctors().size()), new Color(40, 167, 69)));
        summaryGrid.add(card("Appointments", String.valueOf(new AppointmentController().getAppointments().size()), new Color(111, 66, 193)));
        summaryGrid.add(card("Billings", String.valueOf(new BillingController().getBillings().size()), new Color(255, 193, 7)));
        summaryGrid.add(card("Active Admissions", String.valueOf(activeAdmissions), new Color(25, 135, 84)));
        summaryGrid.add(card("Open Beds", String.valueOf(openBeds), new Color(13, 202, 240)));
        summaryGrid.add(card("Medicines", String.valueOf(new MedicineController().getMedicines().size()), new Color(220, 53, 69)));
        summaryGrid.add(card("Laboratory Tests", String.valueOf(new LabController().getLabTests().size()), new Color(13, 110, 253)));
        summaryGrid.add(card("Payments", String.valueOf(new PaymentController().getPayments().size()), new Color(255, 87, 34)));
        summaryGrid.add(card("Wards", String.valueOf(new WardController().getWards().size()), new Color(0, 123, 255)));
        summaryGrid.add(card("Reports", String.valueOf(new ReportController().getReports().size()), new Color(108, 117, 125)));
        summaryGrid.add(card("Users", String.valueOf(new UserController().getUsers().size()), new Color(23, 162, 184)));


        panel.add(summaryGrid, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 16, 16));
        bottom.setOpaque(false);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    @Override
    public void applyTheme() {
        ThemeManager.Palette palette = ThemeManager.getPalette();
        if (rootPanel != null) {
            rootPanel.setBackground(palette.appBackground);
        }
        if (sidebarPanel != null) {
            sidebarPanel.setBackground(palette.sidebar);
        }
        if (mainPanel != null) {
            mainPanel.setBackground(palette.appBackground);
        }
        if (headerPanel != null) {
            headerPanel.setBackground(palette.surface);
        }
        contentPanel.setBackground(palette.appBackground);

        for (JButton button : navButtons.values()) {
            boolean active = button == activeNavButton;
            ThemeManager.setRole(button, active ? ThemeManager.ROLE_NAV_ACTIVE : ThemeManager.ROLE_NAV);
            button.setBackground(active ? palette.sidebarActive : palette.sidebar);
            button.setForeground(palette.inverseText);
        }
        if (sidebarTitle != null) {
            sidebarTitle.setForeground(palette.inverseText);
        }
        if (welcomeLabel != null) {
            welcomeLabel.setForeground(palette.text);
        }
        if (headerSubtitle != null) {
            headerSubtitle.setForeground(palette.mutedText);
        }
    }
}
