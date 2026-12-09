package client.gui;

import common.Request;
import common.Response;
import entity.Supplier;
import ocsf.client.AbstractClient;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/** OCSF adapter for the JavaFX prototype. Does not modify the working console client. */
public class SupplierGuiClient extends AbstractClient {
    private volatile Consumer<List<Supplier>> suppliersListener = suppliers -> {};
    private volatile Consumer<String> statusListener = status -> {};
    private volatile Consumer<String> errorListener = error -> {};

    public SupplierGuiClient(String host, int port) {
        super(host, port);
    }

    public void setSuppliersListener(Consumer<List<Supplier>> listener) {
        this.suppliersListener = listener;
    }

    public void setStatusListener(Consumer<String> listener) {
        this.statusListener = listener;
    }

    public void setErrorListener(Consumer<String> listener) {
        this.errorListener = listener;
    }

    public void getSuppliers() throws IOException {
        sendToServer(new Request(Request.Type.GET_SUPPLIERS));
    }

    public void updateSupplier(int id, String phone, String email) throws IOException {
        sendToServer(new Request(Request.Type.UPDATE_SUPPLIER, id, phone, email));
    }

    @Override
    protected void handleMessageFromServer(Object message) {
        if (!(message instanceof Response response)) {
            errorListener.accept("Unexpected server response type.");
            return;
        }
        if (!response.isSuccess()) {
            errorListener.accept(response.getMessage());
            return;
        }
        statusListener.accept(response.getMessage());
        if (response.getSuppliers() != null) {
            suppliersListener.accept(response.getSuppliers());
        }
    }

    @Override
    protected void connectionEstablished() {
        statusListener.accept("Connected to server.");
    }

    @Override
    protected void connectionClosed() {
        statusListener.accept("Connection closed.");
    }

    @Override
    protected void connectionException(Exception e) {
        errorListener.accept("Connection error: " + e.getMessage());
    }
}
