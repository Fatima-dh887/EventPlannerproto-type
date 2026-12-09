package client.gui;

import entity.Supplier;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.List;

public class SupplierController {
    @FXML private TableView<Supplier> supplierTable;
    @FXML private TableColumn<Supplier, Integer> idColumn;
    @FXML private TableColumn<Supplier, String> nameColumn;
    @FXML private TableColumn<Supplier, String> serviceColumn;
    @FXML private TableColumn<Supplier, String> phoneColumn;
    @FXML private TableColumn<Supplier, String> emailColumn;
    @FXML private Label selectedSupplierLabel;
    @FXML private Label statusLabel;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private Button saveButton;
    @FXML private Button refreshButton;

    private final ObservableList<Supplier> rows = FXCollections.observableArrayList();
    private SupplierGuiClient client;
    private boolean pendingUpdate;

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getId()));
        nameColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));
        serviceColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getServiceType()));
        phoneColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getPhone()));
        emailColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getEmail()));
        supplierTable.setItems(rows);
        supplierTable.setPlaceholder(new Label("No suppliers loaded."));
        supplierTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) {
                selectedSupplierLabel.setText("Choose a supplier from the table");
                phoneField.clear();
                emailField.clear();
            } else {
                selectedSupplierLabel.setText(newValue.getName() + " (ID " + newValue.getId() + ")");
                phoneField.setText(newValue.getPhone());
                emailField.setText(newValue.getEmail());
            }
            updateControls();
        });
        updateControls();
    }

    public void connect(String host, int port) {
        client = new SupplierGuiClient(host, port);
        client.setSuppliersListener(suppliers -> Platform.runLater(() -> onSuppliersReceived(suppliers)));
        client.setStatusListener(status -> Platform.runLater(() -> statusLabel.setText(status)));
        client.setErrorListener(error -> Platform.runLater(() -> {
            pendingUpdate = false;
            statusLabel.setText("Error: " + error);
            updateControls();
        }));
        refreshButton.setDisable(true);
        statusLabel.setText("Connecting to " + host + ":" + port + " ...");
        Thread connector = new Thread(() -> {
            try {
                client.openConnection();
                client.getSuppliers();
                Platform.runLater(() -> refreshButton.setDisable(false));
            } catch (IOException e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Cannot connect: " + e.getMessage());
                    refreshButton.setDisable(true);
                    updateControls();
                });
            }
        }, "eventplanner-gui-connect");
        connector.setDaemon(true);
        connector.start();
    }

    private void onSuppliersReceived(List<Supplier> suppliers) {
        Integer previouslySelectedId = supplierTable.getSelectionModel().getSelectedItem() == null
                ? null : supplierTable.getSelectionModel().getSelectedItem().getId();
        rows.setAll(suppliers);
        if (previouslySelectedId != null) {
            for (Supplier supplier : suppliers) {
                if (supplier.getId() == previouslySelectedId) {
                    supplierTable.getSelectionModel().select(supplier);
                    break;
                }
            }
        }
        pendingUpdate = false;
        statusLabel.setText("Loaded " + suppliers.size() + " suppliers successfully.");
        updateControls();
    }

    @FXML
    private void onRefresh() {
        if (client == null || !client.isConnected()) {
            statusLabel.setText("Server is not connected.");
            return;
        }
        statusLabel.setText("Refreshing suppliers ...");
        try {
            client.getSuppliers();
        } catch (IOException e) {
            statusLabel.setText("Refresh failed: " + e.getMessage());
        }
    }

    @FXML
    private void onSave() {
        Supplier selected = supplierTable.getSelectionModel().getSelectedItem();
        if (selected == null || client == null || !client.isConnected()) {
            statusLabel.setText("Select a supplier and connect to the server first.");
            return;
        }
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        if (!phone.matches("[0-9+() -]{7,30}") || phone.replaceAll("[^0-9]", "").length() < 7) {
            statusLabel.setText("Enter a valid phone number (at least 7 digits).");
            return;
        }
        if (email.length() > 255 || !email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9][A-Za-z0-9.-]*\\.[A-Za-z]{2,}")) {
            statusLabel.setText("Enter a valid email address.");
            return;
        }
        pendingUpdate = true;
        updateControls();
        statusLabel.setText("Updating " + selected.getName() + " ...");
        try {
            client.updateSupplier(selected.getId(), phone, email);
        } catch (IOException e) {
            pendingUpdate = false;
            updateControls();
            statusLabel.setText("Update failed: " + e.getMessage());
        }
    }

    private void updateControls() {
        boolean selected = supplierTable.getSelectionModel().getSelectedItem() != null;
        boolean connected = client != null && client.isConnected();
        saveButton.setDisable(!selected || !connected || pendingUpdate);
        phoneField.setDisable(!selected || pendingUpdate);
        emailField.setDisable(!selected || pendingUpdate);
    }

    public void disconnect() {
        if (client != null && client.isConnected()) {
            try {
                client.closeConnection();
            } catch (IOException e) {
                System.err.println("Error closing client connection: " + e.getMessage());
            }
        }
    }
}
