package model;

import java.math.BigDecimal;

public class Product {
    private final int productId;
    private final String name;
    private final BigDecimal unitPrice;
    private final int quantity;

    public Product(int productId, String name, BigDecimal unitPrice, int quantity) {
        this.productId = productId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public int getProductId() { return productId; }
    public String getName() { return name; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
}
