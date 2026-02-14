package dao;

import db.DBConnection;
import model.CartItem;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class SaleDAO {

    private final ProductDAO productDAO = new ProductDAO();

    public int completeSale(int userId, List<CartItem> cart) throws Exception {
        if (cart == null || cart.isEmpty()) throw new IllegalArgumentException("Cart is empty.");

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // 1) Check stock with row locks
                BigDecimal total = BigDecimal.ZERO;
                for (CartItem item : cart) {
                    int pid = item.getProduct().getProductId();
                    int reqQty = item.getQty();

                    var dbProduct = productDAO.getByIdForUpdate(con, pid);
                    if (dbProduct == null) throw new RuntimeException("Product not found: " + pid);
                    if (reqQty > dbProduct.getQuantity()) {
                        throw new RuntimeException("Not enough stock for: " + dbProduct.getName());
                    }
                    total = total.add(item.getSubtotal());
                }

                // 2) Insert into sales, get sale_id
                int saleId;
                String saleSql = "INSERT INTO sales (sale_date, user_id, total_amount) VALUES (NOW(), ?, ?) RETURNING sale_id";
                try (PreparedStatement ps = con.prepareStatement(saleSql)) {
                    ps.setInt(1, userId);
                    ps.setBigDecimal(2, total);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        saleId = rs.getInt(1);
                    }
                }

                // 3) Insert sale_items + update stock
                String itemSql = "INSERT INTO sale_items (sale_id, product_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                    for (CartItem item : cart) {
                        ps.setInt(1, saleId);
                        ps.setInt(2, item.getProduct().getProductId());
                        ps.setInt(3, item.getQty());
                        ps.setBigDecimal(4, item.getProduct().getUnitPrice());
                        ps.setBigDecimal(5, item.getSubtotal());
                        ps.addBatch();

                        productDAO.reduceStock(con, item.getProduct().getProductId(), item.getQty());
                    }
                    ps.executeBatch();
                }

                con.commit();
                return saleId;

            } catch (Exception ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
