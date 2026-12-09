
package client;

import common.Request;
import common.Response;
import entity.Supplier;
import ocsf.client.AbstractClient;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class EventPlannerClient extends AbstractClient {

    private volatile Consumer<List<Supplier>> suppliersListener;
    private volatile Consumer<String> errorListener;
    private volatile Consumer<String> statusListener;

    public EventPlannerClient(String host, int port) {
        super(host, port);
    }

    public void setSuppliersListener(
            Consumer<List<Supplier>> listener) {
        suppliersListener = listener;
    }

    public void setErrorListener(
            Consumer<String> listener) {
        errorListener = listener;
    }

    public void setStatusListener(
            Consumer<String> listener) {
        statusListener = listener;
    }

    public void getSuppliers() throws IOException {
        sendToServer(new Request(
                Request.Type.GET_SUPPLIERS));
    }

    public void updateSupplier(
            int id, String phone, String email)
            throws IOException {

        sendToServer(new Request(
                Request.Type.UPDATE_SUPPLIER,
                id,
                phone,
                email
        ));
    }

    public void updateSupplier(Supplier supplier)
            throws IOException {

        if (supplier == null) {
            throw new IllegalArgumentException(
                    "Supplier cannot be null");
        }

        updateSupplier(
                supplier.getId(),
                supplier.getPhone(),
                supplier.getEmail());
    }

    @Override
    protected void handleMessageFromServer(Object msg) {

        if (!(msg instanceof Response response)) {
            reportError("Unexpected server response.");
            return;
        }

        if (!response.isSuccess()) {
            reportError(response.getMessage());
            return;
        }

        reportStatus(response.getMessage());

        List<Supplier> suppliers = response.getSuppliers();

        if (suppliers != null) {
            Consumer<List<Supplier>> listener =
                    suppliersListener;

            if (listener != null) {
                listener.accept(suppliers);
            } else {
                System.out.println(
                        "Received " + suppliers.size()
                                + " suppliers.");
            }
        }
    }

    private void reportError(String message) {
        Consumer<String> listener = errorListener;
        if (listener != null) {
            listener.accept(message);
        } else {
            System.err.println(message);
        }
    }

    private void reportStatus(String message) {
        Consumer<String> listener = statusListener;
        if (listener != null) {
            listener.accept(message);
        } else {
            System.out.println(message);
        }
    }

    @Override
    protected void connectionEstablished() {
        reportStatus("Connected to server successfully.");
    }

    @Override
    protected void connectionClosed() {
        reportStatus("Connection closed.");
    }

    @Override
    protected void connectionException(Exception exception) {
        reportError("Connection error: "
                + exception.getMessage());
    }
}
