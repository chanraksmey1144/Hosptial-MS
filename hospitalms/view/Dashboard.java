package hospitalms.view;

import hospitalms.dao.AppointmentDAO;
import hospitalms.dao.BillingDAO;
import hospitalms.dao.DoctorDAO;
import hospitalms.dao.PatientDAO;
import hospitalms.dao.UserDAO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class Dashboard extends JFrame {

    private final JPanel sidebar;
    private final JPanel mainPanel;
    private JButton selectedButton;
    private final JPanel contentArea;

    public Dashboard() {
        setTitle("Hospital Management System - Dashboard");
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        sidebar = new JPanel();
        sidebar.setBackground(new Color(30, 144, 255));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        add(sidebar, BorderLayout.WEST);

        JLabel title = new JLabel("HOSPITAL");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        sidebar.add(title);

        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JButton btnPatients = makeNavButton("Patients");
        JButton btnDoctors = makeNavButton("Doctors");
        JButton btnAppointments = makeNavButton("Appointments");
        JButton btnBilling = makeNavButton("Billing");
        JButton btnUsers = makeNavButton("Users");

        navPanel.add(btnPatients);
        navPanel.add(Box.createVerticalStrut(12));
        navPanel.add(btnDoctors);
        navPanel.add(Box.createVerticalStrut(12));
        navPanel.add(btnAppointments);
        navPanel.add(Box.createVerticalStrut(12));
        navPanel.add(btnBilling);
        navPanel.add(Box.createVerticalStrut(12));
        navPanel.add(btnUsers);
        sidebar.add(navPanel);
        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton("Logout");
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogout.setFocusPainted(false);
        btnLogout.setBackground(new Color(220, 60, 60));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        sidebar.add(btnLogout);
        sidebar.add(Box.createVerticalStrut(20));

        mainPanel = new JPanel(new BorderLayout(16, 16));
        mainPanel.setBackground(new Color(245, 248, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(mainPanel, BorderLayout.CENTER);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel welcome = new JLabel("Welcome to Hospital Management System");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(welcome, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setPreferredSize(new Dimension(120, 36));
        headerPanel.add(btnRefresh, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout(16, 16));
        mainContent.setOpaque(false);
        mainPanel.add(mainContent, BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new GridLayout(1, 5, 12, 12));
        summaryPanel.setOpaque(false);
        summaryPanel.setPreferredSize(new Dimension(0, 120));

        JLabel lblPatients = makeSummaryCard("Patients", "0");
        JLabel lblDoctors = makeSummaryCard("Doctors", "0");
        JLabel lblAppointments = makeSummaryCard("Appointments", "0");
        JLabel lblBillings = makeSummaryCard("Billings", "0");
        JLabel lblUsers = makeSummaryCard("Users", "0");

        summaryPanel.add(wrapCard(lblPatients));
        summaryPanel.add(wrapCard(lblDoctors));
        summaryPanel.add(wrapCard(lblAppointments));
        summaryPanel.add(wrapCard(lblBillings));
        summaryPanel.add(wrapCard(lblUsers));

        mainContent.add(summaryPanel, BorderLayout.NORTH);

        contentArea = new JPanel(new CardLayout());
        contentArea.setBackground(Color.WHITE);
        contentArea.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        mainContent.add(contentArea, BorderLayout.CENTER);

        PatientForm pf = new PatientForm(false);
        DoctorForm df = new DoctorForm(false);
        AppointmentForm af = new AppointmentForm(false);
        BillingForm bf = new BillingForm(false);
        UserForm uf = new UserForm(false);

        contentArea.add(pf.getContentPanel(), "Patients");
        contentArea.add(df.getContentPanel(), "Doctors");
        contentArea.add(af.getContentPanel(), "Appointments");
        contentArea.add(bf.getContentPanel(), "Billing");
        contentArea.add(uf.getContentPanel(), "Users");

        btnPatients.addActionListener(e -> { setSelected(btnPatients); showCard("Patients"); pf.refresh(); });
        btnDoctors.addActionListener(e -> { setSelected(btnDoctors); showCard("Doctors"); df.refresh(); });
        btnAppointments.addActionListener(e -> { setSelected(btnAppointments); showCard("Appointments"); af.refresh(); });
        btnBilling.addActionListener(e -> { setSelected(btnBilling); showCard("Billing"); bf.refresh(); });
        btnUsers.addActionListener(e -> { setSelected(btnUsers); showCard("Users"); uf.refresh(); });

        btnLogout.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                SwingUtilities.invokeLater(LoginForm::new);
            }
        });

        btnRefresh.addActionListener(e -> loadSummaries(lblPatients, lblDoctors, lblAppointments, lblBillings, lblUsers));

        loadSummaries(lblPatients, lblDoctors, lblAppointments, lblBillings, lblUsers);
        setSelected(btnPatients);
        showCard("Patients");
        setVisible(true);
    }

    private JButton makeNavButton(String text) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setFocusPainted(false);
        b.setBackground(new Color(230, 245, 255));
        b.setForeground(Color.DARK_GRAY);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(200, 230, 255)); }
            @Override
            public void mouseExited(MouseEvent e) { if (b != selectedButton) b.setBackground(new Color(230,245,255)); }
        });
        return b;
    }

    private void setSelected(JButton b) {
        if (selectedButton != null) {
            selectedButton.setBackground(new Color(230,245,255));
            selectedButton.setForeground(Color.DARK_GRAY);
        }
        selectedButton = b;
        selectedButton.setBackground(new Color(30,144,255));
        selectedButton.setForeground(Color.WHITE);
    }

    private JPanel wrapCard(JLabel content) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(245, 248, 250));
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220,220,220)), BorderFactory.createEmptyBorder(10,10,10,10)));
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JLabel makeSummaryCard(String title, String value) {
        JLabel l = new JLabel("<html><div style='text-align:center'><b>"+value+"</b><br/><span style='font-size:10px;color:#666'>"+title+"</span></div></html>");
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        return l;
    }

    private void loadSummaries(JLabel lblPatients, JLabel lblDoctors, JLabel lblAppointments, JLabel lblBillings, JLabel lblUsers) {
        try {
            int patients = new PatientDAO().getAllPatients().size();
            int doctors = new DoctorDAO().getAllDoctors().size();
            int appointments = new AppointmentDAO().getAllAppointments().size();
            int billings = new BillingDAO().getAll().size();
            int users = new UserDAO().getAllUsers().size();

            lblPatients.setText("<html><div style='text-align:center'><b>"+patients+"</b><br/><span style='font-size:10px;color:#666'>Patients</span></div></html>");
            lblDoctors.setText("<html><div style='text-align:center'><b>"+doctors+"</b><br/><span style='font-size:10px;color:#666'>Doctors</span></div></html>");
            lblAppointments.setText("<html><div style='text-align:center'><b>"+appointments+"</b><br/><span style='font-size:10px;color:#666'>Appointments</span></div></html>");
            lblBillings.setText("<html><div style='text-align:center'><b>"+billings+"</b><br/><span style='font-size:10px;color:#666'>Billings</span></div></html>");
            lblUsers.setText("<html><div style='text-align:center'><b>"+users+"</b><br/><span style='font-size:10px;color:#666'>Users</span></div></html>");
        } catch (Exception e) {
            System.out.println("Failed to load summaries: " + e.getMessage());
        }
    }

    private void showCard(String name) {
        CardLayout layout = (CardLayout) contentArea.getLayout();
        layout.show(contentArea, name);
    }
}