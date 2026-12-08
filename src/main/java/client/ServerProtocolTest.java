package client;

import common.Request;
import common.Response;
import entity.Supplier;
import ocsf.client.AbstractClient;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ServerProtocolTest extends AbstractClient {

    private final LinkedBlockingQueue<Object> responses =
            new LinkedBlockingQueue<>();

    public ServerProtocolTest() {
        super("localhost", 5555);
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        responses.offer(msg);
    }

    private Response sendRequest(Object request)
            throws Exception {

        sendToServer(request);

        Object result = responses.poll(10, TimeUnit.SECONDS);

        if (!(result instanceof Response response)) {
            throw new Exception("No valid Response received.");
        }

        System.out.println("Success: " + response.isSuccess());
        System.out.println("Message: " + response.getMessage());

        return response;
    }

    public static void main(String[] args) throws Exception {

        ServerProtocolTest client = new ServerProtocolTest();
        client.openConnection();

        try {
            // Test 1: Get suppliers
            System.out.println("\n--- TEST 1: GET_SUPPLIERS ---");

            Response response = client.sendRequest(
                    new Request(Request.Type.GET_SUPPLIERS));

            if (!response.isSuccess()) {
                throw new Exception("GET_SUPPLIERS failed.");
            }

            for (Supplier s : response.getSuppliers()) {
                System.out.println(
                        s.getId() + " | "
                                + s.getName() + " | "
                                + s.getPhone() + " | "
                                + s.getEmail());
            }

            // Test 2: Update supplier
            System.out.println("\n--- TEST 2: UPDATE_SUPPLIER ---");

            client.sendRequest(new Request(
                    Request.Type.UPDATE_SUPPLIER,
                    1,
                    "0509999999",
                    "updated@example.com"));

            // Test 3: Invalid supplier ID
            System.out.println("\n--- TEST 3: INVALID ID ---");

            client.sendRequest(new Request(
                    Request.Type.UPDATE_SUPPLIER,
                    -1,
                    "0509999999",
                    "test@example.com"));

            // Test 4: Invalid email
            System.out.println("\n--- TEST 4: INVALID EMAIL ---");

            client.sendRequest(new Request(
                    Request.Type.UPDATE_SUPPLIER,
                    1,
                    "0509999999",
                    "invalid-email"));

            // Test 5: Invalid request object
            System.out.println("\n--- TEST 5: INVALID REQUEST ---");

            client.sendRequest("INVALID_REQUEST");

        } finally {
            client.closeConnection();
        }
    }
}