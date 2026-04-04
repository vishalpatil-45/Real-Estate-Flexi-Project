package com.realestate.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Demonstrates complex DML and Function/Procedure invocation
public class ReportRepository {
    private Connection conn;

    public ReportRepository() throws Exception {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // Extended INNER JOIN output for CLI report display (Names and Addresses instead of IDs)
    public List<String[]> getRichPropertyDetails() throws SQLException {
        List<String[]> data = new ArrayList<>();
        String query = "SELECT P.property_id, U1.name AS OwnerName, U1.surname AS OwnerSurname, " +
                       "U2.name AS BrokerName, U2.surname AS BrokerSurname, P.price, P.property_type, " +
                       "COALESCE(A.city, 'Unassigned') as city, COALESCE(A.area, 'Unassigned') as area " +
                       "FROM Property P " +
                       "LEFT JOIN User U1 ON P.owner_id = U1.user_id " +
                       "LEFT JOIN User U2 ON P.broker_id = U2.user_id " +
                       "LEFT JOIN Address A ON P.property_id = A.property_id";
        
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(query)) {
            while(rs.next()){
                String propertyTypeVar = rs.getString("property_type");
                data.add(new String[]{
                    String.valueOf(rs.getInt("property_id")),
                    propertyTypeVar != null ? propertyTypeVar : "Apartment",
                    rs.getString("OwnerName") + " " + rs.getString("OwnerSurname"),
                    rs.getString("BrokerName") + " " + rs.getString("BrokerSurname"),
                    rs.getString("city") + ", " + rs.getString("area"),
                    "₹" + rs.getDouble("price")
                });
            }
        }
        return data;
    }

    // Call verify_users PROCEDURE
    public String callVerifyUsersProcedure() throws SQLException {
        int count = 0;
        String q = "{CALL verify_users()}";
        try(CallableStatement stmt = conn.prepareCall(q)){
            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
               count++;
            }
        }
        return "Executed verify_users procedure. Discovered " + count + " unverified users.";
    }

    // Fetch price updates (Trigger results)
    public List<String[]> getPriceHistoryLog() throws SQLException {
        List<String[]> data = new ArrayList<>();
        String query = "SELECT pid, old_price, new_price FROM price_history";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(query)) {
            while(rs.next()){
                data.add(new String[]{
                    String.valueOf(rs.getInt("pid")),
                    String.valueOf(rs.getDouble("old_price")),
                    String.valueOf(rs.getDouble("new_price"))
                });
            }
        }
        return data;
    }
}
