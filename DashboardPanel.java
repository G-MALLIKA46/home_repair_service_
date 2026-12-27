package com.homerepair;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Home screen with totals. */
public class DashboardPanel extends JPanel {

    public DashboardPanel() {
        super(new GridLayout(2, 3, 16, 16));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        refresh();
    }

    public void refresh() {
        removeAll();
        try {
            card("Customers", "SELECT COUNT(*) FROM customers");
            card("Technicians", "SELECT COUNT(*) FROM technicians");
            card("Services", "SELECT COUNT(*) FROM services");
            card("Open bookings", "SELECT COUNT(*) FROM bookings WHERE status NOT IN ('Completed','Cancelled')");
            card("Money received", "SELECT COALESCE(SUM(amount),0) FROM bookings WHERE payment_status='Paid'");
            card("Money pending", "SELECT COALESCE(SUM(amount),0) FROM bookings "
                    + "WHERE payment_status='Unpaid' AND status<>'Cancelled'");
        } catch (SQLException e) {
            Ui.error(this, e);
        }
        revalidate();
        repaint();
    }

    private void card(String title, String sql) throws SQLException {
        JLabel number = new JLabel((String) Database.query(sql).get(0)[0], SwingConstants.CENTER);
        number.setFont(number.getFont().deriveFont(Font.BOLD, 34f));
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createTitledBorder(title));
        card.add(number);
        add(card);
    }
}
