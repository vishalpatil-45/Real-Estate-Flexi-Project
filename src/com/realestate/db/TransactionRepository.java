package com.realestate.db;

import com.realestate.models.Transaction;
import com.realestate.interfaces.IDatabaseRepository;
import com.realestate.exceptions.RecordNotFoundException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository implements IDatabaseRepository<Transaction> {
    private Connection conn;

    public TransactionRepository() throws Exception {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public void insert(Transaction entity) throws SQLException {
        // DML: Add transaction.
        String query = "INSERT INTO TransactionTable (transaction_id, property_id, buyer_id, final_price, payment_mode, transaction_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, entity.getTransactionId());
            pst.setInt(2, entity.getPropertyId());
            pst.setInt(3, entity.getBuyerId());
            pst.setDouble(4, entity.getFinalPrice());
            pst.setString(5, entity.getPaymentMode());
            pst.setDate(6, new java.sql.Date(entity.getTransactionDate().getTime()));
            pst.executeUpdate();
        }
    }

    @Override
    public void update(Transaction entity) throws Exception {
        // DML: Update transaction.
        String q = "UPDATE TransactionTable SET property_id = ?, buyer_id = ?, final_price = ?, payment_mode = ?, transaction_date = ? WHERE transaction_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(q)) {
            pst.setInt(1, entity.getPropertyId());
            pst.setInt(2, entity.getBuyerId());
            pst.setDouble(3, entity.getFinalPrice());
            pst.setString(4, entity.getPaymentMode());
            pst.setDate(5, new java.sql.Date(entity.getTransactionDate().getTime()));
            pst.setInt(6, entity.getTransactionId());
            int rows = pst.executeUpdate();
            if (rows == 0) {
                throw new RecordNotFoundException("Cannot update. Transaction ID " + entity.getTransactionId() + " not found.");
            }
        }
    }

    @Override
    public void delete(int id) throws Exception {
        // DML: Delete transaction.
        String q = "DELETE FROM TransactionTable WHERE transaction_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(q)) {
            pst.setInt(1, id);
            int rows = pst.executeUpdate();
            if (rows == 0) throw new RecordNotFoundException("Transaction not found.");
        }
    }

    @Override
    public Transaction selectById(int id) throws Exception {
        // DRL: Select one transaction by id.
        String q = "SELECT * FROM TransactionTable WHERE transaction_id = ?";
        try (PreparedStatement pst = conn.prepareStatement(q)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Transaction(
                        rs.getInt("transaction_id"),
                        rs.getInt("property_id"),
                        rs.getInt("buyer_id"),
                        rs.getDouble("final_price"),
                        rs.getString("payment_mode"),
                        rs.getDate("transaction_date")
                    );
                }
            }
        }
        throw new RecordNotFoundException("Transaction ID " + id + " not found.");
    }

    @Override
    public List<Transaction> selectAll() throws SQLException {
        // DRL: Select all transactions.
        List<Transaction> list = new ArrayList<>();
        String q = "SELECT * FROM TransactionTable";
        try(Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(q)){
            while(rs.next()){
                list.add(new Transaction(
                    rs.getInt("transaction_id"),
                    rs.getInt("property_id"),
                    rs.getInt("buyer_id"),
                    rs.getDouble("final_price"),
                    rs.getString("payment_mode"),
                    rs.getDate("transaction_date")
                ));
            }
        }
        return list;
    }
}
