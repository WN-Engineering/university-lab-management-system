/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class UsersPanel extends javax.swing.JPanel {

    /**
     * Creates new form UsersPanel
     */
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(UsersPanel.class.getName());

    private final edu.najah.labmanagement.service.AuthService authService =
            new edu.najah.labmanagement.service.AuthService();

    private javax.swing.table.DefaultTableModel tableModel;
    private final java.util.List<edu.najah.labmanagement.model.AppUser> currentRows =
            new java.util.ArrayList<>();
    private boolean initialized = false;
    
    public UsersPanel() {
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
        loadUsers(txtSearch.getText().trim());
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
        lblSearch.setForeground(midnightNavy);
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

        tblUsers.setBackground(offWhite);
        tblUsers.setForeground(midnightNavy);
        tblUsers.setGridColor(borderCol);
        tblUsers.setSelectionBackground(warmIvory);
        tblUsers.setSelectionForeground(midnightNavy);
        tblUsers.getTableHeader().setBackground(warmIvory);
        tblUsers.getTableHeader().setForeground(midnightNavy);
    }

    private void setupTable() {
        boolean admin = isAdmin();
        String[] columns = admin
                ? new String[]{"User ID", "Username", "Role", "Actions"}
                : new String[]{"User ID", "Username", "Role"};

        tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return admin && column == 3;
            }
        };

        tblUsers.setModel(tableModel);
        tblUsers.setRowHeight(36);
        tblUsers.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        tblUsers.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tblUsers.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblUsers.getColumnModel().getColumn(0).setPreferredWidth(80);
        tblUsers.getColumnModel().getColumn(0).setMaxWidth(95);

        tblUsers.getColumnModel().getColumn(2).setPreferredWidth(110);
        tblUsers.getColumnModel().getColumn(2).setMaxWidth(130);

        if (admin) {
            javax.swing.table.TableColumn actionCol = tblUsers.getColumnModel().getColumn(3);
            actionCol.setPreferredWidth(110);
            actionCol.setMaxWidth(130);
            actionCol.setCellRenderer(new ActionButtonRenderer());
            actionCol.setCellEditor(new ActionButtonEditor());
        }
    }

    private void applyRolePermissions() {
        btnAdd.setVisible(isAdmin());
    }

    private void setControlsEnabled(boolean enabled) {
        boolean admin = isAdmin();
        txtSearch.setEnabled(enabled && admin);
        btnSearch.setEnabled(enabled && admin);
        btnClear.setEnabled(enabled && admin);
        btnRefresh.setEnabled(enabled && admin);
        btnAdd.setEnabled(enabled && admin);
        tblUsers.setEnabled(enabled && admin);
    }

    private void loadUsers(String keyword) {
        if (tblUsers.isEditing()) {
            tblUsers.getCellEditor().stopCellEditing();
        }
        if (!isAdmin()) {
            currentRows.clear();
            tableModel.setRowCount(0);
            setControlsEnabled(false);
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Access denied. User management requires ADMIN role.");
            return;
        }

        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading users...");

        final String needle = (keyword == null) ? "" : keyword.trim().toLowerCase();

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.AppUser>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.AppUser> doInBackground() {
                try {
                    return authService.getAllUsers();
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading users", ex);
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
                    java.util.List<edu.najah.labmanagement.model.AppUser> all = get();
                    if (all != null) {
                        java.util.List<edu.najah.labmanagement.model.AppUser> filtered =
                                new java.util.ArrayList<>();
                        for (edu.najah.labmanagement.model.AppUser u : all) {
                            if (needle.isEmpty()
                                    || (u.getUsername() != null && u.getUsername().toLowerCase().contains(needle))
                                    || (u.getRole() != null && u.getRole().toLowerCase().contains(needle))) {
                                filtered.add(u);
                            }
                        }

                        currentRows.clear();
                        currentRows.addAll(filtered);
                        tableModel.setRowCount(0);
                        for (edu.najah.labmanagement.model.AppUser u : filtered) {
                            tableModel.addRow(new Object[]{
                                u.getUserId(), u.getUsername(), u.getRole(), "EDIT"
                            });
                        }
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (" + filtered.size() + " user(s))");
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load users."));
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading users", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading users.");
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
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        tblUsers = new javax.swing.JTable();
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
        lblSubtitle.setText("Manage system accounts and create staff users (ADMIN only)");
        topBarPanel.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 14, 580, 22));

        btnAdd.setBackground(new java.awt.Color(214, 184, 121));
        btnAdd.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(17, 24, 39));
        btnAdd.setText("+ Add Staff User");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        topBarPanel.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(822, 10, 176, 36));

        lblSearch.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblSearch.setForeground(new java.awt.Color(17, 24, 39));
        lblSearch.setText("Filter User:");
        topBarPanel.add(lblSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 63, 90, 24));

        txtSearch.setBackground(new java.awt.Color(250, 249, 246));
        txtSearch.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        txtSearch.setForeground(new java.awt.Color(17, 24, 39));
        topBarPanel.add(txtSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(125, 58, 565, 34));

        btnSearch.setBackground(new java.awt.Color(52, 65, 85));
        btnSearch.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(233, 231, 225));
        btnSearch.setText("Search");
        btnSearch.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSearch.addActionListener(this::btnSearchActionPerformed);
        topBarPanel.add(btnSearch, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 58, 94, 34));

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

        tblUsers.setBackground(new java.awt.Color(250, 249, 246));
        tblUsers.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        tblUsers.setForeground(new java.awt.Color(17, 24, 39));
        tblUsers.setModel(new javax.swing.table.DefaultTableModel(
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
        tblUsers.setGridColor(new java.awt.Color(214, 211, 201));
        tblUsers.setRowHeight(36);
        tblUsers.setSelectionBackground(new java.awt.Color(233, 231, 225));
        tblUsers.setSelectionForeground(new java.awt.Color(17, 24, 39));
        scrollPane.setViewportView(tblUsers);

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
            lblStatus.setText("Status: Only ADMIN can create staff users.");
            return;
        }

        javax.swing.JTextField txtUsername = new javax.swing.JTextField(20);
        javax.swing.JPasswordField txtPassword = new javax.swing.JPasswordField(20);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(2, 2, 8, 8));
        form.add(new javax.swing.JLabel("Staff Username:"));
        form.add(txtUsername);
        form.add(new javax.swing.JLabel("Password:"));
        form.add(txtPassword);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Create Staff User",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Username and password are required.");
            return;
        }

        setControlsEnabled(false);
        new javax.swing.SwingWorker<Integer, Void>() {
            private String errorMsg;

            @Override
            protected Integer doInBackground() {
                try {
                    return authService.createStaffUser(username, password);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error creating staff user", ex);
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
                        lblStatus.setText("Status: Created staff user #" + id + " (" + username + ").");
                        loadUsers(txtSearch.getText().trim());
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to create staff user."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error creating staff user", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error creating staff user.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // TODO add your handling code here:
        loadUsers(txtSearch.getText().trim());
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        txtSearch.setText("");
        loadUsers("");
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadUsers(txtSearch.getText().trim());
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void openEditUsernameDialog(edu.najah.labmanagement.model.AppUser selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        javax.swing.JTextField txtUsername = new javax.swing.JTextField(selected.getUsername(), 20);
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 8, 8));
        form.add(new javax.swing.JLabel("New Username:"));
        form.add(txtUsername);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Edit User #" + selected.getUserId(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String newUsername = txtUsername.getText().trim();
        if (newUsername.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Username cannot be empty.");
            return;
        }

        int userId = selected.getUserId();
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return authService.updateUsername(userId, newUsername);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error updating username", ex);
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
                        lblStatus.setText("Status: Updated username for user #" + userId + ".");
                        loadUsers(txtSearch.getText().trim());
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Update did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error updating username", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error updating username.");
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
        private final javax.swing.JButton btnEditRow = makeRowBtn(
                "Edit", new java.awt.Color(52, 65, 85), new java.awt.Color(233, 231, 225));

        public ActionButtonRenderer() {
            setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 6, 4));
            setOpaque(true);
            add(btnEditRow);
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
            javax.swing.JButton btnEditRow = makeRowBtn(
                    "Edit", new java.awt.Color(52, 65, 85), new java.awt.Color(233, 231, 225));

            btnEditRow.addActionListener(e -> {
                int r = editingRow;
                fireEditingStopped();
                if (r >= 0 && r < currentRows.size()) {
                    openEditUsernameDialog(currentRows.get(r));
                }
            });

            panel.add(btnEditRow);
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
            return "EDIT";
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSearch;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JTable tblUsers;
    private javax.swing.JPanel topBarPanel;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
