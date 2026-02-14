package ui;

import dao.ProductDAO;
import dao.SaleDAO;
import model.CartItem;
import model.Product;
import model.User;
import util.UIStyle;
import util.Validation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class POSFrame extends JFrame {

    private final User loggedUser;

    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    // Products tab
    private final JTextField txtPName = UIStyle.textField(15);
    private final JTextField txtPPrice = UIStyle.textField(8);
    private final JTextField txtPQty = UIStyle.textField(6);

    private final DefaultTableModel productsModel =
            new DefaultTableModel(new String[]{"ID", "Name", "Price", "Qty"}, 0);

    private final JTable tblProducts = new JTable(productsModel);

    // Sales tab
    private final JComboBox<Product> cmbProducts = new JComboBox<>();
    private final JTextField txtSaleQty = UIStyle.textField(6);

    private final DefaultTableModel cartModel =
            new DefaultTableModel(new String[]{"ID", "Name", "Unit Price", "Qty", "Subtotal"}, 0);

    private final JTable tblCart = new JTable(cartModel);

    private final JLabel lblTotal = new JLabel("Total: 0.00");

    private final List<CartItem> cart = new ArrayList<>();

    public POSFrame(User user) {
        this.loggedUser = user;

        setTitle("POS - Logged in: " + user.getUsername());
        setSize(980, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Background theme
        getContentPane().setBackground(UIStyle.BACKGROUND);

        // Table UI improvements + theme
        UIStyle.styleTable(tblProducts);
        UIStyle.styleTable(tblCart);
        tblProducts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCart.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProducts.setDefaultEditor(Object.class, null); // read-only
        tblCart.setDefaultEditor(Object.class, null);     // read-only

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", buildProductsTab());
        tabs.addTab("Sales", buildSalesTab());
        tabs.setFont(UIStyle.FONT_NORMAL);
        tabs.setBackground(UIStyle.PANEL_BG);

        setContentPane(tabs);

        refreshProducts();
    }

    // ================= PRODUCTS TAB =================

    private JPanel buildProductsTab() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add New Product"));
        form.setBackground(UIStyle.PANEL_BG);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Name"), g);
        g.gridx = 1; form.add(txtPName, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Unit Price"), g);
        g.gridx = 1; form.add(txtPPrice, g);

        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Quantity"), g);
        g.gridx = 1; form.add(txtPQty, g);

        JButton btnAdd = UIStyle.primaryButton("Add Product");
        btnAdd.addActionListener(e -> addProduct());

        g.gridx = 1; g.gridy = 3;
        g.anchor = GridBagConstraints.EAST;
        form.add(btnAdd, g);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Product List"));
        tablePanel.setBackground(UIStyle.PANEL_BG);
        tablePanel.add(new JScrollPane(tblProducts), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(UIStyle.BACKGROUND);
        panel.add(form, BorderLayout.WEST);
        panel.add(tablePanel, BorderLayout.CENTER);

        UIStyle.applyFont(panel);
        return panel;
    }

    // ================= SALES TAB =================

    private JPanel buildSalesTab() {
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBorder(BorderFactory.createTitledBorder("Add Items to Cart"));
        addPanel.setBackground(UIStyle.PANEL_BG);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0; addPanel.add(new JLabel("Product"), g);
        g.gridx = 1; addPanel.add(cmbProducts, g);

        g.gridx = 0; g.gridy = 1; addPanel.add(new JLabel("Quantity"), g);
        g.gridx = 1; addPanel.add(txtSaleQty, g);

        JButton btnAddToCart = UIStyle.primaryButton("Add to Cart");
        btnAddToCart.addActionListener(e -> addToCart());

        g.gridx = 1; g.gridy = 2;
        g.anchor = GridBagConstraints.EAST;
        addPanel.add(btnAddToCart, g);

        JButton btnRemove = new JButton("Remove Selected");
        btnRemove.setFont(UIStyle.FONT_NORMAL);
        btnRemove.setFocusPainted(false);
        btnRemove.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRemove.addActionListener(e -> removeSelectedCartItem());

        g.gridx = 1; g.gridy = 3;
        g.anchor = GridBagConstraints.EAST;
        addPanel.add(btnRemove, g);

        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createTitledBorder("Cart"));
        cartPanel.setBackground(UIStyle.PANEL_BG);
        cartPanel.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        JButton btnComplete = UIStyle.primaryButton("Complete Sale");
        btnComplete.addActionListener(e -> completeSale());

        lblTotal.setFont(UIStyle.FONT_TITLE);

        JPanel billPanel = new JPanel(new BorderLayout());
        billPanel.setBorder(BorderFactory.createTitledBorder("Bill"));
        billPanel.setBackground(UIStyle.PANEL_BG);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(UIStyle.PANEL_BG);
        bottom.add(lblTotal);
        bottom.add(btnComplete);

        billPanel.add(bottom, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout(12, 12));
        right.setBackground(UIStyle.BACKGROUND);
        right.add(cartPanel, BorderLayout.CENTER);
        right.add(billPanel, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(UIStyle.BACKGROUND);
        panel.add(addPanel, BorderLayout.WEST);
        panel.add(right, BorderLayout.CENTER);

        // Enter key adds to cart
        txtSaleQty.addActionListener(e -> addToCart());

        UIStyle.applyFont(panel);
        return panel;
    }

    // ================= BUSINESS LOGIC =================

    private void refreshProducts() {
        try {
            List<Product> products = productDAO.getAllProducts();

            // table refresh
            productsModel.setRowCount(0);
            for (Product p : products) {
                productsModel.addRow(new Object[]{
                        p.getProductId(),
                        p.getName(),
                        p.getUnitPrice(),
                        p.getQuantity()
                });
            }

            // combo refresh
            cmbProducts.removeAllItems();
            for (Product p : products) {
                cmbProducts.addItem(p);
            }

            // show names in combo
            cmbProducts.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                    new JLabel(value == null ? "" : (value.getProductId() + " - " + value.getName())));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Load products error: " + ex.getMessage());
        }
    }

    private void addProduct() {
        String name = txtPName.getText();
        String priceStr = txtPPrice.getText();
        String qtyStr = txtPQty.getText();

        if (Validation.isBlank(name) || Validation.isBlank(priceStr) || Validation.isBlank(qtyStr)) {
            JOptionPane.showMessageDialog(this, "Fill all product fields.");
            return;
        }

        try {
            BigDecimal price = Validation.parseMoney(priceStr);
            int qty = Validation.parseInt(qtyStr);
            if (price.compareTo(BigDecimal.ZERO) <= 0 || qty < 0) {
                JOptionPane.showMessageDialog(this, "Price must be > 0 and qty >= 0.");
                return;
            }

            boolean ok = productDAO.addProduct(name.trim(), price, qty);
            if (ok) {
                txtPName.setText("");
                txtPPrice.setText("");
                txtPQty.setText("");
                refreshProducts();
                JOptionPane.showMessageDialog(this, "Product added.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Add product error: " + ex.getMessage());
        }
    }

    private void addToCart() {
        Product p = (Product) cmbProducts.getSelectedItem();
        if (p == null) return;

        String qtyStr = txtSaleQty.getText();
        if (Validation.isBlank(qtyStr)) {
            JOptionPane.showMessageDialog(this, "Enter sale quantity.");
            return;
        }

        try {
            int qty = Validation.parseInt(qtyStr);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Qty must be > 0.");
                return;
            }

            // check available stock from latest loaded list
            if (qty > p.getQuantity()) {
                JOptionPane.showMessageDialog(this, "Not enough stock. Available: " + p.getQuantity());
                return;
            }

            // if already exists in cart, increase qty
            for (CartItem ci : cart) {
                if (ci.getProduct().getProductId() == p.getProductId()) {
                    if (ci.getQty() + qty > p.getQuantity()) {
                        JOptionPane.showMessageDialog(this, "Cart qty exceeds stock.");
                        return;
                    }
                    ci.addQty(qty);
                    rebuildCartTable();
                    updateTotal();
                    txtSaleQty.setText("");
                    return;
                }
            }

            cart.add(new CartItem(p, qty));
            rebuildCartTable();
            updateTotal();
            txtSaleQty.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Add to cart error: " + ex.getMessage());
        }
    }

    private void removeSelectedCartItem() {
        int row = tblCart.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item in the cart to remove.");
            return;
        }
        int productId = (int) cartModel.getValueAt(row, 0);

        cart.removeIf(ci -> ci.getProduct().getProductId() == productId);
        rebuildCartTable();
        updateTotal();
    }

    private void rebuildCartTable() {
        cartModel.setRowCount(0);
        for (CartItem ci : cart) {
            cartModel.addRow(new Object[]{
                    ci.getProduct().getProductId(),
                    ci.getProduct().getName(),
                    ci.getProduct().getUnitPrice(),
                    ci.getQty(),
                    ci.getSubtotal()
            });
        }
    }

    private void updateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) total = total.add(ci.getSubtotal());
        lblTotal.setText("Total: " + total);
    }

    private void completeSale() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }

        try {
            int saleId = saleDAO.completeSale(loggedUser.getUserId(), cart);

            // ✅ Nice Bill Dialog
            showBillDialog(saleId, cart);

            // clear cart and refresh stock display
            cart.clear();
            rebuildCartTable();
            updateTotal();
            refreshProducts();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Complete sale error: " + ex.getMessage());
        }
    }

    // ================= BILL DIALOG =================

    private void showBillDialog(int saleId, List<CartItem> items) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String dateTime = LocalDateTime.now().format(fmt);

        JLabel lblTitle = new JLabel("BILL / RECEIPT");
        lblTitle.setFont(UIStyle.FONT_TITLE);

        JLabel lblMeta = new JLabel("Sale ID: " + saleId + "    Cashier: " + loggedUser.getUsername() + "    Date: " + dateTime);

        DefaultTableModel billModel = new DefaultTableModel(
                new String[]{"Product", "Qty", "Unit Price", "Subtotal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : items) {
            billModel.addRow(new Object[]{
                    ci.getProduct().getName(),
                    ci.getQty(),
                    ci.getProduct().getUnitPrice(),
                    ci.getSubtotal()
            });
            total = total.add(ci.getSubtotal());
        }

        JTable billTable = new JTable(billModel);
        UIStyle.styleTable(billTable);
        billTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(billTable);

        JLabel lblTotalTitle = new JLabel("TOTAL:");
        lblTotalTitle.setFont(UIStyle.FONT_TITLE);

        JLabel lblTotalValue = new JLabel(total.toString());
        lblTotalValue.setFont(UIStyle.FONT_TITLE);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.setBackground(UIStyle.PANEL_BG);
        totalPanel.add(lblTotalTitle);
        totalPanel.add(Box.createHorizontalStrut(10));
        totalPanel.add(lblTotalValue);

        JButton btnClose = UIStyle.primaryButton("Close");
        btnClose.addActionListener(e -> SwingUtilities.getWindowAncestor(btnClose).dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(UIStyle.PANEL_BG);
        btnPanel.add(btnClose);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.setBackground(UIStyle.PANEL_BG);

        JPanel header = new JPanel();
        header.setBackground(UIStyle.PANEL_BG);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(lblTitle);
        header.add(Box.createVerticalStrut(4));
        header.add(lblMeta);

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(UIStyle.PANEL_BG);
        south.add(totalPanel, BorderLayout.NORTH);
        south.add(btnPanel, BorderLayout.SOUTH);

        root.add(south, BorderLayout.SOUTH);

        UIStyle.applyFont(root);

        JDialog dialog = new JDialog(this, "Bill Summary", true);
        dialog.setContentPane(root);
        dialog.setSize(700, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
