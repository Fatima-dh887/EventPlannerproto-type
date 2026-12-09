package server;

import common.Request;
import common.Response;
import entity.Supplier;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class EventPlannerServer extends AbstractServer {

    private final DataBase db;

    public EventPlannerServer(int port) {
        super(port);
        this.db = new DataBase();
    }

    @Override
    protected void handleMessageFromClient(
            Object msg, ConnectionToClient client) {

        Response response;

        try {
            if (!(msg instanceof Request request)) {
                response = error("Invalid request object.");

            } else if (request.getType() == null) {
                response = error("Invalid request type.");

            } else {
                System.out.println("Request received: "
                        + request.getType());

                switch (request.getType()) {

                    case GET_SUPPLIERS:
                        response = handleGetSuppliers();
                        break;

                    case UPDATE_SUPPLIER:
                        response = handleUpdateSupplier(request);
                        break;

                    default:
                        response = error("Unknown request.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Database error: "
                    + e.getMessage());

            response = error("Database operation failed.");
        }

        try {
            client.sendToClient(response);

        } catch (IOException e) {
            System.err.println(
                    "Error sending response to client: "
                            + e.getMessage());
        }
    }

    private Response handleGetSuppliers()
            throws SQLException {

        List<Supplier> suppliers = db.getAllSuppliers();

        System.out.println("Sent " + suppliers.size()
                + " suppliers to client.");

        return new Response(
                true,
                "Suppliers retrieved successfully.",
                suppliers
        );
    }

    private Response handleUpdateSupplier(Request request)
            throws SQLException {

        int id = request.getSupplierId();

        String phone = request.getPhone() == null
                ? null : request.getPhone().trim();

        String email = request.getEmail() == null
                ? null : request.getEmail().trim();

        if (!SupplierValidator.isValidId(id)) {
            return error("Invalid supplier ID.");
        }

        if (!SupplierValidator.isValidPhone(phone)) {
            return error("Invalid phone number.");
        }

        if (!SupplierValidator.isValidEmail(email)) {
            return error("Invalid email address.");
        }

        boolean updated =
                db.updateSupplierContact(id, phone, email);

        if (!updated) {
            return error("Supplier not found.");
        }

        List<Supplier> suppliers = db.getAllSuppliers();

        System.out.println("Supplier " + id
                + " updated successfully.");

        return new Response(
                true,
                "Supplier updated successfully.",
                suppliers
        );
    }

    private Response error(String message) {
        System.err.println(message);

        return new Response(
                false,
                message,
                List.of()
        );
    }

    @Override
    protected void serverStarted() {
        System.out.println("Server is listening on port "
                + getPort());
    }

    @Override
    protected void serverStopped() {
        System.out.println("Server stopped.");
    }
}