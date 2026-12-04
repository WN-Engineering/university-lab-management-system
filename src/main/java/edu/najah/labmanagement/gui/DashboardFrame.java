/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class DashboardFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DashboardFrame.class.getName());

    /**
     * Creates new form DashboardFrame
     */
    private final java.awt.CardLayout cardLayout = new java.awt.CardLayout();
    private String currentRole = "ADMIN";
    private int currentUserId = 1;
    private java.util.Set<Integer> assignedLabIds = new java.util.HashSet<>();

    private javax.swing.JLabel breadcrumbLabel;
    private javax.swing.JLabel pageTitleLabel;

    private javax.swing.JLabel lblStatLabs;
    private javax.swing.JLabel lblStatSessions;
    private javax.swing.JLabel lblStatItems;
    private javax.swing.JLabel lblStatIssues;

    public DashboardFrame() {
        this("ADMIN", 1, java.util.Collections.emptySet());
    }

    public DashboardFrame(String role) {
        this(role, 1, java.util.Collections.emptySet());
    }

    public DashboardFrame(String role, int userId, java.util.Set<Integer> assignedLabs) {
        initComponents();
        this.currentRole = (role == null || role.isBlank()) ? "ADMIN" : role.toUpperCase();
        this.currentUserId = userId;
        if (assignedLabs != null) {
            this.assignedLabIds = new java.util.HashSet<>(assignedLabs);
        }

        setTitle("Laboratory Management System — Dashboard");
        setSize(1280, 800);
        setResizable(false);
        setLocationRelativeTo(null);

        styleSidebar();
        setupTopbar();
        setupModulesContainer();
        applyRoleRules();
        selectTab("DASHBOARD", btnDashboard, "WORKSPACE / OVERVIEW", "Dashboard");
    }
    
    private void styleSidebar() {
        javax.swing.JButton[] btns = {
            btnDashboard, btnLaboratories, btnLabTables, btnItems,
            btnRequirements, btnLabSessions, btnMaintenance,
            btnUsers, btnInstructors, btnStaffAssignment, btnLogout
        };
        for (javax.swing.JButton b : btns) {
            b.setContentAreaFilled(false);
            b.setOpaque(true);
            b.setFocusPainted(false);
            b.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            b.setForeground(new java.awt.Color(233, 231, 225));
            b.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
            b.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
            b.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 0, 14));
        }
        btnLogout.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        btnLogout.setBackground(new java.awt.Color(52, 65, 85));
        btnLogout.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
    }

    private void setupTopbar() {
        breadcrumbLabel = new javax.swing.JLabel("WORKSPACE / OVERVIEW");
        breadcrumbLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 10));
        breadcrumbLabel.setForeground(new java.awt.Color(52, 65, 85));
        topbarPanel.add(breadcrumbLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 16, 350, 16));

        pageTitleLabel = new javax.swing.JLabel("Dashboard");
        pageTitleLabel.setFont(new java.awt.Font("Serif", java.awt.Font.BOLD, 26));
        pageTitleLabel.setForeground(new java.awt.Color(17, 24, 39));
        topbarPanel.add(pageTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 34, 400, 34));

        javax.swing.JTextField txtQuickSearch = new javax.swing.JTextField();
        txtQuickSearch.setBackground(new java.awt.Color(250, 249, 246));
        txtQuickSearch.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        txtQuickSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(214, 211, 201), 1),
            javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));
        topbarPanel.add(txtQuickSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 24, 180, 32));

        javax.swing.JButton btnNotifications = new javax.swing.JButton("Alerts");
        btnNotifications.setFocusPainted(false);
        btnNotifications.setBackground(new java.awt.Color(250, 249, 246));
        topbarPanel.add(btnNotifications, new org.netbeans.lib.awtextra.AbsoluteConstraints(918, 24, 48, 32));

        javax.swing.JButton btnProfile = new javax.swing.JButton("Me");
        btnProfile.setFocusPainted(false);
        btnProfile.setBackground(new java.awt.Color(214, 184, 121));
        topbarPanel.add(btnProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(972, 24, 34, 32));
    }

    private javax.swing.JPanel makeCard(String title, String value, java.awt.Color accent, javax.swing.JLabel[] outLabel) {
        javax.swing.JPanel p = new javax.swing.JPanel(new org.netbeans.lib.awtextra.AbsoluteLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new java.awt.Color(250, 249, 246));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new java.awt.Color(214, 211, 201));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        p.setOpaque(false);

        javax.swing.JPanel dot = new javax.swing.JPanel();
        dot.setBackground(accent);
        p.add(dot, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 18, 10, 10));

        javax.swing.JLabel lblVal = new javax.swing.JLabel(value);
        lblVal.setFont(new java.awt.Font("Serif", java.awt.Font.BOLD, 30));
        lblVal.setForeground(new java.awt.Color(17, 24, 39));
        p.add(lblVal, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 44, 170, 38));

        javax.swing.JLabel lblTitle = new javax.swing.JLabel(title);
        lblTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        lblTitle.setForeground(new java.awt.Color(52, 65, 85));
        p.add(lblTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 88, 190, 20));

        if (outLabel != null) {
            outLabel[0] = lblVal;
        }
        return p;
    }

    private javax.swing.JPanel buildOverviewPanel() {
        javax.swing.JPanel overview = new javax.swing.JPanel(new org.netbeans.lib.awtextra.AbsoluteLayout());
        overview.setBackground(new java.awt.Color(233, 231, 225));

        javax.swing.JLabel lblWelcome = new javax.swing.JLabel("Good afternoon");
        lblWelcome.setFont(new java.awt.Font("Serif", java.awt.Font.BOLD, 22));
        lblWelcome.setForeground(new java.awt.Color(17, 24, 39));
        overview.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 12, 400, 28));

        String scopeText = "ADMIN".equals(currentRole)
                ? "Here is an overview of all university laboratory operations"
                : "Scoped view — showing operations for your assigned laboratories";
        javax.swing.JLabel lblDesc = new javax.swing.JLabel(scopeText);
        lblDesc.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        lblDesc.setForeground(new java.awt.Color(52, 65, 85));
        overview.add(lblDesc, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 40, 620, 20));

        javax.swing.JLabel[] h1 = new javax.swing.JLabel[1];
        javax.swing.JLabel[] h2 = new javax.swing.JLabel[1];
        javax.swing.JLabel[] h3 = new javax.swing.JLabel[1];
        javax.swing.JLabel[] h4 = new javax.swing.JLabel[1];

        javax.swing.JPanel statsRow = new javax.swing.JPanel(new java.awt.GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.add(makeCard("Laboratories", "0", new java.awt.Color(52, 65, 85), h1));
        statsRow.add(makeCard("Lab Sessions", "0", new java.awt.Color(214, 184, 121), h2));
        statsRow.add(makeCard("Inventory Items", "0", new java.awt.Color(17, 24, 39), h3));
        statsRow.add(makeCard("Open Issues", "0", new java.awt.Color(180, 130, 50), h4));

        lblStatLabs = h1[0];
        lblStatSessions = h2[0];
        lblStatItems = h3[0];
        lblStatIssues = h4[0];

        overview.add(statsRow, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 76, 974, 128));

        javax.swing.JPanel recentCard = makeCard("Recent Activity", "Ready", new java.awt.Color(214, 184, 121), null);
        javax.swing.JLabel note = new javax.swing.JLabel("System initialized — RBAC & Service layer contracts active.");
        note.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        note.setForeground(new java.awt.Color(52, 65, 85));
        recentCard.add(note, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 115, 750, 24));
        overview.add(recentCard, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 224, 974, 440));

        return overview;
    }

    private javax.swing.JPanel buildModulePlaceholder(String contractNote) {
        javax.swing.JPanel p = new javax.swing.JPanel(new org.netbeans.lib.awtextra.AbsoluteLayout());
        p.setBackground(new java.awt.Color(233, 231, 225));

        javax.swing.JLabel lblSub = new javax.swing.JLabel(contractNote);
        lblSub.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        lblSub.setForeground(new java.awt.Color(52, 65, 85));
        p.add(lblSub, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 12, 940, 22));

        return p;
    }

    private void setupModulesContainer() {
        dashboardContentPanel.setLayout(cardLayout);

        dashboardContentPanel.add(buildOverviewPanel(), "DASHBOARD");
        dashboardContentPanel.add(buildModulePlaceholder(
                "ADMIN: full CRUD | STAFF: view & search assigned laboratories only."), "LABORATORIES");
        dashboardContentPanel.add(buildModulePlaceholder(
                "Immutable lab_id per table; update table_number only; ON DELETE RESTRICT."), "LAB_TABLES");
        dashboardContentPanel.add(buildModulePlaceholder(
                "Inventory catalog & stock tracking."), "ITEMS");
        dashboardContentPanel.add(buildModulePlaceholder(
                "UNIQUE(lab_id, item_id); lab_id immutable on update (update item_id & required_quantity)."), "REQUIREMENTS");
        dashboardContentPanel.add(buildModulePlaceholder(
                "ADMIN: full CRUD on all labs | STAFF: view/create/update in assigned labs only (no delete)."), "LAB_SESSIONS");
        dashboardContentPanel.add(buildModulePlaceholder(
                "Equipment & lab maintenance issue tracking."), "MAINTENANCE");
        dashboardContentPanel.add(buildModulePlaceholder(
                "ADMIN only: user accounts, passwords & roles."), "USERS");
        dashboardContentPanel.add(buildModulePlaceholder(
                "ADMIN: full CRUD | STAFF: read-only directory view."), "INSTRUCTORS");
        dashboardContentPanel.add(buildModulePlaceholder(
                "ADMIN only: Many-to-Many STAFF <-> Laboratory assignments (LabStaffAssignment)."), "STAFF_ASSIGNMENT");
    }

    private void applyRoleRules() {
        lblRoleInfo.setText("ROLE: " + currentRole);
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentRole);

        btnUsers.setVisible(isAdmin);
        btnStaffAssignment.setVisible(isAdmin);
        btnInstructors.setVisible(true);
        administrationLabel.setVisible(true);
    }

    private void selectTab(String cardKey, javax.swing.JButton active, String crumb, String title) {
        breadcrumbLabel.setText(crumb);
        pageTitleLabel.setText(title);
        cardLayout.show(dashboardContentPanel, cardKey);

        javax.swing.JButton[] tabs = {
            btnDashboard, btnLaboratories, btnLabTables, btnItems,
            btnRequirements, btnLabSessions, btnMaintenance,
            btnUsers, btnInstructors, btnStaffAssignment
        };
        for (javax.swing.JButton b : tabs) {
            b.setBackground(new java.awt.Color(17, 24, 39));
            b.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        }
        if (active != null) {
            active.setBackground(new java.awt.Color(52, 65, 85));
            active.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        rootPanel = new javax.swing.JPanel();
        sidebarPanel = new javax.swing.JPanel();
        badgeBox = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblSubBrand = new javax.swing.JLabel();
        menuTitleLabel = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        btnLaboratories = new javax.swing.JButton();
        btnLabTables = new javax.swing.JButton();
        btnItems = new javax.swing.JButton();
        btnRequirements = new javax.swing.JButton();
        btnLabSessions = new javax.swing.JButton();
        btnMaintenance = new javax.swing.JButton();
        administrationLabel = new javax.swing.JLabel();
        btnUsers = new javax.swing.JButton();
        btnInstructors = new javax.swing.JButton();
        lblRoleInfo = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        btnStaffAssignment = new javax.swing.JButton();
        workspacePanel = new javax.swing.JPanel();
        topbarPanel = new javax.swing.JPanel();
        dashboardContentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Laboratory Management System");
        setBackground(new java.awt.Color(233, 231, 225));
        setPreferredSize(new java.awt.Dimension(1280, 800));

        rootPanel.setBackground(new java.awt.Color(233, 231, 225));
        rootPanel.setLayout(new java.awt.BorderLayout());

        sidebarPanel.setBackground(new java.awt.Color(17, 24, 39));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(250, 800));
        sidebarPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        badgeBox.setBackground(new java.awt.Color(214, 184, 121));

        javax.swing.GroupLayout badgeBoxLayout = new javax.swing.GroupLayout(badgeBox);
        badgeBox.setLayout(badgeBoxLayout);
        badgeBoxLayout.setHorizontalGroup(
            badgeBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 38, Short.MAX_VALUE)
        );
        badgeBoxLayout.setVerticalGroup(
            badgeBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 38, Short.MAX_VALUE)
        );

        sidebarPanel.add(badgeBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 24, 38, 38));

        lblBrand.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        lblBrand.setForeground(new java.awt.Color(233, 231, 225));
        lblBrand.setText("AN-NAJAH");
        sidebarPanel.add(lblBrand, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 22, 160, 22));

        lblSubBrand.setFont(new java.awt.Font("SansSerif", 1, 10)); // NOI18N
        lblSubBrand.setForeground(new java.awt.Color(214, 184, 121));
        lblSubBrand.setText("LAB MANAGEMENT");
        sidebarPanel.add(lblSubBrand, new org.netbeans.lib.awtextra.AbsoluteConstraints(68, 44, 160, 16));

        menuTitleLabel.setFont(new java.awt.Font("SansSerif", 1, 10)); // NOI18N
        menuTitleLabel.setForeground(new java.awt.Color(214, 184, 121));
        menuTitleLabel.setText("MAIN MENU");
        sidebarPanel.add(menuTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 86, 210, 16));

        btnDashboard.setBackground(new java.awt.Color(52, 65, 85));
        btnDashboard.setText("Dashboard");
        btnDashboard.addActionListener(this::btnDashboardActionPerformed);
        sidebarPanel.add(btnDashboard, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 110, 218, 38));

        btnLaboratories.setBackground(new java.awt.Color(17, 24, 39));
        btnLaboratories.setText("Laboratories");
        btnLaboratories.addActionListener(this::btnLaboratoriesActionPerformed);
        sidebarPanel.add(btnLaboratories, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 154, 218, 38));

        btnLabTables.setBackground(new java.awt.Color(17, 24, 39));
        btnLabTables.setText("Lab Tables");
        btnLabTables.addActionListener(this::btnLabTablesActionPerformed);
        sidebarPanel.add(btnLabTables, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 198, 218, 38));

        btnItems.setBackground(new java.awt.Color(17, 24, 39));
        btnItems.setText("Items");
        btnItems.addActionListener(this::btnItemsActionPerformed);
        sidebarPanel.add(btnItems, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 242, 218, 38));

        btnRequirements.setBackground(new java.awt.Color(17, 24, 39));
        btnRequirements.setText("Requirements");
        btnRequirements.addActionListener(this::btnRequirementsActionPerformed);
        sidebarPanel.add(btnRequirements, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 286, 218, 38));

        btnLabSessions.setBackground(new java.awt.Color(17, 24, 39));
        btnLabSessions.setText("Lab Sessions");
        btnLabSessions.addActionListener(this::btnLabSessionsActionPerformed);
        sidebarPanel.add(btnLabSessions, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 330, 218, 38));

        btnMaintenance.setBackground(new java.awt.Color(17, 24, 39));
        btnMaintenance.setText("Maintenance");
        btnMaintenance.addActionListener(this::btnMaintenanceActionPerformed);
        sidebarPanel.add(btnMaintenance, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 374, 218, 38));

        administrationLabel.setFont(new java.awt.Font("SansSerif", 1, 10)); // NOI18N
        administrationLabel.setForeground(new java.awt.Color(214, 184, 121));
        administrationLabel.setText("ADMINISTRATION");
        sidebarPanel.add(administrationLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 432, 210, 16));

        btnUsers.setBackground(new java.awt.Color(17, 24, 39));
        btnUsers.setText("Users");
        btnUsers.addActionListener(this::btnUsersActionPerformed);
        sidebarPanel.add(btnUsers, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 454, 218, 38));

        btnInstructors.setBackground(new java.awt.Color(17, 24, 39));
        btnInstructors.setText("Instructors");
        btnInstructors.addActionListener(this::btnInstructorsActionPerformed);
        sidebarPanel.add(btnInstructors, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 498, 218, 38));

        lblRoleInfo.setFont(new java.awt.Font("SansSerif", 1, 11)); // NOI18N
        lblRoleInfo.setForeground(new java.awt.Color(214, 184, 121));
        lblRoleInfo.setText("ROLE: ADMIN");
        sidebarPanel.add(lblRoleInfo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 672, 210, 18));

        btnLogout.setBackground(new java.awt.Color(233, 231, 225));
        btnLogout.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(52, 65, 85));
        btnLogout.setText("Sign Out");
        btnLogout.addActionListener(this::btnLogoutActionPerformed);
        sidebarPanel.add(btnLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 698, 218, 38));

        btnStaffAssignment.setBackground(new java.awt.Color(17, 24, 39));
        btnStaffAssignment.setText("Staff Assignment");
        btnStaffAssignment.addActionListener(this::btnStaffAssignmentActionPerformed);
        sidebarPanel.add(btnStaffAssignment, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 542, 218, 38));

        rootPanel.add(sidebarPanel, java.awt.BorderLayout.WEST);

        workspacePanel.setBackground(new java.awt.Color(233, 231, 225));
        workspacePanel.setLayout(new java.awt.BorderLayout());

        topbarPanel.setBackground(new java.awt.Color(233, 231, 225));
        topbarPanel.setPreferredSize(new java.awt.Dimension(1030, 80));
        topbarPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        workspacePanel.add(topbarPanel, java.awt.BorderLayout.NORTH);

        dashboardContentPanel.setBackground(new java.awt.Color(233, 231, 225));
        dashboardContentPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        workspacePanel.add(dashboardContentPanel, java.awt.BorderLayout.CENTER);

        rootPanel.add(workspacePanel, java.awt.BorderLayout.CENTER);

        getContentPane().add(rootPanel, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed
        // TODO add your handling code here:
        selectTab("DASHBOARD", btnDashboard, "WORKSPACE / OVERVIEW", "Dashboard");
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnLaboratoriesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaboratoriesActionPerformed
        // TODO add your handling code here:
        selectTab("LABORATORIES", btnLaboratories, "WORKSPACE / LABORATORIES", "Laboratories");
    }//GEN-LAST:event_btnLaboratoriesActionPerformed

    private void btnLabTablesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLabTablesActionPerformed
        // TODO add your handling code here:
        selectTab("LAB_TABLES", btnLabTables, "WORKSPACE / LAB TABLES", "Lab Tables");
    }//GEN-LAST:event_btnLabTablesActionPerformed

    private void btnItemsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnItemsActionPerformed
        // TODO add your handling code here:
        selectTab("ITEMS", btnItems, "WORKSPACE / INVENTORY", "Items");
    }//GEN-LAST:event_btnItemsActionPerformed

    private void btnRequirementsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequirementsActionPerformed
        // TODO add your handling code here:
        selectTab("REQUIREMENTS", btnRequirements, "WORKSPACE / REQUIREMENTS", "Table Requirements");
    }//GEN-LAST:event_btnRequirementsActionPerformed

    private void btnLabSessionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLabSessionsActionPerformed
        // TODO add your handling code here:
        selectTab("LAB_SESSIONS", btnLabSessions, "WORKSPACE / SESSIONS", "Lab Sessions");
    }//GEN-LAST:event_btnLabSessionsActionPerformed

    private void btnMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMaintenanceActionPerformed
        // TODO add your handling code here:
        selectTab("MAINTENANCE", btnMaintenance, "WORKSPACE / MAINTENANCE", "Maintenance Issues");
    }//GEN-LAST:event_btnMaintenanceActionPerformed

    private void btnUsersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUsersActionPerformed
        // TODO add your handling code here:
        selectTab("USERS", btnUsers, "ADMINISTRATION / USERS", "Users");
    }//GEN-LAST:event_btnUsersActionPerformed

    private void btnInstructorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInstructorsActionPerformed
        // TODO add your handling code here:
        selectTab("INSTRUCTORS", btnInstructors, "ADMINISTRATION / INSTRUCTORS", "Instructors");
    }//GEN-LAST:event_btnInstructorsActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        new LoginFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnStaffAssignmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffAssignmentActionPerformed
        // TODO add your handling code here:
        selectTab("STAFF_ASSIGNMENT", btnStaffAssignment, "ADMINISTRATION / ASSIGNMENTS", "Staff Assignment");
    }//GEN-LAST:event_btnStaffAssignmentActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new DashboardFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel administrationLabel;
    private javax.swing.JPanel badgeBox;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnInstructors;
    private javax.swing.JButton btnItems;
    private javax.swing.JButton btnLabSessions;
    private javax.swing.JButton btnLabTables;
    private javax.swing.JButton btnLaboratories;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnMaintenance;
    private javax.swing.JButton btnRequirements;
    private javax.swing.JButton btnStaffAssignment;
    private javax.swing.JButton btnUsers;
    private javax.swing.JPanel dashboardContentPanel;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblRoleInfo;
    private javax.swing.JLabel lblSubBrand;
    private javax.swing.JLabel menuTitleLabel;
    private javax.swing.JPanel rootPanel;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JPanel topbarPanel;
    private javax.swing.JPanel workspacePanel;
    // End of variables declaration//GEN-END:variables
}
