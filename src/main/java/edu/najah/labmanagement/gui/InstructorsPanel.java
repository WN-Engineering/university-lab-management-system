/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class InstructorsPanel extends javax.swing.JPanel {

    /**
     * Creates new form InstructorsPanel
     */
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(InstructorsPanel.class.getName());

    private final edu.najah.labmanagement.service.InstructorService instructorService =
            new edu.najah.labmanagement.service.InstructorService();

    private javax.swing.table.DefaultTableModel tableModel;
    private final java.util.List<edu.najah.labmanagement.model.Instructor> currentRows =
            new java.util.ArrayList<>();
    private boolean initialized = false;
    
    public InstructorsPanel() {
        initComponents();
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
        loadInstructors(txtSearch.getText().trim());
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
        lblStatus.setForeground(slateBlue);

        btnAdd.setBackground(champagne);
        btnAdd.setForeground(midnightNavy);
        btnAdd.setFocusPainted(false);

        btnSearch.setBackground(slateBlue);
        btnSearch.setForeground(warmIvory);
        btnSearch.setFocusPainted(false);

        btnClear.setBackground(offWhite);
        btnClear.setForeground(midnightNavy);
        btnClear.setFocusPainted(false);

        btnRefresh.setBackground(offWhite);
        btnRefresh.setForeground(midnightNavy);
        btnRefresh.setFocusPainted(false);

        txtSearch.setBackground(offWhite);
        txtSearch.setForeground(midnightNavy);
        txtSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(borderCol, 1),
                javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10)));

        scrollPane.setBackground(warmIvory);
        scrollPane.getViewport().setBackground(offWhite);
        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createEmptyBorder(0, 32, 0, 32),
                javax.swing.BorderFactory.createLineBorder(borderCol, 1)));

        tblInstructors.setBackground(offWhite);
        tblInstructors.setForeground(midnightNavy);
        tblInstructors.setGridColor(borderCol);
        tblInstructors.setSelectionBackground(warmIvory);
        tblInstructors.setSelectionForeground(midnightNavy);
        tblInstructors.getTableHeader().setBackground(warmIvory);
        tblInstructors.getTableHeader().setForeground(midnightNavy);
    }

    private void setupTable() {
        boolean admin = isAdmin();
        String[] columns = admin
                ? new String[]{"Instructor ID", "Instructor Name", "Actions"}
                : new String[]{"Instructor ID", "Instructor Name"};

        tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return admin && column == 2;
            }
        };

        tblInstructors.setModel(tableModel);
        tblInstructors.setRowHeight(36);
        tblInstructors.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        tblInstructors.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tblInstructors.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblInstructors.getColumnModel().getColumn(0).setPreferredWidth(100);
        tblInstructors.getColumnModel().getColumn(0).setMaxWidth(120);

        if (admin) {
            javax.swing.table.TableColumn actionCol = tblInstructors.getColumnModel().getColumn(2);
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
        txtSearch.setEnabled(enabled);
        btnSearch.setEnabled(enabled);
        btnClear.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
        btnAdd.setEnabled(enabled && isAdmin());
        tblInstructors.setEnabled(enabled);
    }

    private void loadInstructors(String keyword) {
        if (tblInstructors.isEditing()) {
            tblInstructors.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading instructors...");

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.Instructor>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.Instructor> doInBackground() {
                try {
                    if (keyword == null || keyword.isBlank()) {
                        return instructorService.getAllInstructors();
                    }
                    return instructorService.searchInstructors(keyword.trim());
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading instructors", ex);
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
                    java.util.List<edu.najah.labmanagement.model.Instructor> list = get();
                    if (list != null) {
                        currentRows.clear();
                        currentRows.addAll(list);
                        tableModel.setRowCount(0);
                        boolean admin = isAdmin();
                        for (edu.najah.labmanagement.model.Instructor inst : list) {
                            if (admin) {
                                tableModel.addRow(new Object[]{
                                    inst.getInstructorId(), inst.getName(), "ACTIONS"
                                });
                            } else {
                                tableModel.addRow(new Object[]{
                                    inst.getInstructorId(), inst.getName()
                                });
                            }
                        }
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (" + list.size() + " instructor(s))");
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load instructors."));
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading instructors", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading instructors.");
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
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        tblInstructors = new javax.swing.JTable();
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
        lblSubtitle.setText("Manage laboratory instructors for scheduling lab sessions");
        topBarPanel.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 14, 560, 22));

        btnAdd.setBackground(new java.awt.Color(214, 184, 121));
        btnAdd.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(17, 24, 39));
        btnAdd.setText("+ Add Instructor");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        topBarPanel.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 10, 168, 36));

        txtSearch.setBackground(new java.awt.Color(250, 249, 246));
        txtSearch.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        txtSearch.setForeground(new java.awt.Color(17, 24, 39));
        topBarPanel.add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 58, 660, 34));

        btnSearch.setBackground(new java.awt.Color(52, 65, 85));
        btnSearch.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(233, 231, 225));
        btnSearch.setText("Search");
        btnSearch.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSearch.addActionListener(this::btnSearchActionPerformed);
        topBarPanel.add(btnSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(702, 58, 92, 34));

        btnClear.setBackground(new java.awt.Color(52, 65, 85));
        btnClear.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnClear.setForeground(new java.awt.Color(233, 231, 225));
        btnClear.setText("Clear");
        btnClear.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClear.addActionListener(this::btnClearActionPerformed);
        topBarPanel.add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(802, 58, 92, 34));

        btnRefresh.setBackground(new java.awt.Color(250, 249, 246));
        btnRefresh.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(17, 24, 39));
        btnRefresh.setText("Refresh");
        btnRefresh.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);
        topBarPanel.add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(902, 58, 96, 34));

        add(topBarPanel, java.awt.BorderLayout.NORTH);

        scrollPane.setBackground(new java.awt.Color(250, 249, 246));

        tblInstructors.setBackground(new java.awt.Color(250, 249, 246));
        tblInstructors.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        tblInstructors.setForeground(new java.awt.Color(17, 24, 39));
        tblInstructors.setModel(new javax.swing.table.DefaultTableModel(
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
        tblInstructors.setGridColor(new java.awt.Color(214, 211, 201));
        tblInstructors.setRowHeight(36);
        tblInstructors.setSelectionBackground(new java.awt.Color(233, 231, 225));
        tblInstructors.setSelectionForeground(new java.awt.Color(17, 24, 39));
        scrollPane.setViewportView(tblInstructors);

        add(scrollPane, java.awt.BorderLayout.CENTER);

        statusPanel.setBackground(new java.awt.Color(233, 231, 225));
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
            lblStatus.setText("Status: Only ADMIN can add instructors.");
            return;
        }

        javax.swing.JTextField txtName = new javax.swing.JTextField(22);
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 8, 8));
        form.add(new javax.swing.JLabel("Instructor Name:"));
        form.add(txtName);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Add Instructor",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Instructor name is required.");
            return;
        }

        setControlsEnabled(false);
        new javax.swing.SwingWorker<Integer, Void>() {
            private String errorMsg;

            @Override
            protected Integer doInBackground() {
                try {
                    return instructorService.addInstructor(name);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error adding instructor", ex);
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
                    Integer id = get();
                    if (id != null) {
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Added instructor #" + id + ".");
                        loadInstructors(txtSearch.getText().trim());
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to add instructor."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error adding instructor", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error adding instructor.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // TODO add your handling code here:
        loadInstructors(txtSearch.getText().trim());
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        txtSearch.setText("");
        loadInstructors("");
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadInstructors(txtSearch.getText().trim());
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void openEditDialog(edu.najah.labmanagement.model.Instructor selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        javax.swing.JTextField txtName = new javax.swing.JTextField(selected.getName(), 22);
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 8, 8));
        form.add(new javax.swing.JLabel("Instructor Name:"));
        form.add(txtName);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Edit Instructor #" + selected.getInstructorId(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Instructor name is required.");
            return;
        }

        int instructorId = selected.getInstructorId();
        setControlsEnabled(false);
        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return instructorService.updateInstructor(instructorId, name);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error updating instructor", ex);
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
                        lblStatus.setText("Status: Updated instructor #" + instructorId + ".");
                        loadInstructors(txtSearch.getText().trim());
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Update did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error updating instructor", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error updating instructor.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void confirmAndDelete(edu.najah.labmanagement.model.Instructor selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete instructor \"" + selected.getName()
                        + "\" (ID: " + selected.getInstructorId() + ")?",
                "Confirm Delete",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        int instructorId = selected.getInstructorId();
        setControlsEnabled(false);
        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return instructorService.deleteInstructor(instructorId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error deleting instructor", ex);
                    errorMsg = "Cannot delete instructor (may have scheduled lab sessions): " + ex.getMessage();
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
                        lblStatus.setText("Status: Deleted instructor #" + instructorId + ".");
                        loadInstructors(txtSearch.getText().trim());
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Delete did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error deleting instructor", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error deleting instructor.");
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
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JTable tblInstructors;
    private javax.swing.JPanel topBarPanel;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
