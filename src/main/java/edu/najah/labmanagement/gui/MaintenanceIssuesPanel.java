/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class MaintenanceIssuesPanel extends javax.swing.JPanel {

    /**
     * Creates new form MaintenanceIssuesPanel
     */
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(MaintenanceIssuesPanel.class.getName());

    private final edu.najah.labmanagement.service.MaintenanceIssueService issueService =
            new edu.najah.labmanagement.service.MaintenanceIssueService();
    
    private final edu.najah.labmanagement.service.ReportService reportService =
        new edu.najah.labmanagement.service.ReportService();
    
    private final edu.najah.labmanagement.service.LabTableService labTableService =
            new edu.najah.labmanagement.service.LabTableService();
    private final edu.najah.labmanagement.service.LaboratoryService laboratoryService =
            new edu.najah.labmanagement.service.LaboratoryService();
    private final edu.najah.labmanagement.service.ItemService itemService =
            new edu.najah.labmanagement.service.ItemService();
    
    private javax.swing.table.DefaultTableModel tableModel;
    private final java.util.List<edu.najah.labmanagement.model.MaintenanceIssue> currentRows =
            new java.util.ArrayList<>();
    private final java.util.List<edu.najah.labmanagement.model.LabTable> accessibleTables =
            new java.util.ArrayList<>();
    private final java.util.List<edu.najah.labmanagement.model.Item> catalogItems =
            new java.util.ArrayList<>();
    private final java.util.Map<Integer, String> tableLabelsById = new java.util.HashMap<>();
    private final java.util.Map<Integer, String> itemNamesById = new java.util.HashMap<>();

    private boolean initialized = false;
    private boolean loadingCombos = false;
    
    public MaintenanceIssuesPanel() {
        initComponents();
    }

    private static class TableComboItem {
        final Integer tableId; // null = All Accessible Tables
        final String label;

        TableComboItem(Integer tableId, String label) {
            this.tableId = tableId;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class ItemComboItem {
        final Integer itemId; // null = General Table Issue (No specific item)
        final String label;

        ItemComboItem(Integer itemId, String label) {
            this.itemId = itemId;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public void refreshData() {
        if (!initialized) {
            setupTable();
            applyPanelStyle();
            initialized = true;
        }
        loadLookupsAndIssues();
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
        lblTableFilter.setForeground(midnightNavy);
        lblStatus.setForeground(slateBlue);

        chkUnresolvedOnly.setBackground(warmIvory);
        chkUnresolvedOnly.setForeground(midnightNavy);
        chkUnresolvedOnly.setFocusPainted(false);

        btnAdd.setBackground(champagne);
        btnAdd.setForeground(midnightNavy);
        btnAdd.setFocusPainted(false);

        btnRefresh.setBackground(offWhite);
        btnRefresh.setForeground(midnightNavy);
        btnRefresh.setFocusPainted(false);

        cmbLabTable.setBackground(offWhite);
        cmbLabTable.setForeground(midnightNavy);

        scrollPane.setBackground(warmIvory);
        scrollPane.getViewport().setBackground(offWhite);
        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createEmptyBorder(0, 32, 0, 32),
                javax.swing.BorderFactory.createLineBorder(borderCol, 1)));

        tblIssues.setBackground(offWhite);
        tblIssues.setForeground(midnightNavy);
        tblIssues.setGridColor(borderCol);
        tblIssues.setSelectionBackground(warmIvory);
        tblIssues.setSelectionForeground(midnightNavy);
        tblIssues.getTableHeader().setBackground(warmIvory);
        tblIssues.getTableHeader().setForeground(midnightNavy);
    }

    private void setupTable() {
        String[] columns = new String[]{"Issue ID", "Lab Table", "Item", "Description", "Status", "Actions"};

        tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                if (column != 5 || row < 0 || row >= currentRows.size()) {
                    return false;
                }
                return hasAnyRowAction(currentRows.get(row));
            }
        };

        tblIssues.setModel(tableModel);
        tblIssues.setRowHeight(36);
        tblIssues.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        tblIssues.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tblIssues.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblIssues.getColumnModel().getColumn(0).setPreferredWidth(65);
        tblIssues.getColumnModel().getColumn(0).setMaxWidth(80);

        tblIssues.getColumnModel().getColumn(4).setPreferredWidth(95);
        tblIssues.getColumnModel().getColumn(4).setMaxWidth(110);

        javax.swing.table.TableColumn actionCol = tblIssues.getColumnModel().getColumn(5);
        actionCol.setPreferredWidth(165);
        actionCol.setMaxWidth(185);
        actionCol.setCellRenderer(new ActionButtonsRenderer());
        actionCol.setCellEditor(new ActionButtonsEditor());
    }

    private void setControlsEnabled(boolean enabled) {
        cmbLabTable.setEnabled(enabled);
        chkUnresolvedOnly.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
        btnAdd.setEnabled(enabled);
        tblIssues.setEnabled(enabled);
    }

    private static class LookupBundle {
        final java.util.List<edu.najah.labmanagement.model.Laboratory> labs;
        final java.util.List<edu.najah.labmanagement.model.LabTable> tables;
        final java.util.List<edu.najah.labmanagement.model.Item> items;

        LookupBundle(java.util.List<edu.najah.labmanagement.model.Laboratory> labs,
                     java.util.List<edu.najah.labmanagement.model.LabTable> tables,
                     java.util.List<edu.najah.labmanagement.model.Item> items) {
            this.labs = labs;
            this.tables = tables;
            this.items = items;
        }
    }

    @SuppressWarnings("unchecked")
    private void loadLookupsAndIssues() {
        if (tblIssues.isEditing()) {
            tblIssues.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading tables, items, and maintenance issues...");

        Integer prevTableId = null;
        Object sel = cmbLabTable.getSelectedItem();
        if (sel instanceof TableComboItem item) {
            prevTableId = item.tableId;
        }
        final Integer targetTableId = prevTableId;

        new javax.swing.SwingWorker<LookupBundle, Void>() {
            private String errorMsg;

            @Override
            protected LookupBundle doInBackground() {
                try {
                    java.util.List<edu.najah.labmanagement.model.Laboratory> labs =
                            laboratoryService.getAllLaboratories();
                    java.util.List<edu.najah.labmanagement.model.LabTable> tables =
                            labTableService.getAllLabTables();
                    java.util.List<edu.najah.labmanagement.model.Item> items =
                            itemService.getAllItems();
                    return new LookupBundle(labs, tables, items);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading maintenance lookups", ex);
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

                    java.util.Map<Integer, String> labNames = new java.util.HashMap<>();
                    for (edu.najah.labmanagement.model.Laboratory lab : bundle.labs) {
                        labNames.put(lab.getLabId(), lab.getName() + " (" + lab.getRoomNumber() + ")");
                    }

                    accessibleTables.clear();
                    accessibleTables.addAll(bundle.tables);
                    tableLabelsById.clear();

                    loadingCombos = true;
                    javax.swing.DefaultComboBoxModel model = new javax.swing.DefaultComboBoxModel();
                    model.addElement(new TableComboItem(null, "All Accessible Lab Tables"));
                    int selectIndex = 0;

                    for (int i = 0; i < bundle.tables.size(); i++) {
                        edu.najah.labmanagement.model.LabTable t = bundle.tables.get(i);
                        String labLabel = labNames.getOrDefault(t.getLabId(), "Lab #" + t.getLabId());
                        String label = "Table " + t.getTableNumber() + " — " + labLabel;
                        tableLabelsById.put(t.getTableId(), label);
                        model.addElement(new TableComboItem(t.getTableId(), label));
                        if (targetTableId != null && targetTableId == t.getTableId()) {
                            selectIndex = i + 1;
                        }
                    }
                    cmbLabTable.setModel(model);
                    cmbLabTable.setSelectedIndex(selectIndex);
                    loadingCombos = false;

                    catalogItems.clear();
                    catalogItems.addAll(bundle.items);
                    itemNamesById.clear();
                    for (edu.najah.labmanagement.model.Item it : bundle.items) {
                        itemNamesById.put(it.getItemId(), it.getName());
                    }

                    loadIssues();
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

    private void loadIssues() {
        if (tblIssues.isEditing()) {
            tblIssues.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading maintenance issues...");

        Object sel = cmbLabTable.getSelectedItem();
        final Integer tableId = (sel instanceof TableComboItem item) ? item.tableId : null;
        final boolean unresolvedOnly = chkUnresolvedOnly.isSelected();

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.MaintenanceIssue>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.MaintenanceIssue> doInBackground() {
                try {
                    java.util.List<edu.najah.labmanagement.model.MaintenanceIssue> base;
                    if (tableId != null) {
                        base = issueService.getMaintenanceIssuesByTableId(tableId);
                    } else if (unresolvedOnly) {
                        base = issueService.getUnresolvedMaintenanceIssues();
                    } else {
                        base = issueService.getAllMaintenanceIssues();
                    }

                    if (tableId != null && unresolvedOnly && base != null) {
                        java.util.List<edu.najah.labmanagement.model.MaintenanceIssue> filtered =
                                new java.util.ArrayList<>();
                        for (edu.najah.labmanagement.model.MaintenanceIssue issue : base) {
                            if (!issue.isResolved()) {
                                filtered.add(issue);
                            }
                        }
                        return filtered;
                    }
                    return base;
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading maintenance issues", ex);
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
                    java.util.List<edu.najah.labmanagement.model.MaintenanceIssue> list = get();
                    if (list != null) {
                        currentRows.clear();
                        currentRows.addAll(list);
                        tableModel.setRowCount(0);
                        for (edu.najah.labmanagement.model.MaintenanceIssue issue : list) {
                            String tLabel = tableLabelsById.getOrDefault(
                                    issue.getTableId(), "Table #" + issue.getTableId());
                            Integer itemId = issue.getItemId();
                            String iLabel = (itemId == null)
                                    ? "General Table"
                                    : itemNamesById.getOrDefault(itemId, "Item #" + itemId);
                            String statusText = issue.isResolved() ? "Resolved" : "Open";

                            tableModel.addRow(new Object[]{
                                issue.getIssueId(), tLabel, iLabel,
                                issue.getDescription(), statusText, "ACTIONS"
                            });
                        }
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (" + list.size() + " issue(s))");
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load issues."));
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading issues", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading issues.");
                } finally {
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }
    
    private edu.najah.labmanagement.model.AppUser getCurrentUser() {
        return edu.najah.labmanagement.util.SessionManager.getCurrentUser();
    }
    
    private boolean isAdmin() {
        edu.najah.labmanagement.model.AppUser user = getCurrentUser();
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    private boolean canEditIssue(edu.najah.labmanagement.model.MaintenanceIssue issue) {
        if (issue == null) {
            return false;
        }
        edu.najah.labmanagement.model.AppUser user = getCurrentUser();
        if (user == null) {
            return false;
        }
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return true;
        }
        return "STAFF".equalsIgnoreCase(user.getRole())
                && java.util.Objects.equals(
                        issue.getReportedByUserId(),
                        user.getUserId());
    }

    private boolean canToggleIssueStatus(edu.najah.labmanagement.model.MaintenanceIssue issue) {
        return issue != null && isAdmin();
    }

    private boolean hasAnyRowAction(edu.najah.labmanagement.model.MaintenanceIssue issue) {
        return canEditIssue(issue) || canToggleIssueStatus(issue);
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
        lblTableFilter = new javax.swing.JLabel();
        cmbLabTable = new javax.swing.JComboBox<>();
        chkUnresolvedOnly = new javax.swing.JCheckBox();
        btnRefresh = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        tblIssues = new javax.swing.JTable();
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
        lblSubtitle.setText("Report and track laboratory table and equipment maintenance issues");
        topBarPanel.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 14, 580, 22));

        btnAdd.setBackground(new java.awt.Color(214, 184, 121));
        btnAdd.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(14, 24, 255));
        btnAdd.setText("+ Report Issue");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        topBarPanel.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(836, 10, 162, 36));

        lblTableFilter.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblTableFilter.setForeground(new java.awt.Color(17, 24, 39));
        lblTableFilter.setText("Lab Table:");
        topBarPanel.add(lblTableFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 63, 80, 24));

        cmbLabTable.setBackground(new java.awt.Color(250, 249, 246));
        cmbLabTable.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        cmbLabTable.setForeground(new java.awt.Color(17, 24, 39));
        cmbLabTable.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbLabTable.addActionListener(this::cmbLabTableActionPerformed);
        topBarPanel.add(cmbLabTable, new org.netbeans.lib.awtextra.AbsoluteConstraints(115, 58, 390, 34));

        chkUnresolvedOnly.setBackground(new java.awt.Color(233, 231, 225));
        chkUnresolvedOnly.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        chkUnresolvedOnly.setForeground(new java.awt.Color(17, 24, 39));
        chkUnresolvedOnly.setText("Unresolved Only");
        chkUnresolvedOnly.addActionListener(this::chkUnresolvedOnlyActionPerformed);
        topBarPanel.add(chkUnresolvedOnly, new org.netbeans.lib.awtextra.AbsoluteConstraints(525, 63, 145, 24));

        btnRefresh.setBackground(new java.awt.Color(250, 249, 246));
        btnRefresh.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(17, 24, 39));
        btnRefresh.setText("Refresh");
        btnRefresh.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);
        topBarPanel.add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(902, 58, 96, 34));

        add(topBarPanel, java.awt.BorderLayout.NORTH);

        scrollPane.setBackground(new java.awt.Color(250, 249, 246));

        tblIssues.setBackground(new java.awt.Color(250, 249, 246));
        tblIssues.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        tblIssues.setForeground(new java.awt.Color(17, 24, 39));
        tblIssues.setModel(new javax.swing.table.DefaultTableModel(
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
        tblIssues.setGridColor(new java.awt.Color(214, 211, 201));
        tblIssues.setRowHeight(36);
        tblIssues.setSelectionBackground(new java.awt.Color(233, 231, 225));
        tblIssues.setSelectionForeground(new java.awt.Color(17, 24, 39));
        scrollPane.setViewportView(tblIssues);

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
        if (accessibleTables.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: No accessible lab tables available to report an issue.");
            return;
        }

        javax.swing.JComboBox<TableComboItem> cmbTableSelect = new javax.swing.JComboBox<>();
        Object currentFilter = cmbLabTable.getSelectedItem();
        Integer preselectedTableId = (currentFilter instanceof TableComboItem item) ? item.tableId : null;
        int preselectIdx = 0;

        for (int i = 0; i < accessibleTables.size(); i++) {
            edu.najah.labmanagement.model.LabTable t = accessibleTables.get(i);
            String label = tableLabelsById.getOrDefault(t.getTableId(), "Table #" + t.getTableId());
            cmbTableSelect.addItem(new TableComboItem(t.getTableId(), label));
            if (preselectedTableId != null && preselectedTableId == t.getTableId()) {
                preselectIdx = i;
            }
        }
        cmbTableSelect.setSelectedIndex(preselectIdx);

        javax.swing.JComboBox<ItemComboItem> cmbItemSelect = new javax.swing.JComboBox<>();
        cmbItemSelect.addItem(new ItemComboItem(null, "None (General Table Issue)"));
        for (edu.najah.labmanagement.model.Item it : catalogItems) {
            cmbItemSelect.addItem(new ItemComboItem(it.getItemId(), it.getName()));
        }

        javax.swing.JTextArea txtDesc = new javax.swing.JTextArea(4, 24);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        javax.swing.JScrollPane descScroll = new javax.swing.JScrollPane(txtDesc);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.BorderLayout(8, 8));
        javax.swing.JPanel topFields = new javax.swing.JPanel(new java.awt.GridLayout(2, 2, 8, 8));
        topFields.add(new javax.swing.JLabel("Lab Table:"));
        topFields.add(cmbTableSelect);
        topFields.add(new javax.swing.JLabel("Related Item (Optional):"));
        topFields.add(cmbItemSelect);

        javax.swing.JPanel descPanel = new javax.swing.JPanel(new java.awt.BorderLayout(4, 4));
        descPanel.add(new javax.swing.JLabel("Issue Description:"), java.awt.BorderLayout.NORTH);
        descPanel.add(descScroll, java.awt.BorderLayout.CENTER);

        form.add(topFields, java.awt.BorderLayout.NORTH);
        form.add(descPanel, java.awt.BorderLayout.CENTER);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Report Maintenance Issue",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        TableComboItem chosenTable = (TableComboItem) cmbTableSelect.getSelectedItem();
        ItemComboItem chosenItem = (ItemComboItem) cmbItemSelect.getSelectedItem();
        String description = txtDesc.getText().trim();

        if (chosenTable == null || chosenTable.tableId == null || description.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Lab table and issue description are required.");
            return;
        }

        int tableId = chosenTable.tableId;
        Integer itemId = (chosenItem != null) ? chosenItem.itemId : null;
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Integer, Void>() {
            private String errorMsg;

            @Override
            protected Integer doInBackground() {
                try {
                    return issueService.reportMaintenanceIssue(tableId, itemId, description);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error reporting maintenance issue", ex);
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
                        lblStatus.setText("Status: Reported maintenance issue #" + id + ".");
                        loadIssues();
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to report issue."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error reporting issue", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error reporting issue.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void openEditDescriptionDialog(edu.najah.labmanagement.model.MaintenanceIssue selected) {
        if (selected == null) {
            return;
        }
        if (!canEditIssue(selected)) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: You can only edit issues you reported.");
            return;
        }

        javax.swing.JTextArea txtDesc = new javax.swing.JTextArea(
                selected.getDescription() != null ? selected.getDescription() : "", 4, 24);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        javax.swing.JScrollPane descScroll = new javax.swing.JScrollPane(txtDesc);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.BorderLayout(4, 4));
        form.add(new javax.swing.JLabel("Update Description:"), java.awt.BorderLayout.NORTH);
        form.add(descScroll, java.awt.BorderLayout.CENTER);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Edit Issue #" + selected.getIssueId(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String newDesc = txtDesc.getText().trim();
        if (newDesc.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Description cannot be empty.");
            return;
        }

        int issueId = selected.getIssueId();
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return issueService.updateMaintenanceIssueDescription(issueId, newDesc);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error updating issue description", ex);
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
                        lblStatus.setText("Status: Updated description for issue #" + issueId + ".");
                        loadIssues();
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Update did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error updating issue", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error updating issue.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadLookupsAndIssues();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void chkUnresolvedOnlyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkUnresolvedOnlyActionPerformed
        // TODO add your handling code here:
        if (loadingCombos || !initialized) {
            return;
        }
        loadIssues();
    }//GEN-LAST:event_chkUnresolvedOnlyActionPerformed

    private void cmbLabTableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbLabTableActionPerformed
        // TODO add your handling code here:
        if (loadingCombos || !initialized) {
            return;
        }
        loadIssues();
    }//GEN-LAST:event_cmbLabTableActionPerformed

    private void btnGenerateReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerateReportActionPerformed
        // TODO add your handling code here:
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();

    fileChooser.setDialogTitle("Save Maintenance Issues Report");
    fileChooser.setSelectedFile(new java.io.File("MaintenanceIssuesReport.pdf"));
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
    lblStatus.setText("Status: Generating maintenance issues report...");

    final String finalOutputPath = outputPath;

    new javax.swing.SwingWorker<Void, Void>() {

        @Override
        protected Void doInBackground() throws Exception {
            reportService.exportReportToPdf(
                    "MaintenanceIssuesReport.jrxml",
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
                lblStatus.setText("Status: Maintenance report generated successfully.");

                javax.swing.JOptionPane.showMessageDialog(
                        MaintenanceIssuesPanel.this,
                        "Maintenance report generated successfully!\n\nSaved to:\n"
                                + finalOutputPath,
                        "Report Generated",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                Throwable cause = ex.getCause() != null ? ex.getCause() : ex;

                logger.log(
                        java.util.logging.Level.SEVERE,
                        "Error generating maintenance report",
                        cause);

                lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                lblStatus.setText("Status: Failed to generate maintenance report.");

                javax.swing.JOptionPane.showMessageDialog(
                        MaintenanceIssuesPanel.this,
                        "Could not generate the maintenance report:\n"
                                + cause.getMessage(),
                        "Report Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }.execute();
    }//GEN-LAST:event_btnGenerateReportActionPerformed

    private void toggleIssueStatus(edu.najah.labmanagement.model.MaintenanceIssue selected) {
        if (selected == null) {
            return;
        }
        if (!canToggleIssueStatus(selected)) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Only ADMIN can resolve or reopen issues.");
            return;
        }

        boolean currentlyResolved = selected.isResolved();
        String actionLabel = currentlyResolved ? "reopen" : "mark as resolved";

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to " + actionLabel + " issue #" + selected.getIssueId() + "?",
                "Confirm Status Change",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        int issueId = selected.getIssueId();
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    if (currentlyResolved) {
                        return issueService.reopenMaintenanceIssue(issueId);
                    }
                    return issueService.markMaintenanceIssueResolved(issueId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error changing issue status", ex);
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
                        lblStatus.setText("Status: Issue #" + issueId
                                + (currentlyResolved ? " reopened." : " marked as resolved."));
                        loadIssues();
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Status update failed."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error changing status", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error changing status.");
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
        private final javax.swing.JButton btnToggleRow = makeRowBtn(
                "Resolve", new java.awt.Color(22, 101, 52), java.awt.Color.WHITE);

        public ActionButtonsRenderer() {
            setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 6, 4));
            setOpaque(true);
            add(btnEditRow);
            add(btnToggleRow);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
                javax.swing.JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            btnEditRow.setVisible(false);
            btnToggleRow.setVisible(false);

            if (row >= 0 && row < currentRows.size()) {
                edu.najah.labmanagement.model.MaintenanceIssue issue = currentRows.get(row);
                btnEditRow.setVisible(canEditIssue(issue));
                if (canToggleIssueStatus(issue)) {
                    btnToggleRow.setVisible(true);
                    if (issue.isResolved()) {
                        btnToggleRow.setText("Reopen");
                        btnToggleRow.setBackground(new java.awt.Color(180, 83, 9));
                    } else {
                        btnToggleRow.setText("Resolve");
                        btnToggleRow.setBackground(new java.awt.Color(22, 101, 52));
                    }
                }
            }
            return this;
        }
    }

    private class ActionButtonsEditor extends javax.swing.AbstractCellEditor
            implements javax.swing.table.TableCellEditor {
        private final javax.swing.JPanel panel = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 6, 4));
        private final javax.swing.JButton btnEditRow = makeRowBtn(
                "Edit", new java.awt.Color(52, 65, 85), new java.awt.Color(233, 231, 225));
        private final javax.swing.JButton btnToggleRow = makeRowBtn(
                "Resolve", new java.awt.Color(22, 101, 52), java.awt.Color.WHITE);
        private int editingRow = -1;

        public ActionButtonsEditor() {
            panel.setOpaque(true);

            btnEditRow.addActionListener(e -> {
                int r = editingRow;
                fireEditingStopped();
                if (r >= 0 && r < currentRows.size()) {
                    openEditDescriptionDialog(currentRows.get(r));
                }
            });

            btnToggleRow.addActionListener(e -> {
                int r = editingRow;
                fireEditingStopped();
                if (r >= 0 && r < currentRows.size()) {
                    toggleIssueStatus(currentRows.get(r));
                }
            });

            panel.add(btnEditRow);
            panel.add(btnToggleRow);
        }

        @Override
        public java.awt.Component getTableCellEditorComponent(
                javax.swing.JTable table, Object value, boolean isSelected, int row, int column) {
            if (row < 0 || row >= currentRows.size()) {
                return null;
            }
            edu.najah.labmanagement.model.MaintenanceIssue issue = currentRows.get(row);
            if (!hasAnyRowAction(issue)) {
                return null;
            }

            this.editingRow = row;
            panel.setBackground(table.getSelectionBackground());
            btnEditRow.setVisible(canEditIssue(issue));

            if (canToggleIssueStatus(issue)) {
                btnToggleRow.setVisible(true);
                if (issue.isResolved()) {
                    btnToggleRow.setText("Reopen");
                    btnToggleRow.setBackground(new java.awt.Color(180, 83, 9));
                } else {
                    btnToggleRow.setText("Resolve");
                    btnToggleRow.setBackground(new java.awt.Color(22, 101, 52));
                }
            } else {
                btnToggleRow.setVisible(false);
            }
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "ACTIONS";
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnGenerateReport;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JCheckBox chkUnresolvedOnly;
    private javax.swing.JComboBox<String> cmbLabTable;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTableFilter;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JTable tblIssues;
    private javax.swing.JPanel topBarPanel;
    // End of variables declaration//GEN-END:variables
}
