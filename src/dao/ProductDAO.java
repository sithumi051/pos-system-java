package dao;

import db.DBConnection;
import model.Product;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public boolean addProduct(String name, BigDecimal price, int qty) throws Exception {
        String sql = "INSERT INTO products (product_name, unit_price, quantity) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setBigDecimal(2, price);
            ps.setInt(3, qty);
            return ps.executeUpdate() == 1;
        }
    }

    public List<Product> getAllProducts() throws Exception {
        String sql = "SELECT product_id, product_name, unit_price, quantity FROM products ORDER BY product_id";
        List<Product> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getBigDecimal("unit_price"),
                        rs.getInt("quantity")
                ));
            }
        }
        return list;
    }

    public Product getByIdForUpdate(Connection con, int productId) throws Exception {
        // Used inside a transaction (locks row to prevent race condition)
        String sql = "SELECT product_id, product_name, unit_price, quantity FROM products WHERE product_id=? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Product(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getBigDecimal("unit_price"),
                        rs.getInt("quantity")
                );
            }
        }
    }

    public void reduceStock(Connection con, int productId, int qty) throws Exception {
        String sql = "UPDATE products SET quantity = quantity - ? WHERE product_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }
}
