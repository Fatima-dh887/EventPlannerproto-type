package client;

import ocsf.client.AbstractClient;

public class EventPlannerClient extends AbstractClient {

    public EventPlannerClient(String host, int port) {
        super(host, port);
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        System.out.println("Message from server: " + msg);
    }

    @Override
    protected void connectionEstablished() {
        System.out.println("Connected to server successfully.");
    }

    @Override
    protected void connectionClosed() {
        System.out.println("Connection closed.");
    }

    @Override
    protected void connectionException(Exception exception) {
        System.err.println("Connection error: "
                + exception.getMessage());
    }
}
