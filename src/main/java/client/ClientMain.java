
package client;

import entity.Supplier;

import java.io.IOException;
import java.util.Scanner;

public class ClientMain {

    public static void main(String[] args) {

        EventPlannerClient client =
                new EventPlannerClient("localhost", 5555);

        client.setSuppliersListener(suppliers -> {

            System.out.println("\n--- SUPPLIERS ---");

            for (Supplier supplier : suppliers) {
                System.out.println(
                        supplier.getId() + " | "
                                + supplier.getName() + " | "
                                + supplier.getServiceType() + " | "
                                + supplier.getPhone() + " | "
                                + supplier.getEmail());
            }

            System.out.println("-----------------");
        });

        client.setStatusListener(System.out::println);
        client.setErrorListener(System.err::println);

        try {
            client.openConnection();
            client.getSuppliers();

            Scanner scanner = new Scanner(System.in);

            while (client.isConnected()) {

                System.out.print(
                        "\nCommands: list, update, exit > ");

                if (!scanner.hasNextLine()) {
                    break;
                }

                String command =
                        scanner.nextLine().trim();

                if (command.equalsIgnoreCase("exit")) {
                    break;
                }

                try {
                    if (command.equalsIgnoreCase("list")) {
                        client.getSuppliers();

                    } else if (command.equalsIgnoreCase("update")) {

                        System.out.print("Supplier ID: ");
                        int id = Integer.parseInt(
                                scanner.nextLine().trim());

                        System.out.print("New phone: ");
                        String phone = scanner.nextLine();

                        System.out.print("New email: ");
                        String email = scanner.nextLine();

                        client.updateSupplier(
                                id, phone, email);

                    } else {
                        System.out.println(
                                "Unknown command.");
                    }

                } catch (NumberFormatException e) {
                    System.err.println(
                            "Supplier ID must be a number.");

                } catch (IOException e) {
                    System.err.println(
                            "Request failed: " + e.getMessage());
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println(
                    "Connection failed: " + e.getMessage());

        } finally {
            try {
                if (client.isConnected()) {
                    client.closeConnection();
                }
            } catch (IOException e) {
                System.err.println(
                        "Error closing connection.");
            }
        }
    }
}
