package server;

import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;
import java.io.IOException;

public class EventPlannerServer extends AbstractServer {

    public EventPlannerServer(int port) {
        super(port);
    }

    @Override
    protected void handleMessageFromClient(
            Object msg, ConnectionToClient client) {

        System.out.println("Message received: " + msg);

        try {
            client.sendToClient("Server received: " + msg);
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
