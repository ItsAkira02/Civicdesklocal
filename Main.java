import models.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class Main extends JFrame {
    private final RequestManager manager;

    // Dashboard Labels
    private final JLabel lblTotalReq = new JLabel("0");
    private final JLabel lblActiveReq = new JLabel("0");
    private final JLabel lblReleasedReq = new JLabel("0");
    private final JLabel lblCitizensCount = new JLabel("0");
    private final JLabel lblCollectedFees = new JLabel("₱0.00");

    // Tables
    private DefaultTableModel requestsTableModel;
    private JTable requestsTable;
    private DefaultTableModel citizensTableModel;
    private JTable citizensTable;

    public Main() {
        manager = new RequestManager();
        manager.signInAsDefaultAdmin();
        String adminUid = manager.getActiveStaff().getUid();
        manager.loadSeedData(
                SeedData.buildSeedCitizens(adminUid),
                SeedData.buildSeedRequests(adminUid)
        );

        setTitle("CivicDesk Local — Municipal Frontline & Service Request System");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Header Bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 52, 94));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel titleLabel = new JLabel("CivicDesk Local");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel staffLabel = new JLabel("Signed in: " + manager.getActiveStaff().getDisplayLabel());
        staffLabel.setForeground(new Color(210, 225, 245));
        staffLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        header.add(titleLabel, BorderLayout.WEST);
        header.add(staffLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Main Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.addTab("Dashboard Overview", buildDashboardPanel());
        tabs.addTab("Service Requests", buildRequestsPanel());
        tabs.addTab("Registered Citizens", buildCitizensPanel());
        tabs.addTab("Service Catalog", buildCatalogPanel());

        add(tabs, BorderLayout.CENTER);
        refreshAllData();
    }

    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel cardsGrid = new JPanel(new GridLayout(1, 5, 12, 12));
        cardsGrid.add(createStatCard("Total Requests", lblTotalReq, new Color(41, 98, 255)));
        cardsGrid.add(createStatCard("Active Queue", lblActiveReq, new Color(230, 126, 34)));
        cardsGrid.add(createStatCard("Released Docs", lblReleasedReq, new Color(39, 174, 96)));
        cardsGrid.add(createStatCard("Citizens", lblCitizensCount, new Color(142, 68, 173)));
        cardsGrid.add(createStatCard("Collected Fees", lblCollectedFees, new Color(22, 160, 133)));

        panel.add(cardsGrid, BorderLayout.NORTH);

        JTextArea infoArea = new JTextArea(
                "Welcome to CivicDesk Local (Java Desktop Edition).\n\n" +
                "• Use the 'Service Requests' tab to file new applications, review pending items, approve requests, or record document releases.\n" +
                "• Use the 'Registered Citizens' tab to view citizen records or register a new walk-in resident.\n" +
                "• Use the 'Service Catalog' tab to inspect municipal fees, processing times, and required documents."
        );
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoArea.setBackground(new Color(248, 249, 250));
        infoArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        panel.add(infoArea, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLbl.setForeground(Color.DARK_GRAY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accent);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] cols = {"ID", "Reference #", "Citizen", "Service", "Category", "Fee", "Status", "Purpose"};
        requestsTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestsTable = new JTable(requestsTableModel);
        requestsTable.setRowHeight(26);
        requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        requestsTable.getColumnModel().getColumn(0).setMinWidth(0);
        requestsTable.getColumnModel().getColumn(0).setMaxWidth(0);
        requestsTable.getColumnModel().getColumn(0).setPreferredWidth(0);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton btnNewReq = new JButton("+ New Service Request");
        JButton btnAdvance = new JButton("Advance / Update Status");
        JButton btnDetails = new JButton("View History & Details");

        btnNewReq.addActionListener(e -> openNewRequestDialog());
        btnAdvance.addActionListener(e -> openAdvanceStatusDialog());
        btnDetails.addActionListener(e -> openRequestDetailsDialog());

        toolbar.add(btnNewReq);
        toolbar.add(btnAdvance);
        toolbar.add(btnDetails);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(requestsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCitizensPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] cols = {"Citizen Code", "Full Name", "Contact #", "District", "Address", "ID Presented"};
        citizensTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        citizensTable = new JTable(citizensTableModel);
        citizensTable.setRowHeight(26);
        citizensTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton btnAddCitizen = new JButton("+ Register New Citizen");
        btnAddCitizen.addActionListener(e -> openRegisterCitizenDialog());
        toolbar.add(btnAddCitizen);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(citizensTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] cols = {"Code", "Service Name", "Category", "Fee (PHP)", "Processing Days", "Requirements"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (ServiceCatalogItem item : ServiceCatalogItem.SERVICE_CATALOG) {
            model.addRow(new Object[]{
                    item.getCode(),
                    item.getName(),
                    item.getCategory().getLabel(),
                    String.format("₱%.2f", item.getFee()),
                    item.getProcessingDays() + " day(s)",
                    String.join(", ", item.getRequirements())
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(26);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshAllData() {
        AgencySummary summary = manager.getAgencySummary();
        lblTotalReq.setText(String.valueOf(summary.getTotalRequests()));
        lblActiveReq.setText(String.valueOf(summary.getActiveRequests()));
        lblReleasedReq.setText(String.valueOf(summary.getReleasedCount()));
        lblCitizensCount.setText(String.valueOf(summary.getRegisteredCitizens()));
        lblCollectedFees.setText(String.format("₱%.2f", summary.getTotalCollectedFees()));

        // Refresh Requests Table
        requestsTableModel.setRowCount(0);
        for (ServiceRequest req : manager.getAllRequests()) {
            Citizen c = manager.getCitizenById(req.getCitizenId());
            String citizenName = (c != null) ? c.getFullName() : req.getCitizenId();
            requestsTableModel.addRow(new Object[]{
                    req.getId(),
                    req.getReferenceNumber(),
                    citizenName,
                    req.getServiceName(),
                    req.getCategory().getLabel(),
                    String.format("₱%.2f", req.getFeeAmount()),
                    req.getStatus().getLabel(),
                    req.getPurpose()
            });
        }

        // Refresh Citizens Table
        citizensTableModel.setRowCount(0);
        for (Citizen c : manager.getCitizens()) {
            citizensTableModel.addRow(new Object[]{
                    c.getCitizenCode(),
                    c.getFullName(),
                    c.getContactNumber(),
                    c.getDistrict(),
                    c.getAddress(),
                    c.getIdType() + " (" + c.getIdNumber() + ")"
            });
        }
    }

    private void openNewRequestDialog() {
        List<Citizen> citizens = manager.getCitizens();
        if (citizens.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Register a citizen first.");
            return;
        }
        if (ServiceCatalogItem.SERVICE_CATALOG.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No services available in the catalog.");
            return;
        }

        JComboBox<Citizen> citizenBox = new JComboBox<>(citizens.toArray(new Citizen[0]));
        JComboBox<String> serviceBox = new JComboBox<>();
        for (ServiceCatalogItem item : ServiceCatalogItem.SERVICE_CATALOG) {
            serviceBox.addItem(String.format("%s - %s (₱%.2f)", item.getCode(), item.getName(), item.getFee()));
        }

        JTextField purposeField = new JTextField();
        JTextField notesField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Select Citizen:"));
        form.add(citizenBox);
        form.add(new JLabel("Select Service:"));
        form.add(serviceBox);
        form.add(new JLabel("Purpose of Request:"));
        form.add(purposeField);
        form.add(new JLabel("Frontline Notes (Optional):"));
        form.add(notesField);

        int res = JOptionPane.showConfirmDialog(this, form, "Submit New Service Request", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Citizen selectedCitizen = (Citizen) citizenBox.getSelectedItem();
                int selectedIndex = serviceBox.getSelectedIndex();
                if (selectedCitizen == null || selectedIndex < 0) {
                    return;
                }

                ServiceCatalogItem catalogItem = ServiceCatalogItem.SERVICE_CATALOG.get(selectedIndex);
                manager.createServiceRequest(
                        selectedCitizen.getId(),
                        catalogItem.getCode(),
                        purposeField.getText(),
                        notesField.getText(),
                        catalogItem.getRequirements()
                );
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Service request submitted successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openAdvanceStatusDialog() {
        int row = requestsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a service request from the table first.");
            return;
        }

        String reqId = (String) requestsTableModel.getValueAt(row, 0);
        ServiceRequest req = manager.getRequestById(reqId);
        if (req == null) {
            JOptionPane.showMessageDialog(this, "Selected service request could not be found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<RequestStatus> allowed = req.getNextAllowedStatuses();
        if (allowed.isEmpty()) {
            JOptionPane.showMessageDialog(this, "This request is already Released and cannot be changed.");
            return;
        }

        JComboBox<RequestStatus> statusBox = new JComboBox<>(allowed.toArray(new RequestStatus[0]));
        JTextField remarksField = new JTextField();
        JTextField claimedByField = new JTextField();
        JTextField orNumberField = new JTextField(manager.getSuggestedNextOrNumber());

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Reference: " + req.getReferenceNumber() + " (" + req.getServiceName() + ")"));
        form.add(new JLabel("Current Status: " + req.getStatus().getLabel()));
        form.add(new JLabel("Next Status:"));
        form.add(statusBox);
        form.add(new JLabel("Officer Remarks:"));
        form.add(remarksField);
        form.add(new JLabel("Claimed By (Required if releasing):"));
        form.add(claimedByField);
        form.add(new JLabel("Official Receipt # (If releasing):"));
        form.add(orNumberField);

        int res = JOptionPane.showConfirmDialog(this, form, "Update Request Status", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                RequestStatus next = (RequestStatus) statusBox.getSelectedItem();
                if (next == null) {
                    return;
                }
                manager.transitionRequestStatus(
                        reqId,
                        next,
                        remarksField.getText(),
                        claimedByField.getText(),
                        orNumberField.getText()
                );
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Status updated to " + next.getLabel() + "!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openRequestDetailsDialog() {
        int row = requestsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a service request from the table first.");
            return;
        }

        String reqId = (String) requestsTableModel.getValueAt(row, 0);
        ServiceRequest req = manager.getRequestById(reqId);
        if (req == null) {
            JOptionPane.showMessageDialog(this, "Selected service request could not be found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String notes = (req.getNotes() != null && !req.getNotes().isEmpty()) ? req.getNotes() : "None";
        StringBuilder sb = new StringBuilder();
        sb.append("Reference #: ").append(req.getReferenceNumber()).append("\n");
        sb.append("Service: ").append(req.getServiceName()).append("\n");
        sb.append("Status: ").append(req.getStatus().getLabel()).append("\n");
        sb.append("Purpose: ").append(req.getPurpose()).append("\n");
        sb.append("Notes: ").append(notes).append("\n\n");
        sb.append("--- STATUS HISTORY ---\n");
        for (StatusLogEntry log : req.getStatusHistory()) {
            String remarks = (log.getRemarks() != null) ? log.getRemarks() : "";
            sb.append("• [").append(log.getStatus().getLabel()).append("] ")
                    .append(log.getOfficerName()).append(": ")
                    .append(remarks).append("\n");
        }
        if (req.getReleaseRecord() != null) {
            ReleaseRecord rel = req.getReleaseRecord();
            sb.append("\n--- RELEASE RECORD ---\n");
            sb.append("Release #: ").append(rel.getReleaseNumber()).append("\n");
            sb.append("Claimed By: ").append(rel.getClaimedBy()).append("\n");
            sb.append("OR Number: ").append(rel.getOrNumber()).append("\n");
        }

        JTextArea area = new JTextArea(sb.toString(), 16, 45);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Request Audit Trail", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openRegisterCitizenDialog() {
        JTextField fName = new JTextField();
        JTextField mName = new JTextField();
        JTextField lName = new JTextField();
        JTextField bDate = new JTextField("1995-01-01");
        JTextField contact = new JTextField();
        JTextField email = new JTextField();
        JTextField address = new JTextField();
        JTextField district = new JTextField("District 1 - Poblacion");
        JTextField idType = new JTextField("National ID");
        JTextField idNumber = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("First Name:")); form.add(fName);
        form.add(new JLabel("Middle Name:")); form.add(mName);
        form.add(new JLabel("Last Name:")); form.add(lName);
        form.add(new JLabel("Birth Date (YYYY-MM-DD):")); form.add(bDate);
        form.add(new JLabel("Contact Number:")); form.add(contact);
        form.add(new JLabel("Email:")); form.add(email);
        form.add(new JLabel("Street Address:")); form.add(address);
        form.add(new JLabel("District / Barangay:")); form.add(district);
        form.add(new JLabel("Valid ID Type:")); form.add(idType);
        form.add(new JLabel("ID Number:*")); form.add(idNumber);

        int res = JOptionPane.showConfirmDialog(this, form, "Register Walk-In Citizen", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Citizen created = manager.registerCitizen(
                        fName.getText(), mName.getText(), lName.getText(),
                        bDate.getText(), contact.getText(), email.getText(),
                        address.getText(), district.getText(), idType.getText(), idNumber.getText()
                );
                refreshAllData();
                JOptionPane.showMessageDialog(this, "Registered " + created.getFullName() + " (" + created.getCitizenCode() + ")");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}