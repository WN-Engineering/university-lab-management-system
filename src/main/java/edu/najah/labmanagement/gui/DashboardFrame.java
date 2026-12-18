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
    private edu.najah.labmanagement.model.AppUser currentUser;

    private javax.swing.JLabel breadcrumbLabel;
    private javax.swing.JLabel pageTitleLabel;
    private javax.swing.JButton btnRefreshOverview;

    private javax.swing.JLabel lblStatLabs;
    private javax.swing.JLabel lblStatSessions;
    private javax.swing.JLabel lblStatItems;
    private javax.swing.JLabel lblStatIssues;
    private javax.swing.JLabel lblOverviewNote;
    
    private LaboratoriesPanel laboratoriesPanel;
    private LabTablesPanel labTablesPanel;
    private ItemsPanel itemsPanel;
    private TableRequirementsPanel tableRequirementsPanel;
    private LabSessionsPanel labSessionsPanel;
    private MaintenanceIssuesPanel maintenanceIssuesPanel;
    private UsersPanel usersPanel;
    private InstructorsPanel instructorsPanel;
    private StaffAssignmentPanel staffAssignmentPanel;
    
    private final edu.najah.labmanagement.service.AuthService authService = new edu.najah.labmanagement.service.AuthService();

    public DashboardFrame() {
        initComponents();

        this.currentUser = edu.najah.labmanagement.util.SessionManager.getCurrentUser();
        if (this.currentUser == null) {
            java.awt.EventQueue.invokeLater(() -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
            return;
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
        loadOverviewMetrics();
    }
    
    private boolean isAdmin() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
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
        topbarPanel.add(pageTitleLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 34, 420, 34));

        btnRefreshOverview = new javax.swing.JButton("Refresh");
        btnRefreshOverview.setFocusPainted(false);
        btnRefreshOverview.setBackground(new java.awt.Color(250, 249, 246));
        btnRefreshOverview.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRefreshOverview.addActionListener(e -> loadOverviewMetrics());
        topbarPanel.add(btnRefreshOverview, new org.netbeans.lib.awtextra.AbsoluteConstraints(916, 24, 90, 32));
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

        String username = currentUser != null && currentUser.getUsername() != null
                ? currentUser.getUsername() : "User";
        javax.swing.JLabel lblWelcome = new javax.swing.JLabel("Welcome, " + username);
        lblWelcome.setFont(new java.awt.Font("Serif", java.awt.Font.BOLD, 22));
        lblWelcome.setForeground(new java.awt.Color(17, 24, 39));
        overview.add(lblWelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 12, 450, 28));

        String scopeText = isAdmin()
                ? "Administrator view — full access across all university laboratories."
                : "Staff view — scoped to your assigned laboratories.";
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
        statsRow.add(makeCard("Accessible Labs", "—", new java.awt.Color(52, 65, 85), h1));
        statsRow.add(makeCard("Lab Sessions", "—", new java.awt.Color(214, 184, 121), h2));
        statsRow.add(makeCard("Catalog Items", "—", new java.awt.Color(17, 24, 39), h3));
        statsRow.add(makeCard("Unresolved Issues", "—", new java.awt.Color(180, 130, 50), h4));

        lblStatLabs = h1[0];
        lblStatSessions = h2[0];
        lblStatItems = h3[0];
        lblStatIssues = h4[0];

        overview.add(statsRow, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 76, 974, 128));

        javax.swing.JPanel recentCard = makeCard("System Status", "Active Session", new java.awt.Color(214, 184, 121), null);
        lblOverviewNote = new javax.swing.JLabel("Loading summary from Backend services...");
        lblOverviewNote.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        lblOverviewNote.setForeground(new java.awt.Color(52, 65, 85));
        recentCard.add(lblOverviewNote, new org.netbeans.lib.awtextra.AbsoluteConstraints(18, 115, 850, 24));
        overview.add(recentCard, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 224, 974, 440));

        return overview;
    }
    
    private void loadOverviewMetrics() {
        if (currentUser == null || lblOverviewNote == null) {
            return;
        }
        lblOverviewNote.setText("Loading summary from Backend services...");

        new javax.swing.SwingWorker<int[], Void>() {
            private String errorMsg;

            @Override
            protected int[] doInBackground() {
                try {
                    int labsCount = new edu.najah.labmanagement.service.LaboratoryService().getAllLaboratories().size();
                    int sessionsCount = new edu.najah.labmanagement.service.LabSessionService().getAllLabSessions().size();
                    int itemsCount = new edu.najah.labmanagement.service.ItemService().getAllItems().size();
                    int unresolvedCount = new edu.najah.labmanagement.service.MaintenanceIssueService()
                            .getUnresolvedMaintenanceIssues().size();
                    return new int[]{labsCount, sessionsCount, itemsCount, unresolvedCount};
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Failed to load overview metrics", ex);
                    errorMsg = "Database error: " + ex.getMessage();
                    return null;
                } catch (SecurityException ex) {
                    errorMsg = "Access error: " + ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    int[] counts = get();
                    if (counts != null) {
                        lblStatLabs.setText(String.valueOf(counts[0]));
                        lblStatSessions.setText(String.valueOf(counts[1]));
                        lblStatItems.setText(String.valueOf(counts[2]));
                        lblStatIssues.setText(String.valueOf(counts[3]));
                        lblOverviewNote.setText("Synced with PostgreSQL via Service Layer.");
                    } else {
                        lblOverviewNote.setText(errorMsg != null ? errorMsg : "Unable to load summary.");
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading overview metrics", ex);
                    lblOverviewNote.setText("Unexpected error loading summary.");
                }
            }
        }.execute();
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
        
        laboratoriesPanel = new LaboratoriesPanel();
        dashboardContentPanel.add(laboratoriesPanel, "LABORATORIES");
        
        labTablesPanel = new LabTablesPanel();
        dashboardContentPanel.add(labTablesPanel, "LAB_TABLES");
        
        itemsPanel = new ItemsPanel();
        dashboardContentPanel.add(itemsPanel, "ITEMS");

        tableRequirementsPanel = new TableRequirementsPanel();
        dashboardContentPanel.add(tableRequirementsPanel, "REQUIREMENTS");

        labSessionsPanel = new LabSessionsPanel();
        dashboardContentPanel.add(labSessionsPanel, "LAB_SESSIONS");

        maintenanceIssuesPanel = new MaintenanceIssuesPanel();
        dashboardContentPanel.add(maintenanceIssuesPanel, "MAINTENANCE");
        
        usersPanel = new UsersPanel();
        dashboardContentPanel.add(usersPanel, "USERS");
        
        instructorsPanel = new InstructorsPanel();
        dashboardContentPanel.add(instructorsPanel, "INSTRUCTORS");
        
        staffAssignmentPanel = new StaffAssignmentPanel();
        dashboardContentPanel.add(staffAssignmentPanel, "STAFF_ASSIGNMENT");
    }

    private void applyRoleRules() {
        String roleText = (currentUser != null && currentUser.getRole() != null)
                ? currentUser.getRole().toUpperCase() : "STAFF";
        String userText = (currentUser != null && currentUser.getUsername() != null)
                ? currentUser.getUsername() : "";
        lblRoleInfo.setText(userText.isEmpty() ? "ROLE: " + roleText : userText + " (" + roleText + ")");

        boolean admin = isAdmin();
        btnUsers.setVisible(admin);
        btnStaffAssignment.setVisible(admin);
        btnInstructors.setVisible(true);
        administrationLabel.setVisible(true);
    }

    private void selectTab(String cardKey, javax.swing.JButton active, String crumb, String title) {
        breadcrumbLabel.setText(crumb);
        pageTitleLabel.setText(title);
        btnRefreshOverview.setVisible("DASHBOARD".equals(cardKey));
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
    
    private void openChangePasswordDialog() {
        edu.najah.labmanagement.model.AppUser currentUser =
                edu.najah.labmanagement.util.SessionManager.getCurrentUser();
        if (currentUser == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "No active session found. Please log in again.",
                    "Session Error",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.awt.Color warmIvory = new java.awt.Color(233, 231, 225);
        java.awt.Color offWhite = new java.awt.Color(250, 249, 246);
        java.awt.Color midnightNavy = new java.awt.Color(17, 24, 39);
        java.awt.Color slateBlue = new java.awt.Color(52, 65, 85);
        java.awt.Color borderCol = new java.awt.Color(214, 211, 201);

        javax.swing.JPasswordField txtCurrentPass = new javax.swing.JPasswordField(18);
        javax.swing.JPasswordField txtNewPass = new javax.swing.JPasswordField(18);
        javax.swing.JPasswordField txtConfirmPass = new javax.swing.JPasswordField(18);

        javax.swing.JPasswordField[] fields = {txtCurrentPass, txtNewPass, txtConfirmPass};
        for (javax.swing.JPasswordField pf : fields) {
            pf.setBackground(offWhite);
            pf.setForeground(midnightNavy);
            pf.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
            pf.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(borderCol, 1),
                    javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        }

        javax.swing.JPanel formPanel = new javax.swing.JPanel(new java.awt.GridLayout(3, 2, 10, 10));
        formPanel.setBackground(warmIvory);
        formPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 6, 12));

        String[] labelsText = {"Current Password:", "New Password:", "Confirm New Password:"};
        for (int i = 0; i < labelsText.length; i++) {
            javax.swing.JLabel lbl = new javax.swing.JLabel(labelsText[i]);
            lbl.setForeground(slateBlue);
            lbl.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
            formPanel.add(lbl);
            formPanel.add(fields[i]);
        }

        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this,
                formPanel,
                "Change Password — " + currentUser.getUsername(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE);

        if (choice != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String currentPassword = new String(txtCurrentPass.getPassword());
        String newPassword = new String(txtNewPass.getPassword());
        String confirmPassword = new String(txtConfirmPass.getPassword());

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "All password fields are required.",
                    "Validation Error",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "New password and confirmation do not match.",
                    "Validation Error",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnChangePassword.setEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return authService.changePassword(currentPassword, newPassword);
                } catch (java.sql.SQLException ex) {
                    errorMsg = "Database error: " + ex.getMessage();
                    return null;
                } catch (SecurityException | IllegalArgumentException ex) {
                    errorMsg = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                btnChangePassword.setEnabled(true);
                try {
                    Boolean changed = get();
                    if (Boolean.TRUE.equals(changed)) {
                        javax.swing.JOptionPane.showMessageDialog(
                                DashboardFrame.this,
                                "Password updated successfully.",
                                "Success",
                                javax.swing.JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        javax.swing.JOptionPane.showMessageDialog(
                                DashboardFrame.this,
                                errorMsg != null ? errorMsg : "Could not change password.",
                                "Change Password Failed",
                                javax.swing.JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    javax.swing.JOptionPane.showMessageDialog(
                            DashboardFrame.this,
                            "Unexpected error while changing password.",
                            "Error",
                            javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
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
        accountLabel = new javax.swing.JLabel();
        btnChangePassword = new javax.swing.JButton();
        workspacePanel = new javax.swing.JPanel();
        topbarPanel = new javax.swing.JPanel();
        dashboardContentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Laboratory Management System");
        setBackground(new java.awt.Color(233, 231, 225));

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
        btnDashboard.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDashboard.addActionListener(this::btnDashboardActionPerformed);
        sidebarPanel.add(btnDashboard, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 110, 218, 38));

        btnLaboratories.setBackground(new java.awt.Color(17, 24, 39));
        btnLaboratories.setText("Laboratories");
        btnLaboratories.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLaboratories.addActionListener(this::btnLaboratoriesActionPerformed);
        sidebarPanel.add(btnLaboratories, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 154, 218, 38));

        btnLabTables.setBackground(new java.awt.Color(17, 24, 39));
        btnLabTables.setText("Lab Tables");
        btnLabTables.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLabTables.addActionListener(this::btnLabTablesActionPerformed);
        sidebarPanel.add(btnLabTables, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 198, 218, 38));

        btnItems.setBackground(new java.awt.Color(17, 24, 39));
        btnItems.setText("Items");
        btnItems.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnItems.addActionListener(this::btnItemsActionPerformed);
        sidebarPanel.add(btnItems, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 242, 218, 38));

        btnRequirements.setBackground(new java.awt.Color(17, 24, 39));
        btnRequirements.setText("Requirements");
        btnRequirements.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRequirements.addActionListener(this::btnRequirementsActionPerformed);
        sidebarPanel.add(btnRequirements, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 286, 218, 38));

        btnLabSessions.setBackground(new java.awt.Color(17, 24, 39));
        btnLabSessions.setText("Lab Sessions");
        btnLabSessions.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLabSessions.addActionListener(this::btnLabSessionsActionPerformed);
        sidebarPanel.add(btnLabSessions, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 330, 218, 38));

        btnMaintenance.setBackground(new java.awt.Color(17, 24, 39));
        btnMaintenance.setText("Maintenance");
        btnMaintenance.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnMaintenance.addActionListener(this::btnMaintenanceActionPerformed);
        sidebarPanel.add(btnMaintenance, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 374, 218, 38));

        administrationLabel.setFont(new java.awt.Font("SansSerif", 1, 10)); // NOI18N
        administrationLabel.setForeground(new java.awt.Color(214, 184, 121));
        administrationLabel.setText("ADMINISTRATION");
        sidebarPanel.add(administrationLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 432, 210, 16));

        btnUsers.setBackground(new java.awt.Color(17, 24, 39));
        btnUsers.setText("Users");
        btnUsers.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnUsers.addActionListener(this::btnUsersActionPerformed);
        sidebarPanel.add(btnUsers, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 454, 218, 38));

        btnInstructors.setBackground(new java.awt.Color(17, 24, 39));
        btnInstructors.setText("Instructors");
        btnInstructors.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnInstructors.addActionListener(this::btnInstructorsActionPerformed);
        sidebarPanel.add(btnInstructors, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 498, 218, 38));

        lblRoleInfo.setFont(new java.awt.Font("SansSerif", 1, 11)); // NOI18N
        lblRoleInfo.setForeground(new java.awt.Color(121, 184, 214));
        lblRoleInfo.setText("ROLE: ADMIN");
        sidebarPanel.add(lblRoleInfo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 636, 210, 18));

        btnLogout.setBackground(new java.awt.Color(233, 231, 225));
        btnLogout.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(52, 65, 85));
        btnLogout.setText("Sign Out");
        btnLogout.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLogout.addActionListener(this::btnLogoutActionPerformed);
        sidebarPanel.add(btnLogout, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 698, 218, 38));

        btnStaffAssignment.setBackground(new java.awt.Color(17, 24, 39));
        btnStaffAssignment.setText("Staff Assignment");
        btnStaffAssignment.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnStaffAssignment.addActionListener(this::btnStaffAssignmentActionPerformed);
        sidebarPanel.add(btnStaffAssignment, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 542, 218, 38));

        accountLabel.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        accountLabel.setForeground(new java.awt.Color(214, 184, 121));
        accountLabel.setText("ACCOUNT");
        sidebarPanel.add(accountLabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 610, 210, 16));

        btnChangePassword.setBackground(new java.awt.Color(55, 41, 31));
        btnChangePassword.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnChangePassword.setForeground(new java.awt.Color(255, 249, 246));
        btnChangePassword.setText("Change Password");
        btnChangePassword.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnChangePassword.addActionListener(this::btnChangePasswordActionPerformed);
        sidebarPanel.add(btnChangePassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 662, 218, 30));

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
        loadOverviewMetrics();
    }//GEN-LAST:event_btnDashboardActionPerformed

    private void btnLaboratoriesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaboratoriesActionPerformed
        // TODO add your handling code here:
        selectTab("LABORATORIES", btnLaboratories, "WORKSPACE / LABORATORIES", "Laboratories");
        laboratoriesPanel.refreshData();
    }//GEN-LAST:event_btnLaboratoriesActionPerformed

    private void btnLabTablesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLabTablesActionPerformed
        // TODO add your handling code here:
        selectTab("LAB_TABLES", btnLabTables, "WORKSPACE / LAB TABLES", "Lab Tables");
        labTablesPanel.refreshData();
    }//GEN-LAST:event_btnLabTablesActionPerformed

    private void btnItemsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnItemsActionPerformed
        // TODO add your handling code here:
        selectTab("ITEMS", btnItems, "WORKSPACE / ITEMS", "Item Catalog");
        itemsPanel.refreshData();
    }//GEN-LAST:event_btnItemsActionPerformed

    private void btnRequirementsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequirementsActionPerformed
        // TODO add your handling code here:
        selectTab("REQUIREMENTS", btnRequirements, "WORKSPACE / REQUIREMENTS", "Table Requirements");
        tableRequirementsPanel.refreshData();
    }//GEN-LAST:event_btnRequirementsActionPerformed

    private void btnLabSessionsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLabSessionsActionPerformed
        // TODO add your handling code here:
        selectTab("LAB_SESSIONS", btnLabSessions, "WORKSPACE / LAB SESSIONS", "Lab Sessions");
        labSessionsPanel.refreshData();
    }//GEN-LAST:event_btnLabSessionsActionPerformed

    private void btnMaintenanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMaintenanceActionPerformed
        // TODO add your handling code here:
        selectTab("MAINTENANCE", btnMaintenance, "WORKSPACE / MAINTENANCE", "Maintenance");
        maintenanceIssuesPanel.refreshData();
    }//GEN-LAST:event_btnMaintenanceActionPerformed

    private void btnUsersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUsersActionPerformed
        // TODO add your handling code here:
        selectTab("USERS", btnUsers, "WORKSPACE / USERS", "Users");
        usersPanel.refreshData();
    }//GEN-LAST:event_btnUsersActionPerformed

    private void btnInstructorsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInstructorsActionPerformed
        // TODO add your handling code here:
        selectTab("INSTRUCTORS", btnInstructors, "WORKSPACE / INSTRUCTORS", "Instructors");
        instructorsPanel.refreshData();
    }//GEN-LAST:event_btnInstructorsActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        new edu.najah.labmanagement.service.AuthService().logout();
        new LoginFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnStaffAssignmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffAssignmentActionPerformed
        // TODO add your handling code here:
        selectTab("STAFF_ASSIGNMENT", btnStaffAssignment, "WORKSPACE / STAFF ASSIGNMENT", "Staff Assignment");
        staffAssignmentPanel.refreshData();
    }//GEN-LAST:event_btnStaffAssignmentActionPerformed

    private void btnChangePasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangePasswordActionPerformed
        // TODO add your handling code here:
        openChangePasswordDialog();
    }//GEN-LAST:event_btnChangePasswordActionPerformed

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
    private javax.swing.JLabel accountLabel;
    private javax.swing.JLabel administrationLabel;
    private javax.swing.JPanel badgeBox;
    private javax.swing.JButton btnChangePassword;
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
