/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class TableRequirementsPanel extends javax.swing.JPanel {

    /**
     * Creates new form TableRequirementsPanel
     */
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(TableRequirementsPanel.class.getName());

    private final edu.najah.labmanagement.service.TableRequirementService requirementService =
            new edu.najah.labmanagement.service.TableRequirementService();
    private final edu.najah.labmanagement.service.LaboratoryService laboratoryService =
            new edu.najah.labmanagement.service.LaboratoryService();
    private final edu.najah.labmanagement.service.ItemService itemService =
            new edu.najah.labmanagement.service.ItemService();

    private javax.swing.table.DefaultTableModel tableModel;
    private final java.util.List<edu.najah.labmanagement.model.TableRequirement> currentRows =
            new java.util.ArrayList<>();
    private final java.util.List<edu.najah.labmanagement.model.Laboratory> accessibleLabs =
            new java.util.ArrayList<>();
    private final java.util.List<edu.najah.labmanagement.model.Item> catalogItems =
            new java.util.ArrayList<>();
    private final java.util.Map<Integer, String> labLabelsById = new java.util.HashMap<>();
    private final java.util.Map<Integer, String> itemLabelsById = new java.util.HashMap<>();

    private boolean initialized = false;
    private boolean loadingCombos = false;
    
    public TableRequirementsPanel() {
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

    private static class ItemComboItem {
        final int itemId;
        final String label;

        ItemComboItem(int itemId, String label) {
            this.itemId = itemId;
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
        loadLabsItemsAndRequirements();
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

        tblRequirements.setBackground(offWhite);
        tblRequirements.setForeground(midnightNavy);
        tblRequirements.setGridColor(borderCol);
        tblRequirements.setSelectionBackground(warmIvory);
        tblRequirements.setSelectionForeground(midnightNavy);
        tblRequirements.getTableHeader().setBackground(warmIvory);
        tblRequirements.getTableHeader().setForeground(midnightNavy);
    }

    private void setupTable() {
        boolean admin = isAdmin();
        String[] columns = admin
                ? new String[]{"Req ID", "Laboratory", "Item", "Required Qty", "Actions"}
                : new String[]{"Req ID", "Laboratory", "Item", "Required Qty"};

        tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return admin && column == 4;
            }
        };

        tblRequirements.setModel(tableModel);
        tblRequirements.setRowHeight(36);
        tblRequirements.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        tblRequirements.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tblRequirements.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblRequirements.getColumnModel().getColumn(0).setPreferredWidth(70);
        tblRequirements.getColumnModel().getColumn(0).setMaxWidth(85);

        tblRequirements.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblRequirements.getColumnModel().getColumn(3).setMaxWidth(130);

        if (admin) {
            javax.swing.table.TableColumn actionCol = tblRequirements.getColumnModel().getColumn(4);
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
        tblRequirements.setEnabled(enabled);
    }

    private static class LookupBundle {
        final java.util.List<edu.najah.labmanagement.model.Laboratory> labs;
        final java.util.List<edu.najah.labmanagement.model.Item> items;

        LookupBundle(java.util.List<edu.najah.labmanagement.model.Laboratory> labs,
                     java.util.List<edu.najah.labmanagement.model.Item> items) {
            this.labs = labs;
            this.items = items;
        }
    }

    @SuppressWarnings("unchecked")
    private void loadLabsItemsAndRequirements() {
        if (tblRequirements.isEditing()) {
            tblRequirements.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading laboratories, items, and requirements...");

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
                    java.util.List<edu.najah.labmanagement.model.Item> items =
                            itemService.getAllItems();
                    return new LookupBundle(labs, items);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading lookups", ex);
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

                    accessibleLabs.clear();
                    accessibleLabs.addAll(bundle.labs);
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

                    catalogItems.clear();
                    catalogItems.addAll(bundle.items);
                    itemLabelsById.clear();
                    for (edu.najah.labmanagement.model.Item it : bundle.items) {
                        String unitPart = (it.getUnit() != null && !it.getUnit().isBlank())
                                ? " (" + it.getUnit() + ")" : "";
                        itemLabelsById.put(it.getItemId(), it.getName() + unitPart);
                    }

                    LabComboItem currentLab = (LabComboItem) cmbLaboratory.getSelectedItem();
                    if (currentLab != null) {
                        loadRequirementsByLab(currentLab.labId);
                    } else {
                        currentRows.clear();
                        tableModel.setRowCount(0);
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (0 accessible laboratories)");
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

    private void loadRequirementsByLab(int labId) {
        if (tblRequirements.isEditing()) {
            tblRequirements.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading requirements for laboratory #" + labId + "...");

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.TableRequirement>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.TableRequirement> doInBackground() {
                try {
                    return requirementService.getRequirementsByLabId(labId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading requirements by labId", ex);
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
                    java.util.List<edu.najah.labmanagement.model.TableRequirement> list = get();
                    if (list != null) {
                        currentRows.clear();
                        currentRows.addAll(list);
                        tableModel.setRowCount(0);
                        boolean admin = isAdmin();
                        for (edu.najah.labmanagement.model.TableRequirement req : list) {
                            String lLabel = labLabelsById.getOrDefault(
                                    req.getLabId(), "Lab #" + req.getLabId());
                            String iLabel = itemLabelsById.getOrDefault(
                                    req.getItemId(), "Item #" + req.getItemId());
                            if (admin) {
                                tableModel.addRow(new Object[]{
                                    req.getRequirementId(), lLabel, iLabel, req.getRequiredQuantity(), "ACTIONS"
                                });
                            } else {
                                tableModel.addRow(new Object[]{
                                    req.getRequirementId(), lLabel, iLabel, req.getRequiredQuantity()
                                });
                            }
                        }
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (" + list.size() + " requirement(s))");
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load requirements."));
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading requirements", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading requirements.");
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
        tblRequirements = new javax.swing.JTable();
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
        lblSubtitle.setText("Manage required catalog items and quantities per laboratory");
        topBarPanel.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 14, 560, 22));

        btnAdd.setBackground(new java.awt.Color(214, 184, 121));
        btnAdd.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(17, 24, 39));
        btnAdd.setText("+ Add Requirement");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        topBarPanel.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(822, 10, 176, 36));

        lblFilter.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblFilter.setForeground(new java.awt.Color(17, 24, 39));
        lblFilter.setText("Laboratory:");
        lblFilter.setToolTipText("");
        topBarPanel.add(lblFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 63, 95, 24));

        cmbLaboratory.setBackground(new java.awt.Color(250, 249, 246));
        cmbLaboratory.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        cmbLaboratory.setForeground(new java.awt.Color(17, 24, 39));
        cmbLaboratory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbLaboratory.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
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

        tblRequirements.setBackground(new java.awt.Color(250, 249, 246));
        tblRequirements.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        tblRequirements.setForeground(new java.awt.Color(17, 24, 39));
        tblRequirements.setModel(new javax.swing.table.DefaultTableModel(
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
        tblRequirements.setGridColor(new java.awt.Color(214, 211, 201));
        tblRequirements.setRowHeight(36);
        tblRequirements.setRowSelectionAllowed(false);
        tblRequirements.setSelectionBackground(new java.awt.Color(233, 231, 225));
        tblRequirements.setSelectionForeground(new java.awt.Color(17, 24, 39));
        scrollPane.setViewportView(tblRequirements);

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
            lblStatus.setText("Status: Only ADMIN can add laboratory requirements.");
            return;
        }
        if (accessibleLabs.isEmpty() || catalogItems.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Ensure at least one laboratory and one catalog item exist.");
            return;
        }

        javax.swing.JComboBox<LabComboItem> cmbLabSelect = new javax.swing.JComboBox<>();
        Object currentFilter = cmbLaboratory.getSelectedItem();
        Integer preselectedLabId = (currentFilter instanceof LabComboItem item) ? item.labId : null;
        int preselectIdx = 0;

        for (int i = 0; i < accessibleLabs.size(); i++) {
            edu.najah.labmanagement.model.Laboratory lab = accessibleLabs.get(i);
            String label = labLabelsById.getOrDefault(lab.getLabId(), lab.getName());
            cmbLabSelect.addItem(new LabComboItem(lab.getLabId(), label));
            if (preselectedLabId != null && preselectedLabId == lab.getLabId()) {
                preselectIdx = i;
            }
        }
        cmbLabSelect.setSelectedIndex(preselectIdx);

        javax.swing.JComboBox<ItemComboItem> cmbItemSelect = new javax.swing.JComboBox<>();
        for (edu.najah.labmanagement.model.Item it : catalogItems) {
            String label = itemLabelsById.getOrDefault(it.getItemId(), it.getName());
            cmbItemSelect.addItem(new ItemComboItem(it.getItemId(), label));
        }

        javax.swing.JSpinner spnQty = new javax.swing.JSpinner(
                new javax.swing.SpinnerNumberModel(1, 1, 10000, 1));

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(3, 2, 8, 8));
        form.add(new javax.swing.JLabel("Laboratory:"));
        form.add(cmbLabSelect);
        form.add(new javax.swing.JLabel("Item:"));
        form.add(cmbItemSelect);
        form.add(new javax.swing.JLabel("Required Quantity:"));
        form.add(spnQty);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Add Laboratory Requirement",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        LabComboItem chosenLab = (LabComboItem) cmbLabSelect.getSelectedItem();
        ItemComboItem chosenItem = (ItemComboItem) cmbItemSelect.getSelectedItem();
        int requiredQuantity = (Integer) spnQty.getValue();

        if (chosenLab == null || chosenItem == null || requiredQuantity <= 0) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Valid laboratory, item, and required quantity are required.");
            return;
        }

        int labId = chosenLab.labId;
        int itemId = chosenItem.itemId;
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Integer, Void>() {
            private String errorMsg;

            @Override
            protected Integer doInBackground() {
                try {
                    return requirementService.addRequirement(labId, itemId, requiredQuantity);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error adding requirement", ex);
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
                        lblStatus.setText("Status: Added requirement #" + id + ".");
                        Object filter = cmbLaboratory.getSelectedItem();
                        if (filter instanceof LabComboItem item) {
                            loadRequirementsByLab(item.labId);
                        } else {
                            setControlsEnabled(true);
                        }
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to add requirement."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error adding requirement", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error adding requirement.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadLabsItemsAndRequirements();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void cmbLaboratoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbLaboratoryActionPerformed
        // TODO add your handling code here:
       if (loadingCombos || !initialized) {
            return;
        }
        Object sel = cmbLaboratory.getSelectedItem();
        if (sel instanceof LabComboItem item) {
            loadRequirementsByLab(item.labId);
        }
    }//GEN-LAST:event_cmbLaboratoryActionPerformed

    private void openEditDialog(edu.najah.labmanagement.model.TableRequirement selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        String lLabel = labLabelsById.getOrDefault(selected.getLabId(), "Lab #" + selected.getLabId());
        int currentQty = Math.max(1, selected.getRequiredQuantity());

        javax.swing.JComboBox<ItemComboItem> cmbItemSelect = new javax.swing.JComboBox<>();
        int selectedItemIdx = 0;
        for (int i = 0; i < catalogItems.size(); i++) {
            edu.najah.labmanagement.model.Item it = catalogItems.get(i);
            String label = itemLabelsById.getOrDefault(it.getItemId(), it.getName());
            cmbItemSelect.addItem(new ItemComboItem(it.getItemId(), label));
            if (it.getItemId() == selected.getItemId()) {
                selectedItemIdx = i;
            }
        }
        if (cmbItemSelect.getItemCount() > 0) {
            cmbItemSelect.setSelectedIndex(selectedItemIdx);
        }

        javax.swing.JSpinner spnQty = new javax.swing.JSpinner(
                new javax.swing.SpinnerNumberModel(currentQty, 1, 10000, 1));

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(3, 2, 8, 8));
        form.add(new javax.swing.JLabel("Laboratory:"));
        form.add(new javax.swing.JLabel(lLabel));
        form.add(new javax.swing.JLabel("Item:"));
        form.add(cmbItemSelect);
        form.add(new javax.swing.JLabel("Required Quantity:"));
        form.add(spnQty);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Edit Requirement #" + selected.getRequirementId(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        ItemComboItem chosenItem = (ItemComboItem) cmbItemSelect.getSelectedItem();
        if (chosenItem == null) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Item selection is required.");
            return;
        }

        int newItemId = chosenItem.itemId;
        int newQty = (Integer) spnQty.getValue();
        int reqId = selected.getRequirementId();
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return requirementService.updateRequirement(reqId, newItemId, newQty);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error updating requirement", ex);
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
                        lblStatus.setText("Status: Updated requirement #" + reqId + ".");
                        Object filter = cmbLaboratory.getSelectedItem();
                        if (filter instanceof LabComboItem item) {
                            loadRequirementsByLab(item.labId);
                        } else {
                            setControlsEnabled(true);
                        }
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Update did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error updating requirement", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error updating requirement.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void confirmAndDelete(edu.najah.labmanagement.model.TableRequirement selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        String iLabel = itemLabelsById.getOrDefault(selected.getItemId(), "Item #" + selected.getItemId());
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete requirement \"" + iLabel
                        + "\" (Qty: " + selected.getRequiredQuantity() + ")?",
                "Confirm Delete",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        int reqId = selected.getRequirementId();
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return requirementService.deleteRequirement(reqId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error deleting requirement", ex);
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
                    Boolean deleted = get();
                    if (Boolean.TRUE.equals(deleted)) {
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Deleted requirement #" + reqId + ".");
                        Object filter = cmbLaboratory.getSelectedItem();
                        if (filter instanceof LabComboItem item) {
                            loadRequirementsByLab(item.labId);
                        } else {
                            setControlsEnabled(true);
                        }
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Delete did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error deleting requirement", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error deleting requirement.");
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
    private javax.swing.JComboBox<String> cmbLaboratory;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JTable tblRequirements;
    private javax.swing.JPanel topBarPanel;
    // End of variables declaration//GEN-END:variables
}
