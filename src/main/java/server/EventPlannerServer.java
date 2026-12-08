
package server;

import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import entity.Supplier;

public class EventPlannerServer extends AbstractServer {

    private final DataBase db;

    public EventPlannerServer(int port) {
        super(port);
        this.db = new DataBase();
    }

    @Override
    protected void handleMessageFromClient(
            Object msg, ConnectionToClient client) {

        System.out.println("Message received: " + msg);

        try {
            if ("GET_ALL_SUPPLIERS".equals(msg)) {

                List<Supplier> suppliers = db.getAllSuppliers();

                client.sendToClient(suppliers);

                System.out.println("Sent " + suppliers.size()
                        + " suppliers to client.");

            } else if (msg instanceof String request
                    && request.startsWith("UPDATE_SUPPLIER;")) {

                String[] parts = request.split(";", -1);

                if (parts.length != 4) {
                    client.sendToClient("ERROR: Invalid request format.");
                    return;
                }


                int id = Integer.parseInt(parts[1]);
                String phone = parts[2].trim();
                String email = parts[3].trim();


                if (!SupplierValidator.isValidId(id)) {
                    System.err.println("Request rejected: Invalid supplier ID.");
                    client.sendToClient("ERROR: Invalid supplier ID.");
                    return;
                }

                if (!SupplierValidator.isValidPhone(phone)) {
                    System.err.println("Request rejected: Invalid phone number.");
                    client.sendToClient("ERROR: Invalid phone number.");
                    return;
                }

                if (!SupplierValidator.isValidEmail(email)) {
                    System.err.println("Request rejected: Invalid email address.");
                    client.sendToClient("ERROR: Invalid email address.");
                    return;
                }



                boolean updated =
                        db.updateSupplierContact(id, phone, email);

                if (updated) {

                    client.sendToClient(db.getAllSuppliers());

                    System.out.println("Supplier " + id
                            + " updated successfully.");

                } else {
                    System.err.println("Request rejected: Supplier "
                            + id + " not found.");
                    client.sendToClient("ERROR: Supplier not found.");
                }

            } else {
                client.sendToClient("ERROR: Unknown request.");
            }

        } catch (SQLException e) {

            System.err.println("Database error: " + e.getMessage());

            try {
                client.sendToClient("ERROR: Database operation failed.");
            } catch (IOException ex) {
                System.err.println("Error sending response to client.");
            }

        } catch (NumberFormatException e) {

            try {
                client.sendToClient("ERROR: Invalid supplier ID.");
            } catch (IOException ex) {
                System.err.println("Error sending response to client.");
            }

        } catch (IOException e) {

            System.err.println("Error sending response to client.");
        }
    }


    @Override
    protected void serverStarted() {
        System.out.println("Server is listening on port " + getPort());
    }

    @Override
    protected void serverStopped() {
        System.out.println("Server stopped.");
    }
}
