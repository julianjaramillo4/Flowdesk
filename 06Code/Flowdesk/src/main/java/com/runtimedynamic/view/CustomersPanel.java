package com.runtimedynamic.view;

import com.runtimedynamic.controller.CustomerController;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.PersistenceException;
import com.runtimedynamic.models.ValidationException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class CustomersPanel extends AbstractViewPanel {

    public static final String VIEW_KEY = "CUSTOMERS";

    private final CustomerController customerController;

    private final JLabel kpiTotalValue;
    private final JLabel kpiBirthDateValue;
    private final JLabel kpiVisibleValue;

    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable customerTable;

    private final JLabel formModeLabel;
    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField idNumberField;
    private final JTextField phoneField;
    private final JTextField addressField;
    private final JTextField birthDateField;

    private final BrandTheme.StyledButton saveButton;
    private final BrandTheme.StyledButton updateButton;
    private final BrandTheme.StyledButton deleteButton;
    private final BrandTheme.StyledButton clearButton;

    private final JPanel deleteConfirmBar;
    private final JLabel deleteConfirmLabel;

    private List<Customer> displayedCustomers = new ArrayList<>();
    private String selectedCustomerId;
    private String pendingDeleteId;

    public CustomersPanel(CustomerController customerController) {
        this.customerController = customerController;

        setLayout(new BorderLayout(0, BrandTheme.SPACE_SM));
        setBackground(BrandTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setBackground(BrandTheme.BACKGROUND);

        JPanel headerRow = new JPanel(new BorderLayout(16, 0));
        headerRow.setBackground(BrandTheme.BACKGROUND);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setBackground(BrandTheme.BACKGROUND);

        JLabel titleLabel = new JLabel("Clientes");
        titleLabel.setFont(BrandTheme.FONT_DISPLAY);
        titleLabel.setForeground(BrandTheme.PRIMARY);
        titleGroup.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Directorio de clientes de Imprenta Tumbaco");
        subtitleLabel.setFont(BrandTheme.FONT_BODY);
        subtitleLabel.setForeground(BrandTheme.TEXT_MUTED);
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(subtitleLabel);

        headerRow.add(titleGroup, BorderLayout.WEST);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        headerActions.setBackground(BrandTheme.BACKGROUND);

        BrandTheme.StyledButton consumidorFinalButton =
                BrandTheme.createButton("Consumidor Final", BrandTheme.ButtonVariant.SECONDARY);
        consumidorFinalButton.setPreferredSize(new Dimension(164, 38));
        consumidorFinalButton.addActionListener(event -> handleCreateConsumidorFinal());
        headerActions.add(consumidorFinalButton);

        BrandTheme.StyledButton refreshButton =
                BrandTheme.createButton("Actualizar", BrandTheme.ButtonVariant.SECONDARY);
        refreshButton.setPreferredSize(new Dimension(120, 38));
        refreshButton.addActionListener(event -> loadCustomersAsync(""));
        headerActions.add(refreshButton);

        headerRow.add(headerActions, BorderLayout.EAST);
        topStack.add(headerRow);
        topStack.add(Box.createVerticalStrut(16));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiGrid.setBackground(BrandTheme.BACKGROUND);
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        kpiTotalValue = new JLabel("0");
        kpiBirthDateValue = new JLabel("0");
        kpiVisibleValue = new JLabel("0");

        kpiGrid.add(createKpiCard("Total de Clientes", kpiTotalValue, BrandTheme.PRIMARY));
        kpiGrid.add(
                createKpiCard("Con Fecha de Nacimiento", kpiBirthDateValue, BrandTheme.ACCENT_CYAN));
        kpiGrid.add(createKpiCard("Resultados", kpiVisibleValue, BrandTheme.ACCENT_MAGENTA));

        topStack.add(kpiGrid);
        topStack.add(Box.createVerticalStrut(12));

        JPanel statusBanner = getStatusBanner();
        statusBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        topStack.add(statusBanner);

        deleteConfirmBar = new JPanel(new BorderLayout(12, 0));
        deleteConfirmBar.setBackground(BrandTheme.WARNING_BG);
        deleteConfirmBar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BrandTheme.WARNING, 1),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        deleteConfirmBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        deleteConfirmBar.setVisible(false);

        deleteConfirmLabel = new JLabel();
        deleteConfirmLabel.setFont(BrandTheme.FONT_LABEL);
        deleteConfirmLabel.setForeground(BrandTheme.CHARCOAL);
        deleteConfirmBar.add(deleteConfirmLabel, BorderLayout.CENTER);

        JPanel confirmActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        confirmActions.setOpaque(false);

        BrandTheme.StyledButton confirmDeleteBtn =
                BrandTheme.createButton("Si, eliminar", BrandTheme.ButtonVariant.DANGER);
        confirmDeleteBtn.setPreferredSize(new Dimension(118, 32));
        confirmDeleteBtn.addActionListener(event -> executeConfirmedDelete());
        confirmActions.add(confirmDeleteBtn);

        BrandTheme.StyledButton cancelDeleteBtn =
                BrandTheme.createButton("Cancelar", BrandTheme.ButtonVariant.SECONDARY);
        cancelDeleteBtn.setPreferredSize(new Dimension(104, 32));
        cancelDeleteBtn.addActionListener(event -> hideDeleteConfirmation());
        confirmActions.add(cancelDeleteBtn);

        deleteConfirmBar.add(confirmActions, BorderLayout.EAST);
        topStack.add(Box.createVerticalStrut(6));
        topStack.add(deleteConfirmBar);

        add(topStack, BorderLayout.NORTH);

        JPanel mainSplit = new JPanel(new BorderLayout(20, 0));
        mainSplit.setBackground(BrandTheme.BACKGROUND);

        JPanel tableCard = new JPanel(new BorderLayout(0, 12));
        tableCard.setBackground(BrandTheme.SURFACE);
        tableCard.setBorder(BrandTheme.createCompactCardBorder());

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(BrandTheme.SURFACE);

        JLabel searchHint = new JLabel("Buscar por nombre, cedula, telefono o codigo:");
        searchHint.setFont(BrandTheme.FONT_LABEL);
        searchHint.setForeground(BrandTheme.TEXT_PRIMARY);
        searchBar.add(searchHint, BorderLayout.NORTH);

        JPanel searchInputRow = new JPanel(new BorderLayout(8, 0));
        searchInputRow.setBackground(BrandTheme.SURFACE);
        searchInputRow.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        searchField = new JTextField();
        BrandTheme.styleTextField(searchField);
        searchField.addActionListener(event -> handleSearch());
        searchInputRow.add(searchField, BorderLayout.CENTER);

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBtns.setBackground(BrandTheme.SURFACE);

        BrandTheme.StyledButton findButton =
                BrandTheme.createButton("Buscar", BrandTheme.ButtonVariant.PRIMARY);
        findButton.setPreferredSize(new Dimension(100, 40));
        findButton.addActionListener(event -> handleSearch());
        searchBtns.add(findButton);

        BrandTheme.StyledButton showAllButton =
                BrandTheme.createButton("Ver Todos", BrandTheme.ButtonVariant.SECONDARY);
        showAllButton.setPreferredSize(new Dimension(108, 40));
        showAllButton.addActionListener(
                event -> {
                    searchField.setText("");
                    loadCustomersAsync("");
                });
        searchBtns.add(showAllButton);

        searchInputRow.add(searchBtns, BorderLayout.EAST);
        searchBar.add(searchInputRow, BorderLayout.CENTER);
        tableCard.add(searchBar, BorderLayout.NORTH);

        String[] columns = {"Codigo", "Nombre", "Cedula", "Telefono", "Direccion", "Edad"};
        tableModel =
                new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        customerTable = new JTable(tableModel);
        configureTable();

        JScrollPane tableScroll = new JScrollPane(customerTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER, 1));
        tableScroll.getViewport().setBackground(BrandTheme.SURFACE);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        mainSplit.add(tableCard, BorderLayout.CENTER);

        JPanel formCard = new JPanel(new BorderLayout());
        formCard.setBackground(BrandTheme.SURFACE);
        formCard.setBorder(BrandTheme.createCompactCardBorder());
        formCard.setPreferredSize(new Dimension(356, 480));

        JPanel formFields = new JPanel();
        formFields.setLayout(new BoxLayout(formFields, BoxLayout.Y_AXIS));
        formFields.setBackground(BrandTheme.SURFACE);

        formModeLabel = new JLabel("Registrar Cliente");
        formModeLabel.setFont(BrandTheme.FONT_TITLE);
        formModeLabel.setForeground(BrandTheme.PRIMARY);
        formModeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formFields.add(formModeLabel);

        JLabel formHelper = new JLabel("Haz clic en un cliente de la lista para editarlo");
        formHelper.setFont(BrandTheme.FONT_SMALL);
        formHelper.setForeground(BrandTheme.TEXT_MUTED);
        formHelper.setAlignmentX(Component.LEFT_ALIGNMENT);
        formFields.add(Box.createVerticalStrut(4));
        formFields.add(formHelper);
        formFields.add(Box.createVerticalStrut(14));

        idField = addFormInput(formFields, "Codigo", false);
        idField.setEditable(false);
        idField.setBackground(BrandTheme.SURFACE_ALT);
        idField.setText("Automatico");

        nameField = addFormInput(formFields, "Nombre completo", true);
        idNumberField = addFormInput(formFields, "Cedula (10 digitos)", true);
        phoneField = addFormInput(formFields, "Telefono (10 a 12 digitos)", true);
        addressField = addFormInput(formFields, "Direccion", true);
        birthDateField = addFormInput(formFields, "Fecha de nacimiento (AAAA-MM-DD)", false);

        JScrollPane formScroll = new JScrollPane(formFields);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(BrandTheme.SURFACE);
        formCard.add(formScroll, BorderLayout.CENTER);

        JPanel formActions = new JPanel(new GridLayout(2, 2, 8, 8));
        formActions.setBackground(BrandTheme.SURFACE);
        formActions.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        saveButton = BrandTheme.createButton("Guardar", BrandTheme.ButtonVariant.PRIMARY);
        saveButton.addActionListener(event -> handleCreate());

        updateButton = BrandTheme.createButton("Actualizar", BrandTheme.ButtonVariant.PRIMARY);
        updateButton.setEnabled(false);
        updateButton.addActionListener(event -> handleUpdate());

        deleteButton = BrandTheme.createButton("Eliminar", BrandTheme.ButtonVariant.DANGER);
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(event -> requestDeleteConfirmation());

        clearButton = BrandTheme.createButton("Limpiar", BrandTheme.ButtonVariant.SECONDARY);
        clearButton.addActionListener(event -> resetForm());

        formActions.add(saveButton);
        formActions.add(updateButton);
        formActions.add(deleteButton);
        formActions.add(clearButton);

        formCard.add(formActions, BorderLayout.SOUTH);
        mainSplit.add(formCard, BorderLayout.EAST);

        add(mainSplit, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BrandTheme.SURFACE);
        card.setBorder(BorderFactory.createLineBorder(BrandTheme.BORDER, 1));

        JPanel topAccent = new JPanel();
        topAccent.setBackground(accentColor);
        topAccent.setPreferredSize(new Dimension(10, 4));
        card.add(topAccent, BorderLayout.NORTH);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(BrandTheme.SURFACE);
        inner.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(BrandTheme.FONT_SMALL);
        titleLbl.setForeground(BrandTheme.TEXT_MUTED);
        inner.add(titleLbl);
        inner.add(Box.createVerticalStrut(6));

        valueLabel.setFont(BrandTheme.FONT_KPI);
        valueLabel.setForeground(BrandTheme.TEXT_PRIMARY);
        inner.add(valueLabel);

        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private JTextField addFormInput(JPanel parent, String labelText, boolean required) {
        parent.add(BrandTheme.createFieldLabel(labelText, required));
        parent.add(Box.createVerticalStrut(4));
        JTextField field = new JTextField();
        BrandTheme.styleTextField(field);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
        return field;
    }

    private void configureTable() {
        customerTable.setFont(BrandTheme.FONT_BODY);
        customerTable.setRowHeight(34);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setShowHorizontalLines(true);
        customerTable.setShowVerticalLines(false);
        customerTable.setGridColor(BrandTheme.BORDER);
        customerTable.setSelectionBackground(BrandTheme.PRIMARY_SOFT);
        customerTable.setSelectionForeground(BrandTheme.PRIMARY);
        customerTable.setFillsViewportHeight(true);

        JTableHeader header = customerTable.getTableHeader();
        header.setFont(BrandTheme.FONT_LABEL);
        header.setBackground(BrandTheme.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 40));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {
                        JLabel label =
                                (JLabel)
                                        super.getTableCellRendererComponent(
                                                table, value, isSelected, hasFocus, row, column);
                        label.setOpaque(true);
                        label.setBackground(BrandTheme.PRIMARY);
                        label.setForeground(Color.WHITE);
                        label.setFont(BrandTheme.FONT_LABEL);
                        label.setHorizontalAlignment(
                                column == 0 || column == 5
                                        ? SwingConstants.CENTER
                                        : SwingConstants.LEFT);
                        label.setBorder(
                                BorderFactory.createCompoundBorder(
                                        BorderFactory.createMatteBorder(
                                                0, 0, 2, 1, BrandTheme.PRIMARY_LIGHT),
                                        BorderFactory.createEmptyBorder(0, 10, 0, 10)));
                        return label;
                    }
                });

        DefaultTableCellRenderer stripedRenderer =
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {
                        Component c =
                                super.getTableCellRendererComponent(
                                        table, value, isSelected, hasFocus, row, column);
                        if (!isSelected) {
                            c.setBackground(
                                    row % 2 == 0 ? BrandTheme.SURFACE : BrandTheme.SURFACE_ALT);
                            c.setForeground(BrandTheme.TEXT_PRIMARY);
                        }
                        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                        setHorizontalAlignment(
                                column == 0 || column == 5
                                        ? SwingConstants.CENTER
                                        : SwingConstants.LEFT);
                        return c;
                    }
                };

        for (int i = 0; i < customerTable.getColumnCount(); i++) {
            customerTable.getColumnModel().getColumn(i).setCellRenderer(stripedRenderer);
        }

        customerTable.getColumnModel().getColumn(0).setPreferredWidth(72);
        customerTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        customerTable.getColumnModel().getColumn(2).setPreferredWidth(112);
        customerTable.getColumnModel().getColumn(3).setPreferredWidth(112);
        customerTable.getColumnModel().getColumn(4).setPreferredWidth(190);
        customerTable.getColumnModel().getColumn(5).setPreferredWidth(70);

        customerTable
                .getSelectionModel()
                .addListSelectionListener(
                        event -> {
                            if (!event.getValueIsAdjusting()) {
                                int row = customerTable.getSelectedRow();
                                if (row >= 0 && row < displayedCustomers.size()) {
                                    populateFormFromCustomer(displayedCustomers.get(row));
                                }
                            }
                        });
    }

    private void populateFormFromCustomer(Customer customer) {
        hideDeleteConfirmation();
        selectedCustomerId = customer.getCustomerId();
        formModeLabel.setText("Editar Cliente");
        idField.setText(customer.getCustomerId());
        nameField.setText(customer.getName());
        idNumberField.setText(customer.getIdNumber());
        phoneField.setText(customer.getPhone());
        addressField.setText(customer.getAddress());
        birthDateField.setText(customer.getBirthDate() == null ? "" : customer.getBirthDate());

        saveButton.setEnabled(false);
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    private void resetForm() {
        hideDeleteConfirmation();
        selectedCustomerId = null;
        customerTable.clearSelection();
        formModeLabel.setText("Registrar Cliente");
        idField.setText("Automatico");
        nameField.setText("");
        idNumberField.setText("");
        phoneField.setText("");
        addressField.setText("");
        birthDateField.setText("");

        saveButton.setEnabled(true);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        nameField.requestFocusInWindow();
    }

    private void handleSearch() {
        hideDeleteConfirmation();
        loadCustomersAsync(searchField.getText());
    }

    private void handleCreate() {
        clearStatus();
        hideDeleteConfirmation();
        try {
            Customer created =
                    customerController.createCustomer(
                            nameField.getText(),
                            phoneField.getText(),
                            idNumberField.getText(),
                            addressField.getText(),
                            birthDateField.getText());
            resetForm();
            loadCustomersAsync(searchField.getText());
            showSuccess("Cliente " + created.getName() + " guardado correctamente.");
        } catch (ValidationException | PersistenceException exception) {
            showError(exception.getMessage());
        }
    }

    private void handleUpdate() {
        if (selectedCustomerId == null) {
            showWarning("Selecciona un cliente de la lista para actualizar.");
            return;
        }
        clearStatus();
        hideDeleteConfirmation();
        try {
            Customer updated =
                    customerController.updateCustomer(
                            selectedCustomerId,
                            nameField.getText(),
                            phoneField.getText(),
                            idNumberField.getText(),
                            addressField.getText(),
                            birthDateField.getText());
            resetForm();
            loadCustomersAsync(searchField.getText());
            showSuccess("Datos de " + updated.getName() + " actualizados correctamente.");
        } catch (ValidationException | PersistenceException exception) {
            showError(exception.getMessage());
        }
    }

    private void requestDeleteConfirmation() {
        if (selectedCustomerId == null) {
            showWarning("Selecciona un cliente de la lista para eliminar.");
            return;
        }
        clearStatus();
        pendingDeleteId = selectedCustomerId;
        deleteConfirmLabel.setText(
                "Deseas eliminar a "
                        + nameField.getText().trim()
                        + "? Esta accion no se puede deshacer.");
        deleteConfirmBar.setVisible(true);
        revalidate();
        repaint();
    }

    private void executeConfirmedDelete() {
        if (pendingDeleteId == null) {
            return;
        }
        String targetId = pendingDeleteId;
        hideDeleteConfirmation();
        try {
            boolean deleted = customerController.deleteCustomer(targetId);
            resetForm();
            loadCustomersAsync(searchField.getText());
            if (deleted) {
                showSuccess("Cliente eliminado correctamente.");
            } else {
                showWarning("No se encontro el cliente seleccionado.");
            }
        } catch (ValidationException | PersistenceException exception) {
            showError(exception.getMessage());
        }
    }

    private void hideDeleteConfirmation() {
        pendingDeleteId = null;
        deleteConfirmBar.setVisible(false);
    }

    private void handleCreateConsumidorFinal() {
        clearStatus();
        hideDeleteConfirmation();
        try {
            customerController.createConsumidorFinal();
            loadCustomersAsync("");
            showSuccess("Consumidor Final registrado correctamente.");
        } catch (ValidationException | PersistenceException exception) {
            showError(exception.getMessage());
        }
    }

    private void loadCustomersAsync(String query) {
        SwingWorker<List<Customer>, Void> worker =
                new SwingWorker<>() {
                    private int totalCount;
                    private int birthCount;

                    @Override
                    protected List<Customer> doInBackground() {
                        List<Customer> all = customerController.getAllCustomers();
                        totalCount = all.size();
                        birthCount = 0;
                        for (Customer c : all) {
                            if (c.getBirthDate() != null && !c.getBirthDate().isBlank()) {
                                birthCount++;
                            }
                        }
                        if (query == null || query.isBlank()) {
                            return all;
                        }
                        return customerController.searchCustomers(query);
                    }

                    @Override
                    protected void done() {
                        try {
                            displayedCustomers = get();
                            tableModel.setRowCount(0);
                            for (Customer customer : displayedCustomers) {
                                int age = customer.getAge();
                                String ageText = age < 0 ? "N/D" : age + " a.";
                                tableModel.addRow(
                                        new Object[] {
                                            customer.getCustomerId(),
                                            customer.getName(),
                                            customer.getIdNumber(),
                                            customer.getPhone(),
                                            customer.getAddress(),
                                            ageText
                                        });
                            }
                            kpiTotalValue.setText(String.valueOf(totalCount));
                            kpiBirthDateValue.setText(String.valueOf(birthCount));
                            kpiVisibleValue.setText(String.valueOf(displayedCustomers.size()));
                        } catch (Exception exception) {
                            showError("No se pudo cargar la lista de clientes.");
                        }
                    }
                };
        worker.execute();
    }

    @Override
    public void refreshData() {
        clearStatus();
        resetForm();
        loadCustomersAsync("");
    }

    @Override
    public String getViewKey() {
        return VIEW_KEY;
    }

    @Override
    public String getViewTitle() {
        return "Clientes";
    }
}
