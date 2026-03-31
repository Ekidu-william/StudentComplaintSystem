package com.complaint.ui;

import com.complaint.dao.UserDAO;
import com.complaint.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private UserDAO userDAO = new UserDAO();
    private JTabbedPane tabs;
    // Login fields
    private JTextField loginUser;
    private JPasswordField loginPass;
    // Register fields
    private JTextField regUsername, regFullName, regEmail, regPhone, regDept, regStudentId;
    private JPasswordField regPassword, regConfirmPass;

    public LoginFrame() {
        setTitle("Student Complaint Tracking System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UITheme.BG);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel logo = new JLabel("🎓");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        logo.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel title = new JLabel("Student Complaint System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Track, manage, and resolve complaints", SwingConstants.CENTER);
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(new Color(147, 197, 253));

        JPanel titlePanel = new JPanel(new GridLayout(3, 1, 0, 4));
        titlePanel.setOpaque(false);
        titlePanel.add(logo); titlePanel.add(title); titlePanel.add(subtitle);
        header.add(titlePanel);
        main.add(header, BorderLayout.NORTH);

        // Tabs
        tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("  Login  ", buildLoginPanel());
        tabs.addTab("  Register  ", buildRegisterPanel());
        tabs.setBorder(new EmptyBorder(16, 16, 16, 16));
        tabs.setBackground(UITheme.BG);

        main.add(tabs, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("© 2024 University Complaint Management System", SwingConstants.CENTER);
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_SECONDARY);
        footer.setBorder(new EmptyBorder(8, 0, 12, 0));
        main.add(footer, BorderLayout.SOUTH);

        add(main);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 28, 20, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0; gbc.weightx = 1;

        gbc.gridy = 0;
        panel.add(UITheme.fieldLabel("Username"), gbc);
        gbc.gridy = 1;
        loginUser = UITheme.styledField(20);
        loginUser.setText("admin");
        panel.add(loginUser, gbc);
        gbc.gridy = 2;
        panel.add(UITheme.fieldLabel("Password"), gbc);
        gbc.gridy = 3;
        loginPass = UITheme.styledPasswordField(20);
        loginPass.setText("admin123");
        panel.add(loginPass, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(14, 0, 4, 0);
        JButton loginBtn = UITheme.primaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(0, 40));
        panel.add(loginBtn, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(8, 0, 0, 0);
        JLabel hint = new JLabel("<html><center><font color='#64748b'>Default Admin: admin / admin123<br>Student: john.doe / student123</font></center></html>", SwingConstants.CENTER);
        hint.setFont(UITheme.FONT_SMALL);
        panel.add(hint, gbc);

        loginBtn.addActionListener(e -> handleLogin());
        loginPass.addActionListener(e -> handleLogin());

        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 28, 16, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0; gbc.weightx = 1;

        String[][] fields = {
            {"Full Name *", "fullName"}, {"Username *", "username"},
            {"Email *", "email"}, {"Phone", "phone"},
            {"Department *", "dept"}, {"Student ID *", "studentId"},
            {"Password *", "password"}, {"Confirm Password *", "confirm"}
        };

        int row = 0;
        regFullName = UITheme.styledField(20);
        regUsername = UITheme.styledField(20);
        regEmail = UITheme.styledField(20);
        regPhone = UITheme.styledField(20);
        regDept = UITheme.styledField(20);
        regStudentId = UITheme.styledField(20);
        regPassword = UITheme.styledPasswordField(20);
        regConfirmPass = UITheme.styledPasswordField(20);

        JTextField[] fieldArr = {regFullName, regUsername, regEmail, regPhone, regDept, regStudentId, null, null};
        JPasswordField[] passArr = {null, null, null, null, null, null, regPassword, regConfirmPass};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridy = row++;
            panel.add(UITheme.fieldLabel(fields[i][0]), gbc);
            gbc.gridy = row++;
            if (passArr[i] != null) panel.add(passArr[i], gbc);
            else panel.add(fieldArr[i], gbc);
        }

        gbc.gridy = row++;
        gbc.insets = new Insets(12, 0, 4, 0);
        JButton regBtn = UITheme.primaryButton("Create Account");
        regBtn.setPreferredSize(new Dimension(0, 40));
        panel.add(regBtn, gbc);

        regBtn.addActionListener(e -> handleRegister());

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(scroll);
        return wrapper;
    }

    private void handleLogin() {
        String user = loginUser.getText().trim();
        String pass = new String(loginPass.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User u = userDAO.authenticate(user, pass);
        if (u != null) {
            dispose();
            if (u.isAdmin()) new AdminDashboard(u);
            else new StudentDashboard(u);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String fullName = regFullName.getText().trim();
        String username = regUsername.getText().trim();
        String email    = regEmail.getText().trim();
        String phone    = regPhone.getText().trim();
        String dept     = regDept.getText().trim();
        String stuId    = regStudentId.getText().trim();
        String pass     = new String(regPassword.getPassword()).trim();
        String confirm  = new String(regConfirmPass.getPassword()).trim();

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || dept.isEmpty() || stuId.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (userDAO.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Username already taken.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (userDAO.emailExists(email)) {
            JOptionPane.showMessageDialog(this, "Email already registered.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User u = new User();
        u.setFullName(fullName); u.setUsername(username); u.setEmail(email);
        u.setPhone(phone); u.setDepartment(dept); u.setStudentId(stuId);
        u.setPassword(pass); u.setRole("STUDENT");

        if (userDAO.registerStudent(u)) {
            JOptionPane.showMessageDialog(this, "Account created successfully! You can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            tabs.setSelectedIndex(0);
            loginUser.setText(username);
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
