/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class ItemsPanel extends javax.swing.JPanel {

    /**
     * Creates new form ItemsPanel
     */
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(ItemsPanel.class.getName());

    private final edu.najah.labmanagement.service.ItemService itemService =
            new edu.najah.labmanagement.service.ItemService();
    
    private final edu.najah.labmanagement.service.ReportService reportService =
        new edu.najah.labmanagement.service.ReportService();

    private javax.swing.table.DefaultTableModel tableModel;
    private final java.util.List<edu.najah.labmanagement.model.Item> currentRows =
            new java.util.ArrayList<>();
    private boolean initialized = false;
    
    public ItemsPanel() {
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
        loadItems(txtSearch.getText().trim());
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

        tblItems.setBackground(offWhite);
        tblItems.setForeground(midnightNavy);
        tblItems.setGridColor(borderCol);
        tblItems.setSelectionBackground(warmIvory);
        tblItems.setSelectionForeground(midnightNavy);
        tblItems.getTableHeader().setBackground(warmIvory);
        tblItems.getTableHeader().setForeground(midnightNavy);
    }

    private void setupTable() {
        boolean admin = isAdmin();
        String[] columns = admin
                ? new String[]{"Item ID", "Item Name", "Description", "Unit", "Actions"}
                : new String[]{"Item ID", "Item Name", "Description", "Unit"};

        tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return admin && column == 4;
            }
        };

        tblItems.setModel(tableModel);
        tblItems.setRowHeight(36);
        tblItems.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        tblItems.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tblItems.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblItems.getColumnModel().getColumn(0).setPreferredWidth(70);
        tblItems.getColumnModel().getColumn(0).setMaxWidth(85);

        tblItems.getColumnModel().getColumn(3).setPreferredWidth(90);
        tblItems.getColumnModel().getColumn(3).setMaxWidth(110);

        if (admin) {
            javax.swing.table.TableColumn actionCol = tblItems.getColumnModel().getColumn(4);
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
        tblItems.setEnabled(enabled);
    }

    private void loadItems(String keyword) {
        if (tblItems.isEditing()) {
            tblItems.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading catalog items...");

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.Item>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.Item> doInBackground() {
                try {
                    if (keyword == null || keyword.isBlank()) {
                        return itemService.getAllItems();
                    }
                    return itemService.searchItems(keyword.trim());
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading items", ex);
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
                    java.util.List<edu.najah.labmanagement.model.Item> list = get();
                    if (list != null) {
                        currentRows.clear();
                        currentRows.addAll(list);
                        tableModel.setRowCount(0);
                        boolean admin = isAdmin();
                        for (edu.najah.labmanagement.model.Item item : list) {
                            String desc = item.getDescription() != null ? item.getDescription() : "";
                            String unit = item.getUnit() != null ? item.getUnit() : "";
                            if (admin) {
                                tableModel.addRow(new Object[]{
                                    item.getItemId(), item.getName(), desc, unit, "ACTIONS"
                                });
                            } else {
                                tableModel.addRow(new Object[]{
                                    item.getItemId(), item.getName(), desc, unit
                                });
                            }
                        }
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (" + list.size() + " item(s))");
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load items."));
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading items", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading items.");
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
        tblItems = new javax.swing.JTable();
        statusPanel = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        btnGenerateReport = new javax.swing.JButton();

        setBackground(new java.awt.Color(233, 231, 225));
        setPreferredSize(new java.awt.Dimension(1030, 720));
        setLayout(new java.awt.BorderLayout());

        topBarPanel.setBackground(new java.awt.Color(233, 231, 225));
        topBarPanel.setPreferredSize(new java.awt.Dimension(1030, 105));
        topBarPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblSubtitle.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(52, 65, 85));
        lblSubtitle.setText("Manage laboratory item catalog used for table requirements");
        topBarPanel.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 14, 560, 22));

        btnAdd.setBackground(new java.awt.Color(214, 184, 121));
        btnAdd.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(17, 24, 39));
        btnAdd.setText("+ Add Item");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        topBarPanel.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(858, 10, 140, 36));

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

        tblItems.setBackground(new java.awt.Color(250, 249, 246));
        tblItems.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        tblItems.setForeground(new java.awt.Color(17, 24, 39));
        tblItems.setModel(new javax.swing.table.DefaultTableModel(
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
        tblItems.setGridColor(new java.awt.Color(214, 211, 201));
        tblItems.setRowHeight(36);
        tblItems.setSelectionBackground(new java.awt.Color(233, 231, 225));
        tblItems.setSelectionForeground(new java.awt.Color(17, 24, 39));
        scrollPane.setViewportView(tblItems);

        add(scrollPane, java.awt.BorderLayout.CENTER);

        statusPanel.setBackground(new java.awt.Color(233, 231, 225));
        statusPanel.setPreferredSize(new java.awt.Dimension(1030, 38));
        statusPanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblStatus.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Ready");
        statusPanel.add(lblStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 9, 810, 20));

        btnGenerateReport.setBackground(new java.awt.Color(52, 65, 85));
        btnGenerateReport.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        btnGenerateReport.setForeground(new java.awt.Color(250, 249, 246));
        btnGenerateReport.setText("Generate Report");
        btnGenerateReport.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnGenerateReport.addActionListener(this::btnGenerateReportActionPerformed);
        statusPanel.add(btnGenerateReport, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 4, 130, 30));

        add(statusPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
        if (!isAdmin()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Only ADMIN can add items.");
            return;
        }

        javax.swing.JTextField txtName = new javax.swing.JTextField(22);
        javax.swing.JTextField txtDescription = new javax.swing.JTextField(22);
        javax.swing.JTextField txtUnit = new javax.swing.JTextField(14);
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(3, 2, 8, 8));
        form.add(new javax.swing.JLabel("Item Name:"));
        form.add(txtName);
        form.add(new javax.swing.JLabel("Description:"));
        form.add(txtDescription);
        form.add(new javax.swing.JLabel("Unit:"));
        form.add(txtUnit);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Add Catalog Item",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String name = txtName.getText().trim();
        String description = txtDescription.getText().trim();
        String unit = txtUnit.getText().trim();
        if (name.isEmpty() || unit.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Item name and unit are required.");
            return;
        }

        setControlsEnabled(false);
        new javax.swing.SwingWorker<Integer, Void>() {
            private String errorMsg;

            @Override
            protected Integer doInBackground() {
                try {
                    return itemService.addItem(name, description, unit);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error adding item", ex);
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
                        lblStatus.setText("Status: Added item #" + id + ".");
                        loadItems(txtSearch.getText().trim());
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to add item."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error adding item", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error adding item.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void openEditDialog(edu.najah.labmanagement.model.Item selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        javax.swing.JTextField txtName = new javax.swing.JTextField(selected.getName(), 22);
        javax.swing.JTextField txtDescription = new javax.swing.JTextField(
                selected.getDescription() != null ? selected.getDescription() : "", 22);
        javax.swing.JTextField txtUnit = new javax.swing.JTextField(
                selected.getUnit() != null ? selected.getUnit() : "", 14);
        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(3, 2, 8, 8));
        form.add(new javax.swing.JLabel("Item Name:"));
        form.add(txtName);
        form.add(new javax.swing.JLabel("Description:"));
        form.add(txtDescription);
        form.add(new javax.swing.JLabel("Unit:"));
        form.add(txtUnit);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Edit Item #" + selected.getItemId(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String name = txtName.getText().trim();
        String description = txtDescription.getText().trim();
        String unit = txtUnit.getText().trim();
        if (name.isEmpty() || unit.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Item name and unit are required.");
            return;
        }

        int itemId = selected.getItemId();
        setControlsEnabled(false);
        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return itemService.updateItem(itemId, name, description, unit);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error updating item", ex);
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
                        lblStatus.setText("Status: Updated item #" + itemId + ".");
                        loadItems(txtSearch.getText().trim());
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Update did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error updating item", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error updating item.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // TODO add your handling code here:
        loadItems(txtSearch.getText().trim());
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        txtSearch.setText("");
        loadItems("");
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadItems(txtSearch.getText().trim());
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnGenerateReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerateReportActionPerformed
        // TODO add your handling code here:
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();

    fileChooser.setDialogTitle("Save Items Report");
    fileChooser.setSelectedFile(new java.io.File("ItemsReport.pdf"));
    fileChooser.setFileFilter(
            new javax.swing.filechooser.FileNameExtensionFilter(
                    "PDF Files (*.pdf)", "pdf"));

    int choice = fileChooser.showSaveDialog(this);

    if (choice != javax.swing.JFileChooser.APPROVE_OPTION) {
        return;
    }

    java.io.File selectedFile = fileChooser.getSelectedFile();
    String outputPath = selectedFile.getAbsolutePath();

    if (!outputPath.toLowerCase().endsWith(".pdf")) {
        outputPath += ".pdf";
        selectedFile = new java.io.File(outputPath);
    }

    if (selectedFile.exists()) {
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "This file already exists. Do you want to replace it?",
                "Confirm Overwrite",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);

        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
    }

    btnGenerateReport.setEnabled(false);
    lblStatus.setText("Status: Generating items report...");

    final String finalOutputPath = outputPath;

    new javax.swing.SwingWorker<Void, Void>() {

        @Override
        protected Void doInBackground() throws Exception {
            reportService.exportReportToPdf(
                    "ItemsReport.jrxml",
                    java.util.Collections.emptyMap(),
                    finalOutputPath);

            return null;
        }

        @Override
        protected void done() {
            btnGenerateReport.setEnabled(true);

            try {
                get();

                lblStatus.setForeground(new java.awt.Color(22, 101, 52));
                lblStatus.setText("Status: Items report generated successfully.");

                javax.swing.JOptionPane.showMessageDialog(
                        ItemsPanel.this,
                        "Items report generated successfully!\n\nSaved to:\n"
                                + finalOutputPath,
                        "Report Generated",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                logger.log(
                        java.util.logging.Level.SEVERE,
                        "Error generating items report",
                        cause);

                lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                lblStatus.setText("Status: Failed to generate items report.");

                javax.swing.JOptionPane.showMessageDialog(
                        ItemsPanel.this,
                        "Could not generate the items report:\n"
                                + cause.getMessage(),
                        "Report Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }.execute();
    }//GEN-LAST:event_btnGenerateReportActionPerformed

    private void confirmAndDelete(edu.najah.labmanagement.model.Item selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete item \"" + selected.getName()
                        + "\" (ID: " + selected.getItemId() + ")?",
                "Confirm Delete",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        int itemId = selected.getItemId();
        setControlsEnabled(false);
        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return itemService.deleteItem(itemId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error deleting item", ex);
                    errorMsg = "Cannot delete item (may be referenced by table requirements): " + ex.getMessage();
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
                        lblStatus.setText("Status: Deleted item #" + itemId + ".");
                        loadItems(txtSearch.getText().trim());
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Delete did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error deleting item", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error deleting item.");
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
    private javax.swing.JButton btnGenerateReport;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JTable tblItems;
    private javax.swing.JPanel topBarPanel;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
