package com.realestate.db;

import com.realestate.models.User;
import com.realestate.models.Seller;
import com.realestate.models.Buyer;
import com.realestate.models.Broker;
import com.realestate.interfaces.IDatabaseRepository;
import com.realestate.exceptions.RecordNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository implements IDatabaseRepository<User> {
    private Connection conn;

    public UserRepository() throws Exception {
        // JDBC Integration: shared DB connection via singleton.
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    // DML (Insert): dedicated method used by User Accounts for Seller-only registration.
    public void insertSeller(Seller seller) throws SQLException {
        insert(seller);
    }

    @Override
    public void insert(User user) throws SQLException {
        String query = "INSERT INTO User (user_id, name, surname, age, phone, email, verify) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, user.getUserId());
            pst.setString(2, user.getName());
            pst.setString(3, user.getSurname());
            pst.setInt(4, user.getAge());
            pst.setString(5, user.getPhone());
            pst.setString(6, user.getEmail());
            if (user.getVerify() != null) {
                pst.setBoolean(7, user.getVerify());
            } else {
                pst.setNull(7, java.sql.Types.BOOLEAN);
            }
            pst.executeUpdate();
            
            // Polymorphism via runtime type check: inserts role row based on subclass.
            if (user instanceof Seller) {
                insertRole("Seller", "seller_id", user.getUserId());
            } else if (user instanceof Buyer) {
                insertRole("Buyer", "buyer_id", user.getUserId());
            } else if (user instanceof Broker) {
                insertRole("Broker", "broker_id", user.getUserId());
            }
        }
    }
    
    private void insertRole(String tableName, String column, int id) throws SQLException {
        String roleQuery = "INSERT INTO " + tableName + " (" + column + ") VALUES (?)";
        try (PreparedStatement pstRole = conn.prepareStatement(roleQuery)) {
            pstRole.setInt(1, id);
            pstRole.executeUpdate();
        }
    }

    @Override
    public void update(User user) throws Exception {
        // DML (Update) with custom not-found exception.
        String query = "UPDATE User SET name=?, surname=?, age=?, phone=?, email=?, verify=? WHERE user_id=?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, user.getName());
            pst.setString(2, user.getSurname());
            pst.setInt(3, user.getAge());
            pst.setString(4, user.getPhone());
            pst.setString(5, user.getEmail());
            if (user.getVerify() != null) {
                pst.setBoolean(6, user.getVerify());
            } else {
                pst.setNull(6, java.sql.Types.BOOLEAN);
            }
            pst.setInt(7, user.getUserId());
            int rowsAffected = pst.executeUpdate();
            if (rowsAffected == 0) {
                throw new RecordNotFoundException("Cannot update. User ID " + user.getUserId() + " not found.");
            }
        }
    }

    @Override
    public void delete(int id) throws Exception {
        // DML (Delete) with role-table cleanup before deleting base user.
        // First delete from Buyer/Seller/Broker to satisfy foreign keys
        // We catch exception since we don't know the role without querying, checking all three is simple here
        tryDeleteRole("Seller", "seller_id", id);
        tryDeleteRole("Buyer", "buyer_id", id);
        tryDeleteRole("Broker", "broker_id", id);
        
        String query = "DELETE FROM User WHERE user_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, id);
            int rowsAffected = pst.executeUpdate();
            if (rowsAffected == 0) {
                throw new RecordNotFoundException("Cannot delete. User ID " + id + " not found.");
            }
        }
    }
    
    private void tryDeleteRole(String tableName, String column, int id) {
        String q = "DELETE FROM " + tableName + " WHERE " + column + " = ?";
        try (PreparedStatement pst = conn.prepareStatement(q)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        } catch (SQLException ignored) {}
    }

    @Override
    public User selectById(int id) throws Exception {
        // DRL (Select): role is resolved using LEFT JOINs.
        String query = "SELECT u.*, " +
                       "CASE WHEN s.seller_id IS NOT NULL THEN 'Seller' " +
                       "WHEN br.broker_id IS NOT NULL THEN 'Broker' " +
                       "WHEN b.buyer_id IS NOT NULL THEN 'Buyer' " +
                       "ELSE 'Base User' END as Role " +
                       "FROM User u " +
                       "LEFT JOIN Seller s ON u.user_id = s.seller_id " +
                       "LEFT JOIN Broker br ON u.user_id = br.broker_id " +
                       "LEFT JOIN Buyer b ON u.user_id = b.buyer_id " +
                       "WHERE u.user_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    boolean hasVerify = rs.getObject("verify") != null;
                    User u = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("surname"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        hasVerify ? rs.getBoolean("verify") : null
                    );
                    u.setRole(rs.getString("Role"));
                    return u;
                } else {
                    throw new RecordNotFoundException("User ID " + id + " not found.");
                }
            }
        }
    }

    @Override
    public List<User> selectAll() throws SQLException {
            // DRL (Select All): fetches complete user list with role label.
         List<User> users = new ArrayList<>();
         String query = "SELECT u.*, " +
                        "CASE WHEN s.seller_id IS NOT NULL THEN 'Seller' " +
                        "WHEN br.broker_id IS NOT NULL THEN 'Broker' " +
                        "WHEN b.buyer_id IS NOT NULL THEN 'Buyer' " +
                        "ELSE 'Base User' END as Role " +
                        "FROM User u " +
                        "LEFT JOIN Seller s ON u.user_id = s.seller_id " +
                        "LEFT JOIN Broker br ON u.user_id = br.broker_id " +
                        "LEFT JOIN Buyer b ON u.user_id = b.buyer_id";
         try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(query)) {
             while (rs.next()) {
                 boolean hasVerify = rs.getObject("verify") != null;
                 User u = new User(
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("surname"),
                    rs.getInt("age"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    hasVerify ? rs.getBoolean("verify") : null
                 );
                 u.setRole(rs.getString("Role"));
                 users.add(u);
             }
         }
         return users;
    }
}
