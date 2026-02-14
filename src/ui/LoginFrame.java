package ui;

import dao.UserDAO;
import model.User;
import util.UIStyle;
import util.Validation;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField txtUser = UIStyle.textField(18);
    private final JPasswordField txtPass = UIStyle.passwordField(18);
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("POS - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 280);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Point of Sale");
        title.setFont(UIStyle.FONT_TITLE);

        JLabel subtitle = new JLabel("Login to continue");
        subtitle.setFont(UIStyle.FONT_NORMAL);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(15, 18, 5, 18));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 18, 8, 18),
                BorderFactory.createTitledBorder("Cashier Login")
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0;
        card.add(new JLabel("Username"), g);
        g.gridx = 1;
        card.add(txtUser, g);

        g.gridx = 0; g.gridy = 1;
        card.add(new JLabel("Password"), g);
        g.gridx = 1;
        card.add(txtPass, g);

        JButton btnLogin = UIStyle.primaryButton("Login");
        btnLogin.addActionListener(e -> doLogin());

        // Enter key support
        txtUser.addActionListener(e -> txtPass.requestFocusInWindow());
        txtPass.addActionListener(e -> doLogin());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 18, 12, 18));
        footer.add(btnLogin);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        UIStyle.applyFont(root);
    }

    private void doLogin() {
        String u = txtUser.getText();
        String pw = new String(txtPass.getPassword());

        if (Validation.isBlank(u) || Validation.isBlank(pw)) {
            JOptionPane.showMessageDialog(this, "Enter username and password.");
            return;
        }

        try {
            User user = userDAO.authenticate(u, pw);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid login.");
                return;
            }
            new POSFrame(user).setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Login error: " + ex.getMessage());
        }
    }
}
