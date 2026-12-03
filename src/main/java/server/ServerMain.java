package server;

import java.io.IOException;

public class ServerMain {

    public static void main(String[] args) {

        int port = 5555;

        EventPlannerServer server =
                new EventPlannerServer(port);

        try {
            server.listen();
        } catch (IOException e) {
            System.err.println("Failed to start server.");
            e.printStackTrace();
        }
    }
}
