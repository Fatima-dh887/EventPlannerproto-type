
package server;

import entity.Supplier;
import java.sql.SQLException;
import java.util.List;

public class DatabaseTest {

    public static void main(String[] args) {

        DataBase db = new DataBase();

        try {
            System.out.println("Testing database connection...");

            List<Supplier> suppliers = db.getAllSuppliers();

            System.out.println("Database connection successful.");
            System.out.println("Number of suppliers: " + suppliers.size());

        } catch (SQLException e) {
            System.err.println("Database test failed: " + e.getMessage());
        }
    }
}
