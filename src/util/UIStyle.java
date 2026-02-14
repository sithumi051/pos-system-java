package util;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UIStyle {

    // ========= COLOR THEME =========

    public static final Color PRIMARY = new Color(41, 128, 185);       // blue
    public static final Color PRIMARY_DARK = new Color(31, 97, 141);
    public static final Color BACKGROUND = new Color(245, 247, 250);   // light gray
    public static final Color PANEL_BG = Color.WHITE;
    public static final Color TABLE_HEADER = new Color(52, 73, 94);    // dark blue-gray
    public static final Color TABLE_HEADER_TEXT = Color.WHITE;

    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 20);

    // ========= GENERAL FONT =========

    public static void applyFont(Component c) {
        c.setFont(FONT_NORMAL);
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                applyFont(child);
            }
        }
    }

    // ========= PRIMARY BUTTON =========

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_NORMAL);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(PRIMARY_DARK);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(PRIMARY);
            }
        });

        return b;
    }

    // ========= TEXT FIELD =========

    public static JTextField textField(int cols) {
        JTextField t = new JTextField(cols);
        t.setFont(FONT_NORMAL);
        return t;
    }

    public static JPasswordField passwordField(int cols) {
        JPasswordField t = new JPasswordField(cols);
        t.setFont(FONT_NORMAL);
        return t;
    }

    // ========= TABLE STYLE =========

   
public static void styleTable(JTable table) {
    table.setRowHeight(24);
    table.setSelectionBackground(PRIMARY);
    table.setSelectionForeground(Color.WHITE);

    JTableHeader header = table.getTableHeader();
    header.setOpaque(true); // ✅ important
    header.setBackground(TABLE_HEADER);
    header.setForeground(TABLE_HEADER_TEXT);
    header.setFont(FONT_NORMAL);

    // ✅ Force the header cells to paint background + text properly
    header.setDefaultRenderer((tbl, value, isSelected, hasFocus, row, col) -> {
        JLabel lbl = new JLabel(value == null ? "" : value.toString());
        lbl.setOpaque(true);
        lbl.setBackground(TABLE_HEADER);
        lbl.setForeground(TABLE_HEADER_TEXT);
        lbl.setFont(FONT_NORMAL);
        lbl.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        return lbl;
    });
}
}


