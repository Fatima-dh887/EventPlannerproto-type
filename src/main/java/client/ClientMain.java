package client;

import java.io.IOException;

public class ClientMain {

    public static void main(String[] args) {

        String host = "localhost";
        int port = 5555;

        EventPlannerClient client =
                new EventPlannerClient(host, port);

        try {
            client.openConnection();
            client.sendToServer("GET_ALL_SUPPLIERS");
        } catch (IOException e) {
            System.err.println("Failed to connect or send message.");
            e.printStackTrace();
        }
    }
}
