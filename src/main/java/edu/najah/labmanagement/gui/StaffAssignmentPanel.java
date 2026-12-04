/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class StaffAssignmentPanel extends javax.swing.JPanel {

    /**
     * Creates new form StaffAssignmentPanel
     */
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(StaffAssignmentPanel.class.getName());

    private final edu.najah.labmanagement.service.LabStaffAssignmentService assignmentService =
            new edu.najah.labmanagement.service.LabStaffAssignmentService();
    private final edu.najah.labmanagement.service.LaboratoryService laboratoryService =
            new edu.najah.labmanagement.service.LaboratoryService();
    private final edu.najah.labmanagement.service.AuthService authService =
            new edu.najah.labmanagement.service.AuthService();

    private javax.swing.table.DefaultTableModel tableModel;
    private final java.util.List<edu.najah.labmanagement.model.LabStaffAssignment> currentRows =
            new java.util.ArrayList<>();
    private final java.util.List<edu.najah.labmanagement.model.Laboratory> allLabs =
            new java.util.ArrayList<>();
    private final java.util.List<edu.najah.labmanagement.model.AppUser> staffUsers =
            new java.util.ArrayList<>();
    private final java.util.Map<Integer, String> labLabelsById = new java.util.HashMap<>();
    private final java.util.Map<Integer, String> usernamesById = new java.util.HashMap<>();

    private boolean initialized = false;
    private boolean loadingCombos = false;
    
    public StaffAssignmentPanel() {
        initComponents();
    }
    
    private static class LabComboItem {
        final int labId;
        final String label;

        LabComboItem(int labId, String label) {
            this.labId = labId;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class StaffComboItem {
        final int userId;
        final String label;

        StaffComboItem(int userId, String label) {
            this.userId = userId;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private boolean isAdmin() {
        edu.najah.labmanagement.model.AppUser user =
                edu.najah.labmanagement.util.SessionManager.getCurrentUser();
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    public void refreshData() {
        if (!initialized) {
            setupTable();
            applyPanelStyle();
            applyRolePermissions();
            initialized = true;
        }
        loadLookupsAndAssignments();
    }

    private void applyPanelStyle() {
        java.awt.Color warmIvory = new java.awt.Color(233, 231, 225);
        java.awt.Color offWhite = new java.awt.Color(250, 249, 246);
        java.awt.Color midnightNavy = new java.awt.Color(17, 24, 39);
        java.awt.Color slateBlue = new java.awt.Color(52, 65, 85);
        java.awt.Color champagne = new java.awt.Color(214, 184, 121);
        java.awt.Color borderCol = new java.awt.Color(214, 211, 201);

        setBackground(warmIvory);
        topBarPanel.setBackground(warmIvory);
        statusPanel.setBackground(warmIvory);

        lblSubtitle.setForeground(slateBlue);
        lblFilter.setForeground(midnightNavy);
        lblStatus.setForeground(slateBlue);

        btnAdd.setBackground(champagne);
        btnAdd.setForeground(midnightNavy);
        btnAdd.setFocusPainted(false);

        btnRefresh.setBackground(offWhite);
        btnRefresh.setForeground(midnightNavy);
        btnRefresh.setFocusPainted(false);

        cmbLaboratory.setBackground(offWhite);
        cmbLaboratory.setForeground(midnightNavy);

        scrollPane.setBackground(warmIvory);
        scrollPane.getViewport().setBackground(offWhite);
        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createEmptyBorder(0, 32, 0, 32),
                javax.swing.BorderFactory.createLineBorder(borderCol, 1)));

        tblAssignments.setBackground(offWhite);
        tblAssignments.setForeground(midnightNavy);
        tblAssignments.setGridColor(borderCol);
        tblAssignments.setSelectionBackground(warmIvory);
        tblAssignments.setSelectionForeground(midnightNavy);
        tblAssignments.getTableHeader().setBackground(warmIvory);
        tblAssignments.getTableHeader().setForeground(midnightNavy);
    }

    private void setupTable() {
        boolean admin = isAdmin();
        String[] columns = admin
                ? new String[]{"User ID", "Staff Username", "Laboratory", "Actions"}
                : new String[]{"User ID", "Staff Username", "Laboratory"};

        tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return admin && column == 3;
            }
        };

        tblAssignments.setModel(tableModel);
        tblAssignments.setRowHeight(36);
        tblAssignments.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        tblAssignments.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tblAssignments.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblAssignments.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblAssignments.getColumnModel().getColumn(0).setMaxWidth(95);

        if (admin) {
            javax.swing.table.TableColumn actionCol = tblAssignments.getColumnModel().getColumn(3);
            actionCol.setPreferredWidth(120);
            actionCol.setMaxWidth(140);
            actionCol.setCellRenderer(new ActionButtonRenderer());
            actionCol.setCellEditor(new ActionButtonEditor());
        }
    }

    private void applyRolePermissions() {
        btnAdd.setVisible(isAdmin());
    }

    private void setControlsEnabled(boolean enabled) {
        boolean admin = isAdmin();
        cmbLaboratory.setEnabled(enabled && admin);
        btnRefresh.setEnabled(enabled && admin);
        btnAdd.setEnabled(enabled && admin);
        tblAssignments.setEnabled(enabled && admin);
    }

    private static class LookupBundle {
        final java.util.List<edu.najah.labmanagement.model.Laboratory> labs;
        final java.util.List<edu.najah.labmanagement.model.AppUser> users;

        LookupBundle(java.util.List<edu.najah.labmanagement.model.Laboratory> labs,
                     java.util.List<edu.najah.labmanagement.model.AppUser> users) {
            this.labs = labs;
            this.users = users;
        }
    }

    @SuppressWarnings("unchecked")
    private void loadLookupsAndAssignments() {
        if (tblAssignments.isEditing()) {
            tblAssignments.getCellEditor().stopCellEditing();
        }
        if (!isAdmin()) {
            currentRows.clear();
            tableModel.setRowCount(0);
            setControlsEnabled(false);
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Access denied. Staff assignment requires ADMIN role.");
            return;
        }

        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading laboratories, staff users, and assignments...");

        Integer previouslySelectedLabId = null;
        Object sel = cmbLaboratory.getSelectedItem();
        if (sel instanceof LabComboItem item) {
            previouslySelectedLabId = item.labId;
        }
        final Integer targetLabId = previouslySelectedLabId;

        new javax.swing.SwingWorker<LookupBundle, Void>() {
            private String errorMsg;

            @Override
            protected LookupBundle doInBackground() {
                try {
                    java.util.List<edu.najah.labmanagement.model.Laboratory> labs =
                            laboratoryService.getAllLaboratories();
                    java.util.List<edu.najah.labmanagement.model.AppUser> users =
                            authService.getAllUsers();
                    return new LookupBundle(labs, users);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading assignment lookups", ex);
                    errorMsg = "Database error: " + ex.getMessage();
                    return null;
                } catch (SecurityException ex) {
                    errorMsg = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    LookupBundle bundle = get();
                    if (bundle == null) {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load data."));
                        setControlsEnabled(true);
                        return;
                    }

                    allLabs.clear();
                    allLabs.addAll(bundle.labs);
                    labLabelsById.clear();

                    loadingCombos = true;
                    javax.swing.DefaultComboBoxModel model = new javax.swing.DefaultComboBoxModel();
                    int selectIndex = 0;

                    for (int i = 0; i < bundle.labs.size(); i++) {
                        edu.najah.labmanagement.model.Laboratory lab = bundle.labs.get(i);
                        String label = lab.getName() + " (" + lab.getRoomNumber() + ")";
                        labLabelsById.put(lab.getLabId(), label);
                        model.addElement(new LabComboItem(lab.getLabId(), label));
                        if (targetLabId != null && targetLabId == lab.getLabId()) {
                            selectIndex = i;
                        }
                    }
                    cmbLaboratory.setModel(model);
                    if (model.getSize() > 0) {
                        cmbLaboratory.setSelectedIndex(selectIndex);
                    }
                    loadingCombos = false;

                    staffUsers.clear();
                    usernamesById.clear();
                    for (edu.najah.labmanagement.model.AppUser u : bundle.users) {
                        usernamesById.put(u.getUserId(), u.getUsername());
                        if ("STAFF".equalsIgnoreCase(u.getRole())) {
                            staffUsers.add(u);
                        }
                    }

                    LabComboItem currentLab = (LabComboItem) cmbLaboratory.getSelectedItem();
                    if (currentLab != null) {
                        loadAssignmentsByLab(currentLab.labId);
                    } else {
                        currentRows.clear();
                        tableModel.setRowCount(0);
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (0 laboratories)");
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    loadingCombos = false;
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading lookups", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading data.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void loadAssignmentsByLab(int labId) {
        if (tblAssignments.isEditing()) {
            tblAssignments.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading staff assignments for laboratory #" + labId + "...");

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.LabStaffAssignment>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.LabStaffAssignment> doInBackground() {
                try {
                    return assignmentService.getAssignmentsByLabId(labId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading staff assignments", ex);
                    errorMsg = "Database error: " + ex.getMessage();
                    return null;
                } catch (SecurityException | IllegalArgumentException ex) {
                    errorMsg = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    java.util.List<edu.najah.labmanagement.model.LabStaffAssignment> list = get();
                    if (list != null) {
                        currentRows.clear();
                        currentRows.addAll(list);
                        tableModel.setRowCount(0);
                        for (edu.najah.labmanagement.model.LabStaffAssignment a : list) {
                            String username = usernamesById.getOrDefault(
                                    a.getUserId(), "User #" + a.getUserId());
                            String labLabel = labLabelsById.getOrDefault(
                                    a.getLabId(), "Lab #" + a.getLabId());
                            tableModel.addRow(new Object[]{
                                a.getUserId(), username, labLabel, "REMOVE"
                            });
                        }
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (" + list.size() + " assigned staff)");
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load assignments."));
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading assignments", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading assignments.");
                } finally {
                    setControlsEnabled(true);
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

        topBarPanel = new javax.swing.JPanel();
        lblSubtitle = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();
        lblFilter = new javax.swing.JLabel();
        cmbLaboratory = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        tblAssignments = new javax.swing.JTable();
        statusPanel = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();

        setBackground(new java.awt.Color(233, 231, 225));
        setPreferredSize(new java.awt.Dimension(1030, 720));
        setLayout(new java.awt.BorderLayout());

        topBarPanel.setBackground(new java.awt.Color(233, 231, 225));
        topBarPanel.setPreferredSize(new java.awt.Dimension(1030, 105));
        topBarPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblSubtitle.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(52, 65, 85));
        lblSubtitle.setText("Assign staff users to laboratories and manage lab access (ADMIN only)");
        topBarPanel.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 14, 580, 22));

        btnAdd.setBackground(new java.awt.Color(214, 184, 121));
        btnAdd.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(17, 24, 39));
        btnAdd.setText("+ Assign Staff");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        topBarPanel.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 10, 168, 36));

        lblFilter.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblFilter.setForeground(new java.awt.Color(17, 24, 39));
        lblFilter.setText("Laboratory:");
        topBarPanel.add(lblFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 63, 95, 24));

        cmbLaboratory.setBackground(new java.awt.Color(250, 249, 246));
        cmbLaboratory.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        cmbLaboratory.setForeground(new java.awt.Color(17, 24, 39));
        cmbLaboratory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbLaboratory.addActionListener(this::cmbLaboratoryActionPerformed);
        topBarPanel.add(cmbLaboratory, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 58, 440, 34));

        btnRefresh.setBackground(new java.awt.Color(250, 249, 246));
        btnRefresh.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(17, 24, 39));
        btnRefresh.setText("Refresh");
        btnRefresh.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);
        topBarPanel.add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(902, 58, 96, 34));

        add(topBarPanel, java.awt.BorderLayout.NORTH);

        scrollPane.setBackground(new java.awt.Color(250, 249, 246));

        tblAssignments.setBackground(new java.awt.Color(250, 249, 246));
        tblAssignments.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        tblAssignments.setForeground(new java.awt.Color(17, 24, 39));
        tblAssignments.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblAssignments.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        tblAssignments.setGridColor(new java.awt.Color(214, 211, 201));
        tblAssignments.setRowHeight(36);
        tblAssignments.setSelectionBackground(new java.awt.Color(233, 231, 225));
        tblAssignments.setSelectionForeground(new java.awt.Color(17, 24, 39));
        scrollPane.setViewportView(tblAssignments);

        add(scrollPane, java.awt.BorderLayout.CENTER);

        statusPanel.setBackground(new java.awt.Color(233, 231, 225));
        statusPanel.setOpaque(false);
        statusPanel.setPreferredSize(new java.awt.Dimension(1030, 38));
        statusPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblStatus.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Ready");
        statusPanel.add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 9, 960, 20));

        add(statusPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
        if (!isAdmin()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Only ADMIN can assign staff to laboratories.");
            return;
        }
        if (allLabs.isEmpty() || staffUsers.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Ensure at least one laboratory and one STAFF user exist.");
            return;
        }

        javax.swing.JComboBox<LabComboItem> cmbLabSelect = new javax.swing.JComboBox<>();
        Object currentFilter = cmbLaboratory.getSelectedItem();
        Integer preselectedLabId = (currentFilter instanceof LabComboItem item) ? item.labId : null;
        int preselectIdx = 0;

        for (int i = 0; i < allLabs.size(); i++) {
            edu.najah.labmanagement.model.Laboratory lab = allLabs.get(i);
            String label = labLabelsById.getOrDefault(lab.getLabId(), lab.getName());
            cmbLabSelect.addItem(new LabComboItem(lab.getLabId(), label));
            if (preselectedLabId != null && preselectedLabId == lab.getLabId()) {
                preselectIdx = i;
            }
        }
        cmbLabSelect.setSelectedIndex(preselectIdx);

        javax.swing.JComboBox<StaffComboItem> cmbStaffSelect = new javax.swing.JComboBox<>();
        for (edu.najah.labmanagement.model.AppUser u : staffUsers) {
            cmbStaffSelect.addItem(new StaffComboItem(
                    u.getUserId(), u.getUsername() + " (ID: " + u.getUserId() + ")"));
        }

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(2, 2, 8, 8));
        form.add(new javax.swing.JLabel("Laboratory:"));
        form.add(cmbLabSelect);
        form.add(new javax.swing.JLabel("Staff User:"));
        form.add(cmbStaffSelect);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Assign Staff to Laboratory",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        LabComboItem chosenLab = (LabComboItem) cmbLabSelect.getSelectedItem();
        StaffComboItem chosenStaff = (StaffComboItem) cmbStaffSelect.getSelectedItem();
        if (chosenLab == null || chosenStaff == null) {
            return;
        }

        int labId = chosenLab.labId;
        int userId = chosenStaff.userId;
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Integer, Void>() {
            private String errorMsg;

            @Override
            protected Integer doInBackground() {
                try {
                    return assignmentService.assignStaffToLab(userId, labId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error assigning staff to lab", ex);
                    errorMsg = "Database error (staff may already be assigned): " + ex.getMessage();
                    return null;
                } catch (SecurityException | IllegalArgumentException ex) {
                    errorMsg = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    Integer assignmentId = get();
                    if (assignmentId != null && assignmentId > 0) {
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Assigned staff #" + userId + " to laboratory #" + labId + ".");
                        Object filter = cmbLaboratory.getSelectedItem();
                        if (filter instanceof LabComboItem item) {
                            loadAssignmentsByLab(item.labId);
                        } else {
                            setControlsEnabled(true);
                        }
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Assignment failed."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error assigning staff", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error assigning staff.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadLookupsAndAssignments();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void cmbLaboratoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbLaboratoryActionPerformed
        // TODO add your handling code here:
        if (loadingCombos || !initialized) {
            return;
        }
        Object sel = cmbLaboratory.getSelectedItem();
        if (sel instanceof LabComboItem item) {
            loadAssignmentsByLab(item.labId);
        }
    }//GEN-LAST:event_cmbLaboratoryActionPerformed

    private void confirmAndRemove(edu.najah.labmanagement.model.LabStaffAssignment selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        String username = usernamesById.getOrDefault(selected.getUserId(), "User #" + selected.getUserId());
        String labLabel = labLabelsById.getOrDefault(selected.getLabId(), "Lab #" + selected.getLabId());

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Remove staff \"" + username + "\" from \"" + labLabel + "\"?",
                "Confirm Removal",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        int userId = selected.getUserId();
        int labId = selected.getLabId();
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return assignmentService.removeStaffFromLab(userId, labId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error removing staff assignment", ex);
                    errorMsg = "Database error: " + ex.getMessage();
                    return null;
                } catch (SecurityException | IllegalArgumentException ex) {
                    errorMsg = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    Boolean ok = get();
                    if (Boolean.TRUE.equals(ok)) {
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Removed staff #" + userId + " from laboratory #" + labId + ".");
                        Object filter = cmbLaboratory.getSelectedItem();
                        if (filter instanceof LabComboItem item) {
                            loadAssignmentsByLab(item.labId);
                        } else {
                            setControlsEnabled(true);
                        }
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Removal failed."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error removing assignment", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error removing assignment.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private static javax.swing.JButton makeRowBtn(String text, java.awt.Color bg, java.awt.Color fg) {
        javax.swing.JButton b = new javax.swing.JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setMargin(new java.awt.Insets(2, 10, 2, 10));
        return b;
    }

    private class ActionButtonRenderer extends javax.swing.JPanel implements javax.swing.table.TableCellRenderer {
        private final javax.swing.JButton btnRemoveRow = makeRowBtn(
                "Remove", new java.awt.Color(185, 28, 28), java.awt.Color.WHITE);

        public ActionButtonRenderer() {
            setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 6, 4));
            setOpaque(true);
            add(btnRemoveRow);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
                javax.swing.JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    private class ActionButtonEditor extends javax.swing.AbstractCellEditor
            implements javax.swing.table.TableCellEditor {
        private final javax.swing.JPanel panel = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 6, 4));
        private int editingRow = -1;

        public ActionButtonEditor() {
            panel.setOpaque(true);
            javax.swing.JButton btnRemoveRow = makeRowBtn(
                    "Remove", new java.awt.Color(185, 28, 28), java.awt.Color.WHITE);

            btnRemoveRow.addActionListener(e -> {
                int r = editingRow;
                fireEditingStopped();
                if (r >= 0 && r < currentRows.size()) {
                    confirmAndRemove(currentRows.get(r));
                }
            });

            panel.add(btnRemoveRow);
        }

        @Override
        public java.awt.Component getTableCellEditorComponent(
                javax.swing.JTable table, Object value, boolean isSelected, int row, int column) {
            this.editingRow = row;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "REMOVE";
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<String> cmbLaboratory;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JTable tblAssignments;
    private javax.swing.JPanel topBarPanel;
    // End of variables declaration//GEN-END:variables
}
