/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class LabTablesPanel extends javax.swing.JPanel {

    /**
     * Creates new form LabTablesPanel
     */
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(LabTablesPanel.class.getName());

    private final edu.najah.labmanagement.service.LabTableService labTableService =
            new edu.najah.labmanagement.service.LabTableService();
    private final edu.najah.labmanagement.service.LaboratoryService laboratoryService =
            new edu.najah.labmanagement.service.LaboratoryService();

    private javax.swing.table.DefaultTableModel tableModel;
    private final java.util.List<edu.najah.labmanagement.model.LabTable> currentRows =
            new java.util.ArrayList<>();
    private final java.util.Map<Integer, String> labNamesById = new java.util.HashMap<>();
    private final java.util.List<edu.najah.labmanagement.model.Laboratory> accessibleLabs =
            new java.util.ArrayList<>();

    private boolean initialized = false;
    private boolean loadingCombos = false;
    
    public LabTablesPanel() {
        initComponents();
    }

    private static class LabComboItem {
        final Integer labId; // null = All Accessible Laboratories
        final String label;

        LabComboItem(Integer labId, String label) {
            this.labId = labId;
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
        loadLabsAndTables();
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

        tblLabTables.setBackground(offWhite);
        tblLabTables.setForeground(midnightNavy);
        tblLabTables.setGridColor(borderCol);
        tblLabTables.setSelectionBackground(warmIvory);
        tblLabTables.setSelectionForeground(midnightNavy);
        tblLabTables.getTableHeader().setBackground(warmIvory);
        tblLabTables.getTableHeader().setForeground(midnightNavy);
    }

    private void setupTable() {
        boolean admin = isAdmin();
        String[] columns = admin
                ? new String[]{"Table ID", "Table Number", "Laboratory", "Actions"}
                : new String[]{"Table ID", "Table Number", "Laboratory"};

        tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return admin && column == 3;
            }
        };

        tblLabTables.setModel(tableModel);
        tblLabTables.setRowHeight(36);
        tblLabTables.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        tblLabTables.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tblLabTables.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblLabTables.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblLabTables.getColumnModel().getColumn(0).setMaxWidth(95);

        if (admin) {
            javax.swing.table.TableColumn actionCol = tblLabTables.getColumnModel().getColumn(3);
            actionCol.setPreferredWidth(160);
            actionCol.setMaxWidth(180);
            actionCol.setCellRenderer(new ActionButtonsRenderer());
            actionCol.setCellEditor(new ActionButtonsEditor());
        }
    }

    private void applyRolePermissions() {
        btnAdd.setVisible(isAdmin());
    }

    private void setControlsEnabled(boolean enabled) {
        cmbLaboratory.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
        btnAdd.setEnabled(enabled && isAdmin());
        tblLabTables.setEnabled(enabled);
    }

    @SuppressWarnings("unchecked")
    private void loadLabsAndTables() {
        if (tblLabTables.isEditing()) {
            tblLabTables.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading laboratories and tables...");

        Integer previouslySelectedLabId = null;
        Object sel = cmbLaboratory.getSelectedItem();
        if (sel instanceof LabComboItem item) {
            previouslySelectedLabId = item.labId;
        }
        final Integer targetLabId = previouslySelectedLabId;

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.Laboratory>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.Laboratory> doInBackground() {
                try {
                    return laboratoryService.getAllLaboratories();
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading laboratories for tables", ex);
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
                    java.util.List<edu.najah.labmanagement.model.Laboratory> labs = get();
                    if (labs == null) {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load laboratories."));
                        setControlsEnabled(true);
                        return;
                    }

                    accessibleLabs.clear();
                    accessibleLabs.addAll(labs);
                    labNamesById.clear();
                    for (edu.najah.labmanagement.model.Laboratory lab : labs) {
                        labNamesById.put(lab.getLabId(), lab.getName() + " (" + lab.getRoomNumber() + ")");
                    }

                    loadingCombos = true;
                    javax.swing.DefaultComboBoxModel model = new javax.swing.DefaultComboBoxModel();
                    model.addElement(new LabComboItem(null, "All Accessible Laboratories"));
                    int selectIndex = 0;
                    for (int i = 0; i < labs.size(); i++) {
                        edu.najah.labmanagement.model.Laboratory lab = labs.get(i);
                        model.addElement(new LabComboItem(
                                lab.getLabId(), lab.getName() + " — " + lab.getRoomNumber()));
                        if (targetLabId != null && targetLabId == lab.getLabId()) {
                            selectIndex = i + 1;
                        }
                    }
                    cmbLaboratory.setModel(model);
                    cmbLaboratory.setSelectedIndex(selectIndex);
                    loadingCombos = false;

                    LabComboItem currentItem = (LabComboItem) cmbLaboratory.getSelectedItem();
                    loadTables(currentItem != null ? currentItem.labId : null);
                } catch (Exception ex) {
                    loadingCombos = false;
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading labs", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading laboratories.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void loadTables(Integer labId) {
        if (tblLabTables.isEditing()) {
            tblLabTables.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading lab tables...");

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.LabTable>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.LabTable> doInBackground() {
                try {
                    if (labId == null) {
                        return labTableService.getAllLabTables();
                    }
                    return labTableService.getLabTablesByLabId(labId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading lab tables", ex);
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
                    java.util.List<edu.najah.labmanagement.model.LabTable> list = get();
                    if (list != null) {
                        currentRows.clear();
                        currentRows.addAll(list);
                        tableModel.setRowCount(0);
                        boolean admin = isAdmin();
                        for (edu.najah.labmanagement.model.LabTable t : list) {
                            String labLabel = labNamesById.getOrDefault(
                                    t.getLabId(), "Lab #" + t.getLabId());
                            if (admin) {
                                tableModel.addRow(new Object[]{
                                    t.getTableId(), t.getTableNumber(), labLabel, "ACTIONS"
                                });
                            } else {
                                tableModel.addRow(new Object[]{
                                    t.getTableId(), t.getTableNumber(), labLabel
                                });
                            }
                        }
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (" + list.size() + " table(s))");
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load lab tables."));
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading lab tables", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading lab tables.");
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
        tblLabTables = new javax.swing.JTable();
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
        lblSubtitle.setText("Manage laboratory tables and filter by accessible laboratory");
        topBarPanel.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 14, 540, 22));

        btnAdd.setBackground(new java.awt.Color(214, 184, 121));
        btnAdd.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(17, 24, 39));
        btnAdd.setText("+ Add Table");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        topBarPanel.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(848, 10, 150, 36));

        lblFilter.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblFilter.setForeground(new java.awt.Color(17, 24, 39));
        lblFilter.setText("Laboratory:");
        topBarPanel.add(lblFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 63, 85, 24));

        cmbLaboratory.setBackground(new java.awt.Color(250, 249, 246));
        cmbLaboratory.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        cmbLaboratory.setForeground(new java.awt.Color(17, 24, 39));
        cmbLaboratory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbLaboratory.addActionListener(this::cmbLaboratoryActionPerformed);
        topBarPanel.add(cmbLaboratory, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 58, 440, 34));

        btnRefresh.setBackground(new java.awt.Color(250, 249, 246));
        btnRefresh.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(17, 24, 39));
        btnRefresh.setText("Refresh");
        btnRefresh.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);
        topBarPanel.add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(902, 58, 96, 34));

        add(topBarPanel, java.awt.BorderLayout.NORTH);

        scrollPane.setBackground(new java.awt.Color(250, 249, 246));

        tblLabTables.setBackground(new java.awt.Color(250, 249, 246));
        tblLabTables.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        tblLabTables.setForeground(new java.awt.Color(17, 24, 39));
        tblLabTables.setModel(new javax.swing.table.DefaultTableModel(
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
        tblLabTables.setGridColor(new java.awt.Color(214, 211, 201));
        tblLabTables.setRowHeight(36);
        tblLabTables.setSelectionBackground(new java.awt.Color(233, 231, 225));
        tblLabTables.setSelectionForeground(new java.awt.Color(17, 24, 39));
        scrollPane.setViewportView(tblLabTables);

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
            lblStatus.setText("Status: Only ADMIN can add lab tables.");
            return;
        }
        if (accessibleLabs.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Create a laboratory first before adding tables.");
            return;
        }

        javax.swing.JComboBox<LabComboItem> cmbLabSelect = new javax.swing.JComboBox<>();
        Object currentFilter = cmbLaboratory.getSelectedItem();
        Integer preselectedLabId = (currentFilter instanceof LabComboItem item) ? item.labId : null;
        int preselectIdx = 0;

        for (int i = 0; i < accessibleLabs.size(); i++) {
            edu.najah.labmanagement.model.Laboratory lab = accessibleLabs.get(i);
            cmbLabSelect.addItem(new LabComboItem(lab.getLabId(), lab.getName() + " (" + lab.getRoomNumber() + ")"));
            if (preselectedLabId != null && preselectedLabId == lab.getLabId()) {
                preselectIdx = i;
            }
        }
        cmbLabSelect.setSelectedIndex(preselectIdx);

        javax.swing.JTextField txtTableNumber = new javax.swing.JTextField(16);
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(2, 2, 8, 8));
        form.add(new javax.swing.JLabel("Laboratory:"));
        form.add(cmbLabSelect);
        form.add(new javax.swing.JLabel("Table Number:"));
        form.add(txtTableNumber);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Add Lab Table",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        LabComboItem chosenLab = (LabComboItem) cmbLabSelect.getSelectedItem();
        String tableNumber = txtTableNumber.getText().trim();
        if (chosenLab == null || chosenLab.labId == null || tableNumber.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Laboratory and table number are required.");
            return;
        }

        int labId = chosenLab.labId;
        setControlsEnabled(false);
        new javax.swing.SwingWorker<Integer, Void>() {
            private String errorMsg;

            @Override
            protected Integer doInBackground() {
                try {
                    return labTableService.addLabTable(tableNumber, labId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error adding lab table", ex);
                    errorMsg = "Database error (check duplicate table number in this lab): " + ex.getMessage();
                    return null;
                } catch (SecurityException | IllegalArgumentException ex) {
                    errorMsg = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    Integer id = get();
                    if (id != null) {
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Added lab table #" + id + ".");
                        Object filter = cmbLaboratory.getSelectedItem();
                        loadTables((filter instanceof LabComboItem item) ? item.labId : null);
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to add lab table."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error adding lab table", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error adding lab table.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadLabsAndTables();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void cmbLaboratoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbLaboratoryActionPerformed
        // TODO add your handling code here:
        if (loadingCombos || !initialized) {
            return;
        }
        Object sel = cmbLaboratory.getSelectedItem();
        Integer labId = (sel instanceof LabComboItem item) ? item.labId : null;
        loadTables(labId);
    }//GEN-LAST:event_cmbLaboratoryActionPerformed

    private void openEditDialog(edu.najah.labmanagement.model.LabTable selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        String labLabel = labNamesById.getOrDefault(selected.getLabId(), "Lab #" + selected.getLabId());
        javax.swing.JLabel lblFixedLab = new javax.swing.JLabel(labLabel + " (cannot be changed)");
        javax.swing.JTextField txtTableNumber = new javax.swing.JTextField(selected.getTableNumber(), 16);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(2, 2, 8, 8));
        form.add(new javax.swing.JLabel("Laboratory:"));
        form.add(lblFixedLab);
        form.add(new javax.swing.JLabel("Table Number:"));
        form.add(txtTableNumber);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Edit Lab Table #" + selected.getTableId(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String newNumber = txtTableNumber.getText().trim();
        if (newNumber.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Table number is required.");
            return;
        }

        int tableId = selected.getTableId();
        setControlsEnabled(false);
        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return labTableService.updateLabTable(tableId, newNumber);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error updating lab table", ex);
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
                    Boolean updated = get();
                    if (Boolean.TRUE.equals(updated)) {
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Updated lab table #" + tableId + ".");
                        Object filter = cmbLaboratory.getSelectedItem();
                        loadTables((filter instanceof LabComboItem item) ? item.labId : null);
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Update did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error updating lab table", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error updating lab table.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void confirmAndDelete(edu.najah.labmanagement.model.LabTable selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete table \"" + selected.getTableNumber()
                        + "\" (ID: " + selected.getTableId() + ")?",
                "Confirm Delete",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        int tableId = selected.getTableId();
        setControlsEnabled(false);
        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return labTableService.deleteLabTable(tableId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error deleting lab table", ex);
                    errorMsg = "Cannot delete table (may be referenced by maintenance issues): " + ex.getMessage();
                    return null;
                } catch (SecurityException | IllegalArgumentException ex) {
                    errorMsg = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                try {
                    Boolean deleted = get();
                    if (Boolean.TRUE.equals(deleted)) {
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Deleted lab table #" + tableId + ".");
                        Object filter = cmbLaboratory.getSelectedItem();
                        loadTables((filter instanceof LabComboItem item) ? item.labId : null);
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Delete did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error deleting lab table", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error deleting lab table.");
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
        b.setMargin(new java.awt.Insets(2, 8, 2, 8));
        return b;
    }

    private class ActionButtonsRenderer extends javax.swing.JPanel implements javax.swing.table.TableCellRenderer {
        private final javax.swing.JButton btnEditRow = makeRowBtn(
                "Edit", new java.awt.Color(52, 65, 85), new java.awt.Color(233, 231, 225));
        private final javax.swing.JButton btnDeleteRow = makeRowBtn(
                "Delete", new java.awt.Color(185, 28, 28), java.awt.Color.WHITE);

        public ActionButtonsRenderer() {
            setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 6, 4));
            setOpaque(true);
            add(btnEditRow);
            add(btnDeleteRow);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
                javax.swing.JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    private class ActionButtonsEditor extends javax.swing.AbstractCellEditor
            implements javax.swing.table.TableCellEditor {
        private final javax.swing.JPanel panel = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 6, 4));
        private int editingRow = -1;

        public ActionButtonsEditor() {
            panel.setOpaque(true);
            javax.swing.JButton btnEditRow = makeRowBtn(
                    "Edit", new java.awt.Color(52, 65, 85), new java.awt.Color(233, 231, 225));
            javax.swing.JButton btnDeleteRow = makeRowBtn(
                    "Delete", new java.awt.Color(185, 28, 28), java.awt.Color.WHITE);

            btnEditRow.addActionListener(e -> {
                int r = editingRow;
                fireEditingStopped();
                if (r >= 0 && r < currentRows.size()) {
                    openEditDialog(currentRows.get(r));
                }
            });

            btnDeleteRow.addActionListener(e -> {
                int r = editingRow;
                fireEditingStopped();
                if (r >= 0 && r < currentRows.size()) {
                    confirmAndDelete(currentRows.get(r));
                }
            });

            panel.add(btnEditRow);
            panel.add(btnDeleteRow);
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
            return "ACTIONS";
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<Object> cmbLaboratory;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JTable tblLabTables;
    private javax.swing.JPanel topBarPanel;
    // End of variables declaration//GEN-END:variables
}
