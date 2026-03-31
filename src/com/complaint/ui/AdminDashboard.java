package com.complaint.ui;

import com.complaint.dao.ComplaintDAO;
import com.complaint.dao.UserDAO;
import com.complaint.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private User currentUser;
    private ComplaintDAO complaintDAO = new ComplaintDAO();
    private UserDAO userDAO = new UserDAO();
    private JPanel contentArea;
    private JButton activeNavBtn;
    private JLabel statusBarLabel;

    public AdminDashboard(User user) {
        this.currentUser = user;
        setTitle("Admin Dashboard - " + user.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));
        buildUI();
        showDashboard();
        setVisible(true);
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UITheme.BG);
        mainPanel.add(buildTopBar(), BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UITheme.BG);
        mainPanel.add(contentArea, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(241, 245, 249));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));
        statusBarLabel = new JLabel("Admin Console");
        statusBarLabel.setFont(UITheme.FONT_SMALL); statusBarLabel.setForeground(UITheme.TEXT_SECONDARY);
        statusBar.add(statusBarLabel);
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));

        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(new Color(8, 15, 30));
        logoPanel.setBorder(new EmptyBorder(20, 16, 20, 16));
        logoPanel.setMaximumSize(new Dimension(230, 80));
        JLabel logo = new JLabel("🛡 Admin Console");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 14)); logo.setForeground(Color.WHITE);
        logoPanel.add(logo); sidebar.add(logoPanel);

        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(new Color(20, 30, 50));
        userPanel.setBorder(new EmptyBorder(12, 16, 12, 16));
        userPanel.setMaximumSize(new Dimension(230, 80));
        JLabel name = new JLabel(currentUser.getFullName()); name.setFont(UITheme.FONT_BOLD); name.setForeground(Color.WHITE);
        JLabel role = new JLabel("Administrator"); role.setFont(UITheme.FONT_SMALL); role.setForeground(UITheme.SIDEBAR_TEXT);
        JPanel uInfo = new JPanel(new GridLayout(2, 1)); uInfo.setOpaque(false); uInfo.add(name); uInfo.add(role);
        userPanel.add(uInfo); sidebar.add(userPanel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        String[][] navItems = {
            {"📊", "Dashboard"}, {"📋", "All Complaints"}, {"👥", "Students"}, {"📂", "Categories"}, {"📈", "Reports"}
        };
        Runnable[] actions = {
            this::showDashboard, () -> showAllComplaints(null, null, null), this::showStudents, this::showCategories, this::showReports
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
            int r = JOptionPane.showConfirmDialog(this, "Logout?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) { dispose(); new LoginFrame(); }
        });
        sidebar.add(logout);
        sidebar.add(Box.createRigidArea(new Dimension(0, 16)));
        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BODY); btn.setForeground(UITheme.SIDEBAR_TEXT); btn.setBackground(UITheme.SIDEBAR_BG);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20)); btn.setMaximumSize(new Dimension(230, 48));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (btn != activeNavBtn) btn.setBackground(new Color(30, 45, 70)); }
            public void mouseExited(MouseEvent e)  { if (btn != activeNavBtn) btn.setBackground(UITheme.SIDEBAR_BG); }
        });
        return btn;
    }

    private void setActiveNav(JButton btn) {
        if (activeNavBtn != null) { activeNavBtn.setBackground(UITheme.SIDEBAR_BG); activeNavBtn.setForeground(UITheme.SIDEBAR_TEXT); }
        activeNavBtn = btn; btn.setBackground(UITheme.SIDEBAR_ACTIVE); btn.setForeground(Color.WHITE);
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
            new EmptyBorder(12, 20, 12, 20)
        ));
        JLabel welcome = new JLabel("Admin: " + currentUser.getFullName());
        welcome.setFont(UITheme.FONT_HEADING); welcome.setForeground(UITheme.TEXT_PRIMARY);
        topBar.add(welcome, BorderLayout.WEST);

        JLabel today = new JLabel("University Complaint Management System");
        today.setFont(UITheme.FONT_BODY); today.setForeground(UITheme.TEXT_SECONDARY);
        topBar.add(today, BorderLayout.EAST);
        return topBar;
    }

    private void showDashboard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG); panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(UITheme.FONT_TITLE); title.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(title, BorderLayout.NORTH);

        JPanel statsRow = new JPanel(new GridLayout(1, 5, 12, 0));
        statsRow.setOpaque(false);
        int total   = complaintDAO.countTotal(null);
        int pending = complaintDAO.countByStatus("PENDING", null);
        int inProg  = complaintDAO.countByStatus("IN_PROGRESS", null);
        int resolvd = complaintDAO.countByStatus("RESOLVED", null);
        int rejected= complaintDAO.countByStatus("REJECTED", null);
        statsRow.add(buildStatCard("Total Complaints", total, "📋", UITheme.PRIMARY));
        statsRow.add(buildStatCard("Pending", pending, "⏳", UITheme.WARNING));
        statsRow.add(buildStatCard("In Progress", inProg, "🔄", UITheme.INFO));
        statsRow.add(buildStatCard("Resolved", resolvd, "✅", UITheme.SUCCESS));
        statsRow.add(buildStatCard("Rejected", rejected, "❌", UITheme.DANGER));

        // Recent complaints table
        List<Complaint> recent = complaintDAO.getAllComplaints(null, null, null);
        String[] cols = {"Complaint No", "Student", "Title", "Category", "Priority", "Status", "Date", "Action"};
        int limit = Math.min(10, recent.size());
        Object[][] data = new Object[limit][8];
        for (int i = 0; i < limit; i++) {
            Complaint c = recent.get(i);
            data[i] = new Object[]{c.getComplaintNo(), c.getStudentName(), c.getTitle(), c.getCategoryName(),
                c.getPriority(), c.getStatus(), c.getSubmittedAt().toString().substring(0, 10), "Manage"};
        }
        JTable table = new JTable(data, cols) { public boolean isCellEditable(int r, int c) { return c == 7; } };
        UITheme.styleTable(table);
        styleStatusPriorityColumns(table, 5, 4);
        table.getColumn("Action").setMaxWidth(80);
        table.getColumn("Action").setCellRenderer(new StudentDashboard.ButtonRenderer("Manage", UITheme.PRIMARY));
        table.getColumn("Action").setCellEditor(new StudentDashboard.ButtonEditor(new JCheckBox(), "Manage", UITheme.PRIMARY, e -> {
            int row = table.getSelectedRow();
            if (row >= 0) showComplaintManager(recent.get(row).getId());
        }));

        JPanel recentCard = UITheme.card("Recent Complaints");
        recentCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(statsRow, BorderLayout.NORTH);
        center.add(recentCard, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);
        setContent(panel);
    }

    private JPanel buildStatCard(String label, int value, String icon, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(16, 16, 16, 16)
        ));
        JLabel ico = new JLabel(icon); ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        JLabel val = new JLabel(String.valueOf(value)); val.setFont(new Font("Segoe UI", Font.BOLD, 28)); val.setForeground(color);
        JLabel lbl = new JLabel(label); lbl.setFont(UITheme.FONT_SMALL); lbl.setForeground(UITheme.TEXT_SECONDARY);
        JPanel info = new JPanel(new GridLayout(3, 1, 0, 2)); info.setOpaque(false);
        info.add(ico); info.add(val); info.add(lbl); card.add(info);
        return card;
    }

    private void showAllComplaints(String statusFilter, String priorityFilter, String searchText) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG); panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("All Complaints");
        title.setFont(UITheme.FONT_TITLE); title.setBorder(new EmptyBorder(0, 0, 12, 0));
        panel.add(title, BorderLayout.NORTH);

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
            new EmptyBorder(8, 12, 8, 12)
        ));
        JComboBox<String> statusCombo = UITheme.styledCombo(new String[]{"ALL", "PENDING", "IN_PROGRESS", "RESOLVED", "REJECTED", "CLOSED"});
        JComboBox<String> priorityCombo = UITheme.styledCombo(new String[]{"ALL", "LOW", "MEDIUM", "HIGH", "URGENT"});
        JTextField searchField = UITheme.styledField(20); searchField.setToolTipText("Search by complaint no, title, or student name");
        JButton filterBtn = UITheme.primaryButton("Filter");
        JButton clearBtn = UITheme.secondaryButton("Clear");

        if (statusFilter != null) statusCombo.setSelectedItem(statusFilter);
        if (priorityFilter != null) priorityCombo.setSelectedItem(priorityFilter);
        if (searchText != null) searchField.setText(searchText);

        filterBar.add(new JLabel("Status:")); filterBar.add(statusCombo);
        filterBar.add(new JLabel("Priority:")); filterBar.add(priorityCombo);
        filterBar.add(new JLabel("Search:")); filterBar.add(searchField);
        filterBar.add(filterBtn); filterBar.add(clearBtn);

        List<Complaint> complaints = complaintDAO.getAllComplaints(statusFilter, priorityFilter, searchText);
        String[] cols = {"#", "Complaint No", "Student", "Category", "Priority", "Status", "Submitted", "Action"};
        Object[][] data = new Object[complaints.size()][8];
        for (int i = 0; i < complaints.size(); i++) {
            Complaint c = complaints.get(i);
            data[i] = new Object[]{i+1, c.getComplaintNo(), c.getStudentName(), c.getCategoryName(),
                c.getPriority(), c.getStatus(), c.getSubmittedAt().toString().substring(0, 10), "Manage"};
        }
        JTable table = new JTable(data, cols) { public boolean isCellEditable(int r, int c) { return c == 7; } };
        UITheme.styleTable(table);
        styleStatusPriorityColumns(table, 5, 4);
        table.getColumn("#").setMaxWidth(40);
        table.getColumn("Action").setMaxWidth(80);
        table.getColumn("Action").setCellRenderer(new StudentDashboard.ButtonRenderer("Manage", UITheme.PRIMARY));
        table.getColumn("Action").setCellEditor(new StudentDashboard.ButtonEditor(new JCheckBox(), "Manage", UITheme.PRIMARY, e -> {
            int row = table.getSelectedRow();
            if (row >= 0) showComplaintManager(complaints.get(row).getId());
        }));

        filterBtn.addActionListener(e -> showAllComplaints(
            statusCombo.getSelectedItem().toString(),
            priorityCombo.getSelectedItem().toString(),
            searchField.getText().trim()
        ));
        clearBtn.addActionListener(e -> showAllComplaints(null, null, null));

        JLabel count = new JLabel("Showing " + complaints.size() + " complaint(s)");
        count.setFont(UITheme.FONT_SMALL); count.setForeground(UITheme.TEXT_SECONDARY);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false); top.add(filterBar, BorderLayout.NORTH); top.add(count, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        setContent(panel);
    }

    private void showComplaintManager(int complaintId) {
        Complaint c = complaintDAO.getComplaintById(complaintId);
        if (c == null) return;

        JDialog dialog = new JDialog(this, "Manage Complaint - " + c.getComplaintNo(), true);
        dialog.setSize(800, 680);
        dialog.setLocationRelativeTo(this);

        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Complaint info
        JPanel infoPanel = new JPanel(new GridLayout(4, 4, 10, 6));
        infoPanel.setBackground(new Color(248, 250, 252));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR), new EmptyBorder(12, 16, 12, 16)));

        infoPanel.add(boldLabel("Complaint No:")); infoPanel.add(new JLabel(c.getComplaintNo()));
        infoPanel.add(boldLabel("Student:")); infoPanel.add(new JLabel(c.getStudentName()));
        infoPanel.add(boldLabel("Category:")); infoPanel.add(new JLabel(c.getCategoryName()));
        infoPanel.add(boldLabel("Submitted:")); infoPanel.add(new JLabel(c.getSubmittedAt().toString().substring(0, 16)));

        // Status management
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"PENDING", "IN_PROGRESS", "RESOLVED", "REJECTED", "CLOSED"});
        statusCombo.setSelectedItem(c.getStatus()); statusCombo.setFont(UITheme.FONT_BODY);

        JComboBox<String> priorityCombo = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH", "URGENT"});
        priorityCombo.setSelectedItem(c.getPriority()); priorityCombo.setFont(UITheme.FONT_BODY);

        List<User> admins = userDAO.getAllAdmins();
        JComboBox<String> assignCombo = new JComboBox<>();
        assignCombo.addItem("-- Unassigned --");
        for (User a : admins) assignCombo.addItem(a.getFullName());
        if (c.getAssignedToName() != null) assignCombo.setSelectedItem(c.getAssignedToName());
        assignCombo.setFont(UITheme.FONT_BODY);

        infoPanel.add(boldLabel("Status:")); infoPanel.add(statusCombo);
        infoPanel.add(boldLabel("Priority:")); infoPanel.add(priorityCombo);
        infoPanel.add(boldLabel("Assign To:")); infoPanel.add(assignCombo);
        infoPanel.add(new JLabel("")); // spacer

        JButton updateBtn = UITheme.primaryButton("Update Status & Assignment");
        infoPanel.add(updateBtn);

        main.add(infoPanel, BorderLayout.NORTH);

        // Description
        JTextArea descArea = new JTextArea(c.getDescription());
        descArea.setEditable(false); descArea.setLineWrap(true); descArea.setWrapStyleWord(true);
        descArea.setFont(UITheme.FONT_BODY); descArea.setBackground(new Color(250, 250, 252));
        descArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JPanel descCard = UITheme.card("Complaint Description");
        descCard.add(new JScrollPane(descArea), BorderLayout.CENTER);

        // Responses
        JPanel responsePanel = new JPanel();
        responsePanel.setLayout(new BoxLayout(responsePanel, BoxLayout.Y_AXIS));
        responsePanel.setBackground(UITheme.BG);
        List<ComplaintResponse> responses = complaintDAO.getResponses(complaintId, true);
        for (ComplaintResponse r : responses) {
            JPanel bubble = new JPanel(new BorderLayout());
            boolean isAdmin = "ADMIN".equals(r.getResponderRole());
            bubble.setBackground(isAdmin ? new Color(219, 234, 254) : new Color(240, 253, 244));
            bubble.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR), new EmptyBorder(8, 12, 8, 12)));
            bubble.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            String prefix = r.isInternal() ? " [INTERNAL]" : "";
            JLabel sender = new JLabel(r.getResponderName() + " (" + r.getResponderRole() + ")" + prefix + " — " + r.getCreatedAt().toString().substring(0, 16));
            sender.setFont(UITheme.FONT_SMALL); sender.setForeground(r.isInternal() ? UITheme.DANGER : UITheme.TEXT_SECONDARY);
            JTextArea msg = new JTextArea(r.getMessage()); msg.setEditable(false); msg.setLineWrap(true); msg.setWrapStyleWord(true);
            msg.setFont(UITheme.FONT_BODY); msg.setOpaque(false);
            bubble.add(sender, BorderLayout.NORTH); bubble.add(msg, BorderLayout.CENTER);
            responsePanel.add(bubble); responsePanel.add(Box.createRigidArea(new Dimension(0, 6)));
        }
        JScrollPane respScroll = new JScrollPane(responsePanel); respScroll.setPreferredSize(new Dimension(0, 160));
        JPanel respCard = UITheme.card("Response History");
        respCard.add(respScroll, BorderLayout.CENTER);

        // Reply area
        JPanel replyPanel = new JPanel(new BorderLayout(8, 4));
        replyPanel.setBackground(Color.WHITE);
        replyPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR), new EmptyBorder(12, 12, 12, 12)));

        JTextArea replyArea = new JTextArea(3, 40); replyArea.setLineWrap(true); replyArea.setWrapStyleWord(true);
        replyArea.setFont(UITheme.FONT_BODY); replyArea.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        JCheckBox internalCb = new JCheckBox("Internal note (not visible to student)");
        internalCb.setFont(UITheme.FONT_SMALL);
        JButton replyBtn = UITheme.primaryButton("Send Reply");

        JPanel replyTop = new JPanel(new BorderLayout());
        replyTop.setOpaque(false);
        replyTop.add(new JLabel("Response:"), BorderLayout.WEST);
        replyTop.add(internalCb, BorderLayout.EAST);
        replyPanel.add(replyTop, BorderLayout.NORTH);
        replyPanel.add(new JScrollPane(replyArea), BorderLayout.CENTER);
        replyPanel.add(replyBtn, BorderLayout.EAST);

        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(descCard); centerPanel.add(respCard); centerPanel.add(replyPanel);
        main.add(centerPanel, BorderLayout.CENTER);

        // Actions
        updateBtn.addActionListener(e -> {
            String newStatus = statusCombo.getSelectedItem().toString();
            String newPriority = priorityCombo.getSelectedItem().toString();
            Integer assignedTo = null;
            if (assignCombo.getSelectedIndex() > 0) {
                User selectedAdmin = admins.get(assignCombo.getSelectedIndex() - 1);
                assignedTo = selectedAdmin.getId();
            }
            complaintDAO.updateComplaintStatus(complaintId, newStatus, assignedTo);
            complaintDAO.updateComplaintPriority(complaintId, newPriority);
            complaintDAO.logAction(complaintId, currentUser.getId(), "STATUS_UPDATE", c.getStatus(), newStatus);
            JOptionPane.showMessageDialog(dialog, "Complaint updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            showAllComplaints(null, null, null);
        });

        replyBtn.addActionListener(e -> {
            String msg = replyArea.getText().trim();
            if (!msg.isEmpty()) {
                ComplaintResponse resp = new ComplaintResponse();
                resp.setComplaintId(complaintId); resp.setResponderId(currentUser.getId());
                resp.setMessage(msg); resp.setInternal(internalCb.isSelected());
                complaintDAO.addResponse(resp);
                JOptionPane.showMessageDialog(dialog, "Response sent!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                showComplaintManager(complaintId);
            }
        });

        JScrollPane mainScroll = new JScrollPane(main);
        dialog.add(mainScroll);
        dialog.setVisible(true);
    }

    private void showStudents() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG); panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Student Management");
        title.setFont(UITheme.FONT_TITLE); title.setBorder(new EmptyBorder(0, 0, 16, 0));
        panel.add(title, BorderLayout.NORTH);

        List<User> students = userDAO.getAllStudents();
        String[] cols = {"#", "Student ID", "Full Name", "Email", "Department", "Phone", "Joined"};
        Object[][] data = new Object[students.size()][7];
        for (int i = 0; i < students.size(); i++) {
            User s = students.get(i);
            data[i] = new Object[]{i+1, s.getStudentId(), s.getFullName(), s.getEmail(),
                s.getDepartment(), s.getPhone() != null ? s.getPhone() : "-",
                s.getCreatedAt() != null ? s.getCreatedAt().toString().substring(0, 10) : "-"};
        }
        JTable table = new JTable(data, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        UITheme.styleTable(table);
        table.getColumn("#").setMaxWidth(40);

        JLabel countLbl = new JLabel("Total students: " + students.size());
        countLbl.setFont(UITheme.FONT_SMALL); countLbl.setForeground(UITheme.TEXT_SECONDARY);

        panel.add(countLbl, BorderLayout.SOUTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        setContent(panel);
    }

    private void showCategories() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG); panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Complaint Categories");
        title.setFont(UITheme.FONT_TITLE); title.setBorder(new EmptyBorder(0, 0, 16, 0));
        panel.add(title, BorderLayout.NORTH);

        List<Category> cats = complaintDAO.getAllCategories();
        String[] cols = {"#", "Category Name", "Description"};
        Object[][] data = new Object[cats.size()][3];
        for (int i = 0; i < cats.size(); i++) {
            data[i] = new Object[]{i+1, cats.get(i).getName(), cats.get(i).getDescription() != null ? cats.get(i).getDescription() : ""};
        }
        JTable table = new JTable(data, cols) { public boolean isCellEditable(int r, int c) { return false; } };
        UITheme.styleTable(table);
        table.getColumn("#").setMaxWidth(40);
        table.getColumn("Description").setPreferredWidth(400);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        setContent(panel);
    }

    private void showReports() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG); panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Reports & Statistics");
        title.setFont(UITheme.FONT_TITLE); title.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.setOpaque(false);

        String[] statuses = {"PENDING", "IN_PROGRESS", "RESOLVED", "REJECTED", "CLOSED"};
        String[] icons    = {"⏳", "🔄", "✅", "❌", "🔒"};
        Color[]  colors   = {UITheme.WARNING, UITheme.INFO, UITheme.SUCCESS, UITheme.DANGER, UITheme.SECONDARY};

        int total = complaintDAO.countTotal(null);
        grid.add(buildStatCard("Total Complaints", total, "📋", UITheme.PRIMARY));
        for (int i = 0; i < statuses.length; i++) {
            grid.add(buildStatCard(statuses[i], complaintDAO.countByStatus(statuses[i], null), icons[i], colors[i]));
        }
        panel.add(grid, BorderLayout.CENTER);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quickBtns.setOpaque(false); quickBtns.setBorder(new EmptyBorder(16, 0, 0, 0));
        JButton btnPending = UITheme.primaryButton("View Pending");
        JButton btnInProg  = UITheme.secondaryButton("View In Progress");
        JButton btnResolved= UITheme.successButton("View Resolved");
        btnPending.addActionListener(e -> { showAllComplaints("PENDING", null, null); });
        btnInProg.addActionListener(e  -> { showAllComplaints("IN_PROGRESS", null, null); });
        btnResolved.addActionListener(e-> { showAllComplaints("RESOLVED", null, null); });
        quickBtns.add(btnPending); quickBtns.add(btnInProg); quickBtns.add(btnResolved);
        panel.add(quickBtns, BorderLayout.SOUTH);

        setContent(panel);
    }

    private void styleStatusPriorityColumns(JTable table, int statusCol, int priorityCol) {
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setForeground(UITheme.getStatusColor(v != null ? v.toString() : ""));
                lbl.setFont(UITheme.FONT_BOLD); lbl.setHorizontalAlignment(SwingConstants.CENTER); return lbl;
            }
        };
        DefaultTableCellRenderer priorityRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setForeground(UITheme.getPriorityColor(v != null ? v.toString() : ""));
                lbl.setFont(UITheme.FONT_BOLD); lbl.setHorizontalAlignment(SwingConstants.CENTER); return lbl;
            }
        };
        table.getColumnModel().getColumn(statusCol).setCellRenderer(statusRenderer);
        table.getColumnModel().getColumn(priorityCol).setCellRenderer(priorityRenderer);
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(UITheme.FONT_BOLD); l.setForeground(UITheme.TEXT_SECONDARY); return l;
    }

    private void setContent(JPanel panel) {
        contentArea.removeAll(); contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate(); contentArea.repaint();
        statusBarLabel.setText("Admin: " + currentUser.getFullName() + " | Logged in");
    }
}
