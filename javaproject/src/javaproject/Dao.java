
package javaproject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class Dao {

    // 1. Register a new donor
    public void addDonor(Donor donor) throws SQLException {

        String sql = "INSERT INTO Donor VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, donor.getDonorId());
            ps.setString(2, donor.getName());
            ps.setString(3, donor.getBloodGroup());
            ps.setInt(4, donor.getAge());
            ps.setString(5, donor.getContact());

            if (donor.getLastDonationDate() == null) {
                ps.setString(6, null);
            } else {
                ps.setString(6, donor.getLastDonationDate().toString());
            }

            ps.executeUpdate();
        }
    }


    // 2. Get all registered donors
    public ArrayList<Donor> getAllDonors() throws SQLException {

        ArrayList<Donor> donors = new ArrayList<>();

        String sql = "SELECT * FROM Donor";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String date = rs.getString("lastDonationDate");
                LocalDate lastDate = null;

                if (date != null && !date.isEmpty()) {
                    lastDate = LocalDate.parse(date);
                }

                Donor donor = new Donor(
                    rs.getInt("donorId"),
                    rs.getString("name"),
                    rs.getString("bloodGroup"),
                    rs.getInt("age"),
                    rs.getString("contact"),
                    lastDate
                );

                donors.add(donor);
            }
        }

        return donors;
    }


    // 3. Find donor using donor ID
    public Donor findDonorById(int id) throws SQLException {

        String sql = "SELECT * FROM Donor WHERE donorId = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String date = rs.getString("lastDonationDate");
                    LocalDate lastDate = null;

                    if (date != null && !date.isEmpty()) {
                        lastDate = LocalDate.parse(date);
                    }

                    return new Donor(
                        rs.getInt("donorId"),
                        rs.getString("name"),
                        rs.getString("bloodGroup"),
                        rs.getInt("age"),
                        rs.getString("contact"),
                        lastDate
                    );
                }
            }
        }

        return null;
    }


    // 4. Create a blood request
    public void addRequest(BloodRequest request) throws SQLException {

        String sql = "INSERT INTO BloodRequest " +
            "(requestId, patientName, bloodGroup, units, urgency) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, request.getRequestId());
            ps.setString(2, request.getPatientName());
            ps.setString(3, request.getBloodGroup());
            ps.setInt(4, request.getUnits());
            ps.setString(5, request.getUrgency());

            ps.executeUpdate();
        }
    }


    // 5. Get all blood requests
    public ArrayList<BloodRequest> getAllRequests() throws SQLException {

        ArrayList<BloodRequest> requests = new ArrayList<>();

        String sql = "SELECT * FROM BloodRequest";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                BloodRequest request = new BloodRequest(
                    rs.getInt("requestId"),
                    rs.getString("patientName"),
                    rs.getString("bloodGroup"),
                    rs.getInt("units"),
                    rs.getString("urgency")
                );

                request.setFulfilledUnits(rs.getInt("fulfilledUnits"));
                request.setStatus(rs.getString("status"));

                requests.add(request);
            }
        }

        return requests;
    }


    // 6. Find request using request ID
    public BloodRequest findRequestById(int id) throws SQLException {

        String sql = "SELECT * FROM BloodRequest WHERE requestId = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    BloodRequest request = new BloodRequest(
                        rs.getInt("requestId"),
                        rs.getString("patientName"),
                        rs.getString("bloodGroup"),
                        rs.getInt("units"),
                        rs.getString("urgency")
                    );

                    request.setFulfilledUnits(rs.getInt("fulfilledUnits"));
                    request.setStatus(rs.getString("status"));

                    return request;
                }
            }
        }

        return null;
    }


    // 7. Add donor allocation
    public void addAllocation(Allocation allocation) throws SQLException {

        String sql = "INSERT INTO Allocation (donorId, requestId) " +
                     "VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, allocation.getDonorId());
            ps.setInt(2, allocation.getRequestId());

            ps.executeUpdate();
        }
    }


    // 8. Get all allocations
    public ArrayList<Allocation> getAllAllocations() throws SQLException {

        ArrayList<Allocation> allocations = new ArrayList<>();

        String sql = "SELECT * FROM Allocation";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Allocation allocation = new Allocation(
                    rs.getInt("allocationId"),
                    rs.getInt("donorId"),
                    rs.getInt("requestId")
                );

                allocation.setResponse(rs.getString("response"));
                allocation.setCompleted(rs.getInt("completed") == 1);

                allocations.add(allocation);
            }
        }

        return allocations;
    }


    // 9. Update donor response
    public void updateResponse(int allocationId, String response)
            throws SQLException {

        String sql = "UPDATE Allocation SET response = ? " +
                     "WHERE allocationId = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, response);
            ps.setInt(2, allocationId);

            ps.executeUpdate();
        }
    }


    // 10. Update blood request details
    public void updateRequest(BloodRequest request) throws SQLException {

        String sql = "UPDATE BloodRequest SET fulfilledUnits = ?, " +
                     "status = ? WHERE requestId = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, request.getFulfilledUnits());
            ps.setString(2, request.getStatus());
            ps.setInt(3, request.getRequestId());

            ps.executeUpdate();
        }
    }


    // 11. Mark allocation as completed
    public void completeAllocation(int allocationId) throws SQLException {

        String sql = "UPDATE Allocation SET completed = 1 " +
                     "WHERE allocationId = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, allocationId);

            ps.executeUpdate();
        }
    }


    // 12. Update donor's last donation date
    public void updateDonorDate(int donorId, LocalDate date)
            throws SQLException {

        String sql = "UPDATE Donor SET lastDonationDate = ? " +
                     "WHERE donorId = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, date.toString());
            ps.setInt(2, donorId);

            ps.executeUpdate();
        }
    }
}
