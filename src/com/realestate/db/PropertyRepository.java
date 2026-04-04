package com.realestate.db;

import com.realestate.models.Property;
import com.realestate.interfaces.IDatabaseRepository;
import com.realestate.exceptions.RecordNotFoundException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PropertyRepository implements IDatabaseRepository<Property> {
    private Connection conn;

    public PropertyRepository() throws Exception {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void insert(Property property) throws SQLException {
        // DML: Add property.
        String query = "INSERT INTO Property (property_id, owner_id, broker_id, price, property_type) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, property.getPropertyId());
            pst.setInt(2, property.getOwnerId());
            pst.setInt(3, property.getBrokerId());
            pst.setDouble(4, property.getPrice());
            pst.setString(5, property.getPropertyType());
            pst.executeUpdate();
        }
    }

    @Override
    public void update(Property property) throws Exception {
        // DML: Update property.
        String query = "UPDATE Property SET owner_id = ?, broker_id = ?, price = ?, property_type = ? WHERE property_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, property.getOwnerId());
            pst.setInt(2, property.getBrokerId());
            pst.setDouble(3, property.getPrice());
            pst.setString(4, property.getPropertyType());
            pst.setInt(5, property.getPropertyId());
            int rowsAffected = pst.executeUpdate();
            if (rowsAffected == 0) {
                throw new RecordNotFoundException("Cannot update. Property ID " + property.getPropertyId() + " not found.");
            }
        }
    }

    @Override
    public void delete(int id) throws Exception {
        // DML: Delete property.
        String query = "DELETE FROM Property WHERE property_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, id);
            int rowsAffected = pst.executeUpdate();
            if (rowsAffected == 0) {
                throw new RecordNotFoundException("Cannot delete. Property ID " + id + " not found.");
            }
        } catch (SQLException e) {
            throw new SQLException("Cannot delete property. It is referenced in other tables (like Address/Transaction).", e);
        }
    }

    @Override
    public Property selectById(int id) throws Exception {
        // DRL: Select one property by id.
        String query = "SELECT * FROM Property WHERE property_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Property(
                        rs.getInt("property_id"),
                        rs.getInt("owner_id"),
                        rs.getInt("broker_id"),
                        rs.getDouble("price"),
                        rs.getString("property_type")
                    );
                } else {
                    throw new RecordNotFoundException("Property ID " + id + " not found.");
                }
            }
        }
    }

    @Override
    public List<Property> selectAll() throws SQLException {
        // DRL: Select all properties.
        List<Property> properties = new ArrayList<>();
        String query = "SELECT * FROM Property";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                properties.add(new Property(
                    rs.getInt("property_id"),
                    rs.getInt("owner_id"),
                    rs.getInt("broker_id"),
                    rs.getDouble("price"),
                    rs.getString("property_type")
                ));
            }
        }
        return properties;
    }
    
    public List<Property> selectAll(double minimumPrice) throws SQLException {
        // Polymorphism: method overloading (same name, different parameter).
        List<Property> properties = new ArrayList<>();
        String query = "SELECT * FROM Property WHERE price >= ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setDouble(1, minimumPrice);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    properties.add(new Property(
                        rs.getInt("property_id"),
                        rs.getInt("owner_id"),
                        rs.getInt("broker_id"),
                        rs.getDouble("price"),
                        rs.getString("property_type")
                    ));
                }
            }
        }
        return properties;
    }
}
