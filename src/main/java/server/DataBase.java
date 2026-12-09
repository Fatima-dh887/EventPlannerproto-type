
package server;

import entity.Supplier;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DataBase {

    private final String url =
            "jdbc:mysql://127.0.0.1:3306/eventplanner_proto"
                    + "?sslMode=PREFERRED&serverTimezone=UTC";

    private String user = "eventplanner_app";

    private final String password = System.getenv("DB_PASSWORD");


    public List<Supplier> getAllSuppliers() throws SQLException {

        List<Supplier> list = new ArrayList<>();

        String query = "SELECT id, name, service_type, phone, email FROM suppliers ORDER BY id";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Supplier s = new Supplier(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("service_type"),
                        rs.getString("phone"),
                        rs.getString("email")
                );

                list.add(s);
            }
        }

        return list;
    }


    public boolean updateSupplierContact(int id, String phone,
                                         String email) throws SQLException {

        String query = "UPDATE suppliers SET phone = ?, email = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, phone);
            stmt.setString(2, email);
            stmt.setInt(3, id);

            int rows = stmt.executeUpdate();

            return rows > 0;
        }
    }

}
