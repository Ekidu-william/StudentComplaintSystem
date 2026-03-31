package com.complaint.ui;

import com.complaint.dao.ComplaintDAO;
import com.complaint.model.Category;
import com.complaint.model.Complaint;
import com.complaint.model.ComplaintResponse;
import com.complaint.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class StudentDashboard extends JFrame {
    private User currentUser;
    private ComplaintDAO complaintDAO = new ComplaintDAO();
    private JPanel contentArea;
    private JLabel statusBarLabel;
    private JButton activeNavBtn;

    public StudentDashboard(User user) {
        this.currentUser = user;
        setTitle("Student Dashboard - " + user.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        buildUI();
        showDashboard();
        setVisible(true);
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UITheme.BG);

        // Top bar
        JPanel topBar = buildTopBar();
        mainPanel.add(topBar, BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UITheme.BG);
        mainPanel.add(contentArea, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(241, 245, 249));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));
        statusBarLabel = new JLabel("Ready");
        statusBarLabel.setFont(UITheme.FONT_SMALL);
        statusBarLabel.setForeground(UITheme.TEXT_SECONDARY);
        statusBar.add(statusBarLabel);
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Logo area
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(new Color(8, 15, 30));
        logoPanel.setBorder(new EmptyBorder(20, 16, 20, 16));
        logoPanel.setMaximumSize(new Dimension(220, 80));
        JLabel logo = new JLabel("🎓 Complaint Portal");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logo.setForeground(Color.WHITE);
        logoPanel.add(logo);
        sidebar.add(logoPanel);

        // User info
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(new Color(20, 30, 50));
        userPanel.setBorder(new EmptyBorder(12, 16, 12, 16));
        userPanel.setMaximumSize(new Dimension(220, 80));
        JLabel userName = new JLabel(currentUser.getFullName());
        userName.setFont(UITheme.FONT_BOLD);
        userName.setForeground(Color.WHITE);
        JLabel userRole = new JLabel(currentUser.getStudentId() != null ? currentUser.getStudentId() : "Student");
        userRole.setFont(UITheme.FONT_SMALL);
        userRole.setForeground(UITheme.SIDEBAR_TEXT);
        JPanel uInfo = new JPanel(new GridLayout(2, 1));
        uInfo.setOpaque(false);
        uInfo.add(userName); uInfo.add(userRole);
        userPanel.add(uInfo);
        sidebar.add(userPanel);

        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        String[][] navItems = {
            {"🏠", "Dashboard"}, {"📋", "My Complaints"}, {"➕", "New Complaint"}, {"👤", "My Profile"}
        };
        Runnable[] actions = {
            this::showDashboard, this::showMyComplaints, this::showNewComplaintForm, this::showProfile
        };

        for (int i = 0; i < navItems.length; i++) {
            final int idx = i;
            JButton btn = createNavButton(navItems[i][0] + "  " + navItems[i][1]);
            btn.addActionListener(e -> { setActiveNav(btn); actions[idx].run(); });
            sidebar.add(btn);
            if (i == 0) { activeNavBtn = btn; setActiveNav(btn); }
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logout = createNavButton("🚪  Logout");
        logout.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) { dispose(); new LoginFrame(); }
        });
        sidebar.add(logout);
        sidebar.add(Box.createRigidArea(new Dimension(0, 16)));

        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(UITheme.SIDEBAR_TEXT);
        btn.setBackground(UITheme.SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        btn.setMaximumSize(new Dimension(220, 48));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (btn != activeNavBtn) btn.setBackground(new Color(30, 45, 70)); }
            public void mouseExited(MouseEvent e)  { if (btn != activeNavBtn) btn.setBackground(UITheme.SIDEBAR_BG); }
        });
        return btn;
    }

    private void setActiveNav(JButton btn) {
        if (activeNavBtn != null) { activeNavBtn.setBackground(UITheme.SIDEBAR_BG); activeNavBtn.setForeground(UITheme.SIDEBAR_TEXT); }
        activeNavBtn = btn;
        btn.setBackground(UITheme.SIDEBAR_ACTIVE);
        btn.setForeground(Color.WHITE);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
            new EmptyBorder(12, 20, 12, 20)
        ));
        JLabel welcome = new JLabel("Welcome back, " + currentUser.getFullName() + "!");
        welcome.setFont(UITheme.FONT_HEADING);
        welcome.setForeground(UITheme.TEXT_PRIMARY);
        topBar.add(welcome, BorderLayout.WEST);

        JLabel dept = new JLabel(currentUser.getDepartment() != null ? currentUser.getDepartment() : "");
        dept.setFont(UITheme.FONT_BODY);
        dept.setForeground(UITheme.TEXT_SECONDARY);
        topBar.add(dept, BorderLayout.EAST);
        return topBar;
    }

    private void showDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(title, BorderLayout.NORTH);

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setOpaque(false);

        int total    = complaintDAO.countTotal(currentUser.getId());
        int pending  = complaintDAO.countByStatus("PENDING", currentUser.getId());
        int inProg   = complaintDAO.countByStatus("IN_PROGRESS", currentUser.getId());
        int resolved = complaintDAO.countByStatus("RESOLVED", currentUser.getId());

        statsPanel.add(buildStatCard("Total", String.valueOf(total), "📋", UITheme.PRIMARY));
        statsPanel.add(buildStatCard("Pending", String.valueOf(pending), "⏳", UITheme.WARNING));
        statsPanel.add(buildStatCard("In Progress", String.valueOf(inProg), "🔄", UITheme.INFO));
        statsPanel.add(buildStatCard("Resolved", String.valueOf(resolved), "✅", UITheme.SUCCESS));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(statsPanel, BorderLayout.NORTH);

        // Recent complaints
        JPanel recentCard = UITheme.card("Recent Complaints");
        recentCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(16, 16, 16, 16)
        ));

        List<Complaint> complaints = complaintDAO.getComplaintsByStudent(currentUser.getId());
        String[] cols = {"#", "Complaint No", "Title", "Category", "Priority", "Status", "Date"};
        Object[][] data = new Object[Math.min(5, complaints.size())][7];
        for (int i = 0; i < Math.min(5, complaints.size()); i++) {
            Complaint c = complaints.get(i);
            data[i] = new Object[]{i+1, c.getComplaintNo(), c.getTitle(), c.getCategoryName(),
                c.getPriority(), c.getStatus(), c.getSubmittedAt().toString().substring(0, 10)};
        }
        JTable table = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        UITheme.styleTable(table);
        styleStatusColumn(table, 5);
        recentCard.add(new JScrollPane(table), BorderLayout.CENTER);

        center.add(Box.createRigidArea(new Dimension(0, 20)), BorderLayout.CENTER);
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(Box.createRigidArea(new Dimension(0, 16)), BorderLayout.NORTH);
        bottomPanel.add(recentCard, BorderLayout.CENTER);
        center.add(bottomPanel, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        setContent(panel);
    }

    private JPanel buildStatCard(String label, String value, String icon, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(16, 20, 16, 20)
        ));
        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLbl.setForeground(color);
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(UITheme.FONT_BODY);
        labelLbl.setForeground(UITheme.TEXT_SECONDARY);
        JPanel info = new JPanel(new GridLayout(3, 1));
        info.setOpaque(false);
        info.add(iconLbl); info.add(valueLbl); info.add(labelLbl);
        card.add(info);
        return card;
    }

    private void showMyComplaints() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Complaints");
        title.setFont(UITheme.FONT_TITLE);
        title.setBorder(new EmptyBorder(0, 0, 16, 0));
        panel.add(title, BorderLayout.NORTH);

        List<Complaint> complaints = complaintDAO.getComplaintsByStudent(currentUser.getId());
        String[] cols = {"ID", "Complaint No", "Title", "Category", "Priority", "Status", "Submitted", "Action"};
        Object[][] data = new Object[complaints.size()][8];
        for (int i = 0; i < complaints.size(); i++) {
            Complaint c = complaints.get(i);
            data[i] = new Object[]{c.getId(), c.getComplaintNo(), c.getTitle(), c.getCategoryName(),
                c.getPriority(), c.getStatus(), c.getSubmittedAt().toString().substring(0, 10), "View"};
        }

        JTable table = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return c == 7; }
        };
        UITheme.styleTable(table);
        styleStatusColumn(table, 5);
        table.getColumn("ID").setMaxWidth(50);
        table.getColumn("Action").setMaxWidth(80);
        table.getColumn("Action").setCellRenderer(new ButtonRenderer("View", UITheme.PRIMARY));
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), "View", UITheme.PRIMARY, e -> {
            int row = table.getSelectedRow();
            if (row >= 0) showComplaintDetail((int) data[row][0]);
        }));

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton newBtn = UITheme.primaryButton("+ New Complaint");
        newBtn.addActionListener(e -> showNewComplaintForm());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(newBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        setContent(panel);
    }

    private void showNewComplaintForm() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Submit New Complaint");
        title.setFont(UITheme.FONT_TITLE);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(24, 24, 24, 24)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.weightx = 1;

        // Category
        List<Category> categories = complaintDAO.getAllCategories();
        String[] catNames = categories.stream().map(Category::getName).toArray(String[]::new);
        JComboBox<String> catCombo = UITheme.styledCombo(catNames);

        // Priority
        JComboBox<String> priorityCombo = UITheme.styledCombo(new String[]{"LOW", "MEDIUM", "HIGH", "URGENT"});
        priorityCombo.setSelectedItem("MEDIUM");

        JTextField titleField = UITheme.styledField(40);
        JTextArea descArea = new JTextArea(6, 40);
        descArea.setFont(UITheme.FONT_BODY);
        descArea.setLineWrap(true); descArea.setWrapStyleWord(true);
        descArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        int row = 0;
        addFormRow(form, gbc, row++, "Category *", catCombo);
        addFormRow(form, gbc, row++, "Priority", priorityCombo);
        addFormRow(form, gbc, row++, "Title *", titleField);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        form.add(UITheme.fieldLabel("Description *"), gbc);
        gbc.gridy = ++row; gbc.gridwidth = 2;
        form.add(descScroll, gbc);

        gbc.gridy = ++row; gbc.gridwidth = 2; gbc.insets = new Insets(16, 8, 6, 8);
        JButton submitBtn = UITheme.primaryButton("Submit Complaint");
        JButton cancelBtn = UITheme.secondaryButton("Cancel");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(cancelBtn); btnPanel.add(submitBtn);
        form.add(btnPanel, gbc);

        submitBtn.addActionListener(e -> {
            String complTitle = titleField.getText().trim();
            String desc = descArea.getText().trim();
            if (complTitle.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Complaint c = new Complaint();
            c.setComplaintNo(complaintDAO.generateComplaintNo());
            c.setStudentId(currentUser.getId());
            c.setCategoryId(categories.get(catCombo.getSelectedIndex()).getId());
            c.setTitle(complTitle);
            c.setDescription(desc);
            c.setPriority((String) priorityCombo.getSelectedItem());

            int id = complaintDAO.submitComplaint(c);
            if (id > 0) {
                JOptionPane.showMessageDialog(this, "Complaint submitted successfully!\nComplaint No: " + c.getComplaintNo(), "Success", JOptionPane.INFORMATION_MESSAGE);
                showMyComplaints();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to submit complaint.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> showMyComplaints());

        JScrollPane scrollForm = new JScrollPane(form);
        scrollForm.setBorder(null);
        panel.add(scrollForm, BorderLayout.CENTER);
        setContent(panel);
    }

    private void showComplaintDetail(int complaintId) {
        Complaint c = complaintDAO.getComplaintById(complaintId);
        if (c == null) return;

        JDialog dialog = new JDialog(this, "Complaint Details - " + c.getComplaintNo(), true);
        dialog.setSize(700, 600);
        dialog.setLocationRelativeTo(this);

        JPanel main = new JPanel(new BorderLayout());
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header info
        JPanel header = new JPanel(new GridLayout(3, 2, 10, 6));
        header.setBackground(new Color(248, 250, 252));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(12, 16, 12, 16)
        ));
        header.add(boldLabel("Complaint No:")); header.add(new JLabel(c.getComplaintNo()));
        header.add(boldLabel("Category:"));     header.add(new JLabel(c.getCategoryName()));
        header.add(boldLabel("Status:"));
        JLabel statusLbl = new JLabel(c.getStatus());
        statusLbl.setForeground(UITheme.getStatusColor(c.getStatus()));
        statusLbl.setFont(UITheme.FONT_BOLD);
        header.add(statusLbl);
        main.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        JTextArea descArea = new JTextArea(c.getDescription());
        descArea.setEditable(false); descArea.setLineWrap(true); descArea.setWrapStyleWord(true);
        descArea.setFont(UITheme.FONT_BODY); descArea.setBackground(Color.WHITE);
        descArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel descPanel = UITheme.card("Description");
        descPanel.add(new JScrollPane(descArea), BorderLayout.CENTER);
        center.add(descPanel, BorderLayout.NORTH);

        // Responses
        List<ComplaintResponse> responses = complaintDAO.getResponses(complaintId, false);
        JPanel responsePanel = new JPanel();
        responsePanel.setLayout(new BoxLayout(responsePanel, BoxLayout.Y_AXIS));
        responsePanel.setBackground(UITheme.BG);
        for (ComplaintResponse r : responses) {
            JPanel bubble = new JPanel(new BorderLayout());
            bubble.setBackground("ADMIN".equals(r.getResponderRole()) ? new Color(219, 234, 254) : new Color(240, 253, 244));
            bubble.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                new EmptyBorder(8, 12, 8, 12)
            ));
            bubble.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            JLabel sender = new JLabel(r.getResponderName() + " (" + r.getResponderRole() + ") — " + r.getCreatedAt().toString().substring(0, 16));
            sender.setFont(UITheme.FONT_SMALL); sender.setForeground(UITheme.TEXT_SECONDARY);
            JTextArea msg = new JTextArea(r.getMessage()); msg.setEditable(false); msg.setLineWrap(true); msg.setWrapStyleWord(true);
            msg.setFont(UITheme.FONT_BODY); msg.setOpaque(false);
            bubble.add(sender, BorderLayout.NORTH); bubble.add(msg, BorderLayout.CENTER);
            responsePanel.add(bubble); responsePanel.add(Box.createRigidArea(new Dimension(0, 6)));
        }
        if (responses.isEmpty()) {
            JLabel noResp = new JLabel("No responses yet.", SwingConstants.CENTER);
            noResp.setForeground(UITheme.TEXT_SECONDARY); noResp.setFont(UITheme.FONT_BODY);
            responsePanel.add(noResp);
        }
        JScrollPane respScroll = new JScrollPane(responsePanel);
        respScroll.setPreferredSize(new Dimension(0, 180));
        JPanel respCard = UITheme.card("Responses");
        respCard.add(respScroll, BorderLayout.CENTER);
        center.add(respCard, BorderLayout.CENTER);

        // Reply box (only if not closed/resolved)
        if (!c.getStatus().equals("CLOSED") && !c.getStatus().equals("REJECTED")) {
            JPanel replyPanel = new JPanel(new BorderLayout(8, 0));
            replyPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
            JTextField replyField = UITheme.styledField(30);
            replyField.setToolTipText("Add a comment...");
            JButton replyBtn = UITheme.primaryButton("Send");
            replyPanel.add(new JLabel("Your Reply: "), BorderLayout.WEST);
            replyPanel.add(replyField, BorderLayout.CENTER);
            replyPanel.add(replyBtn, BorderLayout.EAST);
            replyBtn.addActionListener(e -> {
                String msg = replyField.getText().trim();
                if (!msg.isEmpty()) {
                    ComplaintResponse resp = new ComplaintResponse();
                    resp.setComplaintId(complaintId);
                    resp.setResponderId(currentUser.getId());
                    resp.setMessage(msg);
                    resp.setInternal(false);
                    complaintDAO.addResponse(resp);
                    dialog.dispose();
                    showComplaintDetail(complaintId);
                }
            });
            center.add(replyPanel, BorderLayout.SOUTH);
        }

        main.add(center, BorderLayout.CENTER);
        dialog.add(main);
        dialog.setVisible(true);
    }

    private void showProfile() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Profile");
        title.setFont(UITheme.FONT_TITLE);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(24, 24, 24, 24)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(6, 8, 6, 8); gbc.weightx = 1;

        JTextField nameField = UITheme.styledField(30); nameField.setText(currentUser.getFullName());
        JTextField emailField = UITheme.styledField(30); emailField.setText(currentUser.getEmail());
        JTextField phoneField = UITheme.styledField(30); phoneField.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");
        JTextField deptField = UITheme.styledField(30); deptField.setText(currentUser.getDepartment() != null ? currentUser.getDepartment() : "");

        JTextField usernameField = UITheme.styledField(30); usernameField.setText(currentUser.getUsername()); usernameField.setEditable(false); usernameField.setBackground(new Color(248, 250, 252));
        JTextField stuIdField = UITheme.styledField(30); stuIdField.setText(currentUser.getStudentId() != null ? currentUser.getStudentId() : ""); stuIdField.setEditable(false); stuIdField.setBackground(new Color(248, 250, 252));

        addFormRow(form, gbc, 0, "Username (read-only)", usernameField);
        addFormRow(form, gbc, 1, "Student ID (read-only)", stuIdField);
        addFormRow(form, gbc, 2, "Full Name", nameField);
        addFormRow(form, gbc, 3, "Email", emailField);
        addFormRow(form, gbc, 4, "Phone", phoneField);
        addFormRow(form, gbc, 5, "Department", deptField);

        gbc.gridy = 6; gbc.gridwidth = 2; gbc.insets = new Insets(16, 8, 6, 8);
        JButton saveBtn = UITheme.primaryButton("Save Changes");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false); btnPanel.add(saveBtn);
        form.add(btnPanel, gbc);

        saveBtn.addActionListener(e -> {
            currentUser.setFullName(nameField.getText().trim());
            currentUser.setEmail(emailField.getText().trim());
            currentUser.setPhone(phoneField.getText().trim());
            currentUser.setDepartment(deptField.getText().trim());
            new com.complaint.dao.UserDAO().updateUser(currentUser);
            JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        panel.add(form, BorderLayout.CENTER);
        setContent(panel);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row * 2; gbc.gridwidth = 1;
        form.add(UITheme.fieldLabel(label), gbc);
        gbc.gridy = row * 2 + 1; gbc.gridwidth = 2;
        form.add(field, gbc);
    }

    private void styleStatusColumn(JTable table, int col) {
        table.getColumnModel().getColumn(col).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setForeground(UITheme.getStatusColor(v != null ? v.toString() : ""));
                lbl.setFont(UITheme.FONT_BOLD); lbl.setHorizontalAlignment(SwingConstants.CENTER);
                return lbl;
            }
        });
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(UITheme.FONT_BOLD); l.setForeground(UITheme.TEXT_SECONDARY); return l;
    }

    private void setContent(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate(); contentArea.repaint();
        statusBarLabel.setText("Logged in as: " + currentUser.getFullName() + " | " + currentUser.getStudentId());
    }

    // Simple button renderer/editor for table
    static class ButtonRenderer extends DefaultTableCellRenderer {
        private String label; private Color color;
        ButtonRenderer(String label, Color color) { this.label = label; this.color = color; }
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JButton btn = new JButton(label); btn.setBackground(color); btn.setForeground(Color.WHITE);
            btn.setFont(UITheme.FONT_SMALL); btn.setFocusPainted(false); btn.setBorderPainted(false);
            return btn;
        }
    }

    static class ButtonEditor extends DefaultCellEditor {
        private JButton button; private ActionListener listener;
        ButtonEditor(JCheckBox cb, String label, Color color, ActionListener al) {
            super(cb); this.listener = al;
            button = new JButton(label); button.setBackground(color); button.setForeground(Color.WHITE);
            button.setFont(UITheme.FONT_SMALL); button.setFocusPainted(false); button.setBorderPainted(false);
            button.addActionListener(e -> { fireEditingStopped(); listener.actionPerformed(e); });
        }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) { return button; }
        public Object getCellEditorValue() { return button.getText(); }
    }
}
