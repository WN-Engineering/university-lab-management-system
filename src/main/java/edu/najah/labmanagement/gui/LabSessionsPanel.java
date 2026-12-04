/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package edu.najah.labmanagement.gui;

/**
 *
 * @author noury
 */
public class LabSessionsPanel extends javax.swing.JPanel {

    /**
     * Creates new form LabSessionsPanel
     */
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(LabSessionsPanel.class.getName());

    private final edu.najah.labmanagement.service.LabSessionService sessionService =
            new edu.najah.labmanagement.service.LabSessionService();
    private final edu.najah.labmanagement.service.LaboratoryService laboratoryService =
            new edu.najah.labmanagement.service.LaboratoryService();
    private final edu.najah.labmanagement.service.InstructorService instructorService =
            new edu.najah.labmanagement.service.InstructorService();

    private javax.swing.table.DefaultTableModel tableModel;
    private final java.util.List<edu.najah.labmanagement.model.LabSession> currentRows =
            new java.util.ArrayList<>();
    private final java.util.List<edu.najah.labmanagement.model.Laboratory> accessibleLabs =
            new java.util.ArrayList<>();
    private final java.util.List<edu.najah.labmanagement.model.Instructor> allInstructors =
            new java.util.ArrayList<>();
    private final java.util.Map<Integer, String> labNamesById = new java.util.HashMap<>();
    private final java.util.Map<Integer, String> instructorNamesById = new java.util.HashMap<>();

    private boolean initialized = false;
    
    public LabSessionsPanel() {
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

    private static class InstructorComboItem {
        final int instructorId;
        final String label;

        InstructorComboItem(int instructorId, String label) {
            this.instructorId = instructorId;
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
        loadLookupsAndSessions();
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
        lblLabFilter.setForeground(midnightNavy);
        lblDateFilter.setForeground(midnightNavy);
        lblStatus.setForeground(slateBlue);

        btnAdd.setBackground(champagne);
        btnAdd.setForeground(midnightNavy);
        btnAdd.setFocusPainted(false);

        btnFilter.setBackground(slateBlue);
        btnFilter.setForeground(warmIvory);
        btnFilter.setFocusPainted(false);

        btnClear.setBackground(offWhite);
        btnClear.setForeground(midnightNavy);
        btnClear.setFocusPainted(false);

        btnRefresh.setBackground(offWhite);
        btnRefresh.setForeground(midnightNavy);
        btnRefresh.setFocusPainted(false);

        cmbLaboratory.setBackground(offWhite);
        cmbLaboratory.setForeground(midnightNavy);

        txtDateFilter.setBackground(offWhite);
        txtDateFilter.setForeground(midnightNavy);
        txtDateFilter.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(borderCol, 1),
                javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8)));

        scrollPane.setBackground(warmIvory);
        scrollPane.getViewport().setBackground(offWhite);
        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createEmptyBorder(0, 32, 0, 32),
                javax.swing.BorderFactory.createLineBorder(borderCol, 1)));

        tblLabSessions.setBackground(offWhite);
        tblLabSessions.setForeground(midnightNavy);
        tblLabSessions.setGridColor(borderCol);
        tblLabSessions.setSelectionBackground(warmIvory);
        tblLabSessions.setSelectionForeground(midnightNavy);
        tblLabSessions.getTableHeader().setBackground(warmIvory);
        tblLabSessions.getTableHeader().setForeground(midnightNavy);
    }

    private void setupTable() {
        boolean admin = isAdmin();
        String[] columns = admin
                ? new String[]{"Session ID", "Laboratory", "Instructor", "Date", "Start", "End", "Actions"}
                : new String[]{"Session ID", "Laboratory", "Instructor", "Date", "Start", "End"};

        tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return admin && column == 6;
            }
        };

        tblLabSessions.setModel(tableModel);
        tblLabSessions.setRowHeight(36);
        tblLabSessions.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
        tblLabSessions.getTableHeader().setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 13));
        tblLabSessions.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        tblLabSessions.getColumnModel().getColumn(0).setPreferredWidth(75);
        tblLabSessions.getColumnModel().getColumn(0).setMaxWidth(90);

        if (admin) {
            javax.swing.table.TableColumn actionCol = tblLabSessions.getColumnModel().getColumn(6);
            actionCol.setPreferredWidth(155);
            actionCol.setMaxWidth(175);
            actionCol.setCellRenderer(new ActionButtonsRenderer());
            actionCol.setCellEditor(new ActionButtonsEditor());
        }
    }

    private void applyRolePermissions() {
        btnAdd.setVisible(isAdmin());
    }

    private void setControlsEnabled(boolean enabled) {
        cmbLaboratory.setEnabled(enabled);
        txtDateFilter.setEnabled(enabled);
        btnFilter.setEnabled(enabled);
        btnClear.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
        btnAdd.setEnabled(enabled && isAdmin());
        tblLabSessions.setEnabled(enabled);
    }

    private static class LookupBundle {
        final java.util.List<edu.najah.labmanagement.model.Laboratory> labs;
        final java.util.List<edu.najah.labmanagement.model.Instructor> instructors;

        LookupBundle(java.util.List<edu.najah.labmanagement.model.Laboratory> labs,
                     java.util.List<edu.najah.labmanagement.model.Instructor> instructors) {
            this.labs = labs;
            this.instructors = instructors;
        }
    }

    @SuppressWarnings("unchecked")
    private void loadLookupsAndSessions() {
        if (tblLabSessions.isEditing()) {
            tblLabSessions.getCellEditor().stopCellEditing();
        }
        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading laboratories, instructors, and sessions...");

        Integer prevLabId = null;
        Object sel = cmbLaboratory.getSelectedItem();
        if (sel instanceof LabComboItem item) {
            prevLabId = item.labId;
        }
        final Integer targetLabId = prevLabId;

        new javax.swing.SwingWorker<LookupBundle, Void>() {
            private String errorMsg;

            @Override
            protected LookupBundle doInBackground() {
                try {
                    java.util.List<edu.najah.labmanagement.model.Laboratory> labs =
                            laboratoryService.getAllLaboratories();
                    java.util.List<edu.najah.labmanagement.model.Instructor> instructors =
                            instructorService.getAllInstructors();
                    return new LookupBundle(labs, instructors);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading session lookups", ex);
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
                    labNamesById.clear();

                    javax.swing.DefaultComboBoxModel model = new javax.swing.DefaultComboBoxModel();
                    model.addElement(new LabComboItem(null, "All Accessible Laboratories"));
                    int selectIndex = 0;

                    for (int i = 0; i < bundle.labs.size(); i++) {
                        edu.najah.labmanagement.model.Laboratory lab = bundle.labs.get(i);
                        String label = lab.getName() + " (" + lab.getRoomNumber() + ")";
                        labNamesById.put(lab.getLabId(), label);
                        model.addElement(new LabComboItem(lab.getLabId(), label));
                        if (targetLabId != null && targetLabId == lab.getLabId()) {
                            selectIndex = i + 1;
                        }
                    }
                    cmbLaboratory.setModel(model);
                    cmbLaboratory.setSelectedIndex(selectIndex);

                    allInstructors.clear();
                    allInstructors.addAll(bundle.instructors);
                    instructorNamesById.clear();
                    for (edu.najah.labmanagement.model.Instructor inst : bundle.instructors) {
                        instructorNamesById.put(inst.getInstructorId(), inst.getName());
                    }

                    applyFilterAndLoadSessions();
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading lookups", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading data.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void applyFilterAndLoadSessions() {
        if (tblLabSessions.isEditing()) {
            tblLabSessions.getCellEditor().stopCellEditing();
        }

        Object sel = cmbLaboratory.getSelectedItem();
        final Integer labId = (sel instanceof LabComboItem item) ? item.labId : null;
        final String dateText = txtDateFilter.getText().trim();
        final java.time.LocalDate filterDate;

        if (!dateText.isEmpty()) {
            try {
                filterDate = java.time.LocalDate.parse(dateText);
            } catch (java.time.format.DateTimeParseException ex) {
                lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                lblStatus.setText("Status: Invalid date format. Use YYYY-MM-DD (e.g. 2026-12-05).");
                setControlsEnabled(true);
                return;
            }
        } else {
            filterDate = null;
        }

        setControlsEnabled(false);
        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
        lblStatus.setText("Status: Loading lab sessions...");

        new javax.swing.SwingWorker<java.util.List<edu.najah.labmanagement.model.LabSession>, Void>() {
            private String errorMsg;

            @Override
            protected java.util.List<edu.najah.labmanagement.model.LabSession> doInBackground() {
                try {
                    java.util.List<edu.najah.labmanagement.model.LabSession> base;
                    if (labId != null) {
                        base = sessionService.getLabSessionsByLabId(labId);
                    } else if (filterDate != null) {
                        base = sessionService.getLabSessionsByDate(filterDate);
                    } else {
                        base = sessionService.getAllLabSessions();
                    }

                    if (labId != null && filterDate != null && base != null) {
                        java.util.List<edu.najah.labmanagement.model.LabSession> filtered =
                                new java.util.ArrayList<>();
                        for (edu.najah.labmanagement.model.LabSession s : base) {
                            if (filterDate.equals(s.getSessionDate())) {
                                filtered.add(s);
                            }
                        }
                        return filtered;
                    }
                    return base;
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error loading lab sessions", ex);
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
                    java.util.List<edu.najah.labmanagement.model.LabSession> list = get();
                    if (list != null) {
                        currentRows.clear();
                        currentRows.addAll(list);
                        tableModel.setRowCount(0);
                        boolean admin = isAdmin();
                        for (edu.najah.labmanagement.model.LabSession s : list) {
                            String labLabel = labNamesById.getOrDefault(s.getLabId(), "Lab #" + s.getLabId());
                            String instLabel = instructorNamesById.getOrDefault(
                                    s.getInstructorId(), "Instructor #" + s.getInstructorId());
                            if (admin) {
                                tableModel.addRow(new Object[]{
                                    s.getSessionId(), labLabel, instLabel,
                                    s.getSessionDate(), s.getStartTime(), s.getEndTime(), "ACTIONS"
                                });
                            } else {
                                tableModel.addRow(new Object[]{
                                    s.getSessionId(), labLabel, instLabel,
                                    s.getSessionDate(), s.getStartTime(), s.getEndTime()
                                });
                            }
                        }
                        lblStatus.setForeground(new java.awt.Color(52, 65, 85));
                        lblStatus.setText("Status: Ready (" + list.size() + " session(s))");
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to load sessions."));
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error loading sessions", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error loading sessions.");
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
        lblLabFilter = new javax.swing.JLabel();
        cmbLaboratory = new javax.swing.JComboBox<>();
        lblDateFilter = new javax.swing.JLabel();
        txtDateFilter = new javax.swing.JTextField();
        btnFilter = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        tblLabSessions = new javax.swing.JTable();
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
        lblSubtitle.setText("Schedule and manage laboratory sessions");
        topBarPanel.add(lblSubtitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 14, 540, 22));

        btnAdd.setBackground(new java.awt.Color(214, 184, 121));
        btnAdd.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(17, 24, 39));
        btnAdd.setText("+ Schedule Session");
        btnAdd.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd.addActionListener(this::btnAddActionPerformed);
        topBarPanel.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(814, 10, 184, 36));

        lblLabFilter.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        lblLabFilter.setForeground(new java.awt.Color(17, 24, 39));
        lblLabFilter.setText("Laboratory:");
        topBarPanel.add(lblLabFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(32, 63, 85, 24));

        cmbLaboratory.setBackground(new java.awt.Color(250, 249, 246));
        cmbLaboratory.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        cmbLaboratory.setForeground(new java.awt.Color(17, 24, 39));
        cmbLaboratory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        topBarPanel.add(cmbLaboratory, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 58, 280, 34));

        lblDateFilter.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblDateFilter.setForeground(new java.awt.Color(17, 24, 39));
        lblDateFilter.setText("Date (YYYY-MM-DD):");
        topBarPanel.add(lblDateFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(415, 63, 135, 24));

        txtDateFilter.setBackground(new java.awt.Color(250, 249, 246));
        txtDateFilter.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        txtDateFilter.setForeground(new java.awt.Color(17, 24, 39));
        topBarPanel.add(txtDateFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(552, 58, 135, 34));

        btnFilter.setBackground(new java.awt.Color(52, 65, 85));
        btnFilter.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnFilter.setForeground(new java.awt.Color(233, 231, 225));
        btnFilter.setText("Filter");
        btnFilter.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnFilter.addActionListener(this::btnFilterActionPerformed);
        topBarPanel.add(btnFilter, new org.netbeans.lib.awtextra.AbsoluteConstraints(697, 58, 95, 34));

        btnClear.setBackground(new java.awt.Color(52, 65, 85));
        btnClear.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnClear.setForeground(new java.awt.Color(233, 231, 225));
        btnClear.setText("Clear");
        btnClear.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnClear.addActionListener(this::btnClearActionPerformed);
        topBarPanel.add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 58, 94, 34));

        btnRefresh.setBackground(new java.awt.Color(250, 249, 246));
        btnRefresh.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(17, 24, 39));
        btnRefresh.setText("Refresh");
        btnRefresh.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);
        topBarPanel.add(btnRefresh, new org.netbeans.lib.awtextra.AbsoluteConstraints(902, 58, 96, 34));

        add(topBarPanel, java.awt.BorderLayout.NORTH);

        scrollPane.setBackground(new java.awt.Color(250, 249, 246));

        tblLabSessions.setBackground(new java.awt.Color(250, 249, 246));
        tblLabSessions.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        tblLabSessions.setForeground(new java.awt.Color(17, 24, 39));
        tblLabSessions.setModel(new javax.swing.table.DefaultTableModel(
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
        tblLabSessions.setGridColor(new java.awt.Color(214, 211, 201));
        tblLabSessions.setRowHeight(36);
        tblLabSessions.setSelectionBackground(new java.awt.Color(233, 231, 225));
        tblLabSessions.setSelectionForeground(new java.awt.Color(17, 24, 39));
        scrollPane.setViewportView(tblLabSessions);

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
            lblStatus.setText("Status: Only ADMIN can schedule lab sessions.");
            return;
        }
        if (accessibleLabs.isEmpty() || allInstructors.isEmpty()) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Ensure at least one laboratory and one instructor exist.");
            return;
        }

        javax.swing.JComboBox<LabComboItem> cmbLab = new javax.swing.JComboBox<>();
        for (edu.najah.labmanagement.model.Laboratory lab : accessibleLabs) {
            cmbLab.addItem(new LabComboItem(lab.getLabId(), lab.getName() + " (" + lab.getRoomNumber() + ")"));
        }

        javax.swing.JComboBox<InstructorComboItem> cmbInst = new javax.swing.JComboBox<>();
        for (edu.najah.labmanagement.model.Instructor inst : allInstructors) {
            cmbInst.addItem(new InstructorComboItem(inst.getInstructorId(), inst.getName()));
        }

        javax.swing.JTextField txtDate = new javax.swing.JTextField(java.time.LocalDate.now().toString(), 12);
        javax.swing.JTextField txtStart = new javax.swing.JTextField("09:00", 8);
        javax.swing.JTextField txtEnd = new javax.swing.JTextField("11:00", 8);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(5, 2, 8, 8));
        form.add(new javax.swing.JLabel("Laboratory:"));
        form.add(cmbLab);
        form.add(new javax.swing.JLabel("Instructor:"));
        form.add(cmbInst);
        form.add(new javax.swing.JLabel("Date (YYYY-MM-DD):"));
        form.add(txtDate);
        form.add(new javax.swing.JLabel("Start Time (HH:MM):"));
        form.add(txtStart);
        form.add(new javax.swing.JLabel("End Time (HH:MM):"));
        form.add(txtEnd);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Schedule Lab Session",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        LabComboItem chosenLab = (LabComboItem) cmbLab.getSelectedItem();
        InstructorComboItem chosenInst = (InstructorComboItem) cmbInst.getSelectedItem();
        final java.time.LocalDate sessionDate;
        final java.time.LocalTime startTime;
        final java.time.LocalTime endTime;

        try {
            sessionDate = java.time.LocalDate.parse(txtDate.getText().trim());
            startTime = java.time.LocalTime.parse(txtStart.getText().trim());
            endTime = java.time.LocalTime.parse(txtEnd.getText().trim());
        } catch (java.time.format.DateTimeParseException ex) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Invalid date or time format. Use YYYY-MM-DD and HH:MM.");
            return;
        }

        if (chosenLab == null || chosenLab.labId == null || chosenInst == null) {
            return;
        }

        int labId = chosenLab.labId;
        int instructorId = chosenInst.instructorId;
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Integer, Void>() {
            private String errorMsg;

            @Override
            protected Integer doInBackground() {
                try {
                    return sessionService.scheduleLabSession(
                            labId, instructorId, sessionDate, startTime, endTime);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error scheduling session", ex);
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
                        lblStatus.setText("Status: Scheduled session #" + id + ".");
                        applyFilterAndLoadSessions();
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Failed to schedule session."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error scheduling session", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error scheduling session.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterActionPerformed
        // TODO add your handling code here:
        applyFilterAndLoadSessions();
    }//GEN-LAST:event_btnFilterActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        if (cmbLaboratory.getItemCount() > 0) {
            cmbLaboratory.setSelectedIndex(0);
        }
        txtDateFilter.setText("");
        applyFilterAndLoadSessions();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadLookupsAndSessions();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void openEditDialog(edu.najah.labmanagement.model.LabSession selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        javax.swing.JComboBox<LabComboItem> cmbLab = new javax.swing.JComboBox<>();
        int selLabIdx = 0;
        for (int i = 0; i < accessibleLabs.size(); i++) {
            edu.najah.labmanagement.model.Laboratory lab = accessibleLabs.get(i);
            cmbLab.addItem(new LabComboItem(lab.getLabId(), lab.getName() + " (" + lab.getRoomNumber() + ")"));
            if (lab.getLabId() == selected.getLabId()) {
                selLabIdx = i;
            }
        }
        if (cmbLab.getItemCount() > 0) {
            cmbLab.setSelectedIndex(selLabIdx);
        }

        javax.swing.JComboBox<InstructorComboItem> cmbInst = new javax.swing.JComboBox<>();
        int selInstIdx = 0;
        for (int i = 0; i < allInstructors.size(); i++) {
            edu.najah.labmanagement.model.Instructor inst = allInstructors.get(i);
            cmbInst.addItem(new InstructorComboItem(inst.getInstructorId(), inst.getName()));
            if (inst.getInstructorId() == selected.getInstructorId()) {
                selInstIdx = i;
            }
        }
        if (cmbInst.getItemCount() > 0) {
            cmbInst.setSelectedIndex(selInstIdx);
        }

        javax.swing.JTextField txtDate = new javax.swing.JTextField(
                selected.getSessionDate() != null ? selected.getSessionDate().toString() : "", 12);
        javax.swing.JTextField txtStart = new javax.swing.JTextField(
                selected.getStartTime() != null ? selected.getStartTime().toString() : "", 8);
        javax.swing.JTextField txtEnd = new javax.swing.JTextField(
                selected.getEndTime() != null ? selected.getEndTime().toString() : "", 8);

        javax.swing.JPanel form = new javax.swing.JPanel(new java.awt.GridLayout(5, 2, 8, 8));
        form.add(new javax.swing.JLabel("Laboratory:"));
        form.add(cmbLab);
        form.add(new javax.swing.JLabel("Instructor:"));
        form.add(cmbInst);
        form.add(new javax.swing.JLabel("Date (YYYY-MM-DD):"));
        form.add(txtDate);
        form.add(new javax.swing.JLabel("Start Time (HH:MM):"));
        form.add(txtStart);
        form.add(new javax.swing.JLabel("End Time (HH:MM):"));
        form.add(txtEnd);

        int result = javax.swing.JOptionPane.showConfirmDialog(
                this, form, "Edit Session #" + selected.getSessionId(),
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        LabComboItem chosenLab = (LabComboItem) cmbLab.getSelectedItem();
        InstructorComboItem chosenInst = (InstructorComboItem) cmbInst.getSelectedItem();
        final java.time.LocalDate sessionDate;
        final java.time.LocalTime startTime;
        final java.time.LocalTime endTime;

        try {
            sessionDate = java.time.LocalDate.parse(txtDate.getText().trim());
            startTime = java.time.LocalTime.parse(txtStart.getText().trim());
            endTime = java.time.LocalTime.parse(txtEnd.getText().trim());
        } catch (java.time.format.DateTimeParseException ex) {
            lblStatus.setForeground(new java.awt.Color(153, 27, 27));
            lblStatus.setText("Status: Invalid date or time format. Use YYYY-MM-DD and HH:MM.");
            return;
        }

        if (chosenLab == null || chosenLab.labId == null || chosenInst == null) {
            return;
        }

        int sessionId = selected.getSessionId();
        int labId = chosenLab.labId;
        int instructorId = chosenInst.instructorId;
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return sessionService.updateLabSession(
                            sessionId, labId, instructorId, sessionDate, startTime, endTime);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error updating session", ex);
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
                        lblStatus.setText("Status: Updated session #" + sessionId + ".");
                        applyFilterAndLoadSessions();
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Update did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error updating session", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error updating session.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void confirmAndDelete(edu.najah.labmanagement.model.LabSession selected) {
        if (selected == null || !isAdmin()) {
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete lab session #" + selected.getSessionId()
                        + " on " + selected.getSessionDate() + "?",
                "Confirm Delete",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE);
        if (confirm != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        int sessionId = selected.getSessionId();
        setControlsEnabled(false);

        new javax.swing.SwingWorker<Boolean, Void>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground() {
                try {
                    return sessionService.deleteLabSession(sessionId);
                } catch (java.sql.SQLException ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Error deleting session", ex);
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
                        lblStatus.setText("Status: Deleted session #" + sessionId + ".");
                        applyFilterAndLoadSessions();
                    } else {
                        lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                        lblStatus.setText("Status: " + (errorMsg != null ? errorMsg : "Delete did not apply."));
                        setControlsEnabled(true);
                    }
                } catch (Exception ex) {
                    logger.log(java.util.logging.Level.SEVERE, "Unexpected error deleting session", ex);
                    lblStatus.setForeground(new java.awt.Color(153, 27, 27));
                    lblStatus.setText("Status: Unexpected error deleting session.");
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
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<String> cmbLaboratory;
    private javax.swing.JLabel lblDateFilter;
    private javax.swing.JLabel lblLabFilter;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel statusPanel;
    private javax.swing.JTable tblLabSessions;
    private javax.swing.JPanel topBarPanel;
    private javax.swing.JTextField txtDateFilter;
    // End of variables declaration//GEN-END:variables
}
