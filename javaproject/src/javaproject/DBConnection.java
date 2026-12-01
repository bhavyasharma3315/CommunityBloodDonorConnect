
package javaproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {

    private static final String URL = "jdbc:sqlite:BloodDonor.db";

    public static Connection getConnection() throws SQLException {

        Connection con = DriverManager.getConnection(URL);

        try (Statement stmt = con.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }

        return con;
    }

    public static void initializeDatabase() {

        try (Connection con = getConnection();
             Statement stmt = con.createStatement()) {

            String donorTable =
                "CREATE TABLE IF NOT EXISTS Donor (" +
                "donorId INTEGER PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "bloodGroup TEXT NOT NULL, " +
                "age INTEGER NOT NULL, " +
                "contact TEXT NOT NULL, " +
                "lastDonationDate TEXT)";

            String requestTable =
                "CREATE TABLE IF NOT EXISTS BloodRequest (" +
                "requestId INTEGER PRIMARY KEY, " +
                "patientName TEXT NOT NULL, " +
                "bloodGroup TEXT NOT NULL, " +
                "units INTEGER NOT NULL, " +
                "urgency TEXT NOT NULL, " +
                "fulfilledUnits INTEGER DEFAULT 0, " +
                "status TEXT DEFAULT 'PENDING')";

            String allocationTable =
                "CREATE TABLE IF NOT EXISTS Allocation (" +
                "allocationId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "donorId INTEGER NOT NULL, " +
                "requestId INTEGER NOT NULL, " +
                "response TEXT DEFAULT 'PENDING', " +
                "completed INTEGER DEFAULT 0, " +
                "FOREIGN KEY(donorId) REFERENCES Donor(donorId), " +
                "FOREIGN KEY(requestId) REFERENCES BloodRequest(requestId), " +
                "UNIQUE(donorId, requestId))";

            stmt.execute(donorTable);
            stmt.execute(requestTable);
            stmt.execute(allocationTable);

            System.out.println("Database connected successfully!");

        } catch (SQLException e) {

            System.out.println("Database Error: " + e.getMessage());
        }
    }
}
