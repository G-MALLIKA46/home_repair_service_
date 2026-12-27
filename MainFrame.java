package com.homerepair;

import javax.swing.*;
import java.awt.*;

import static com.homerepair.Field.Type.*;

/** The main window with one tab per module. */
public class MainFrame extends JFrame {

    public MainFrame(String username, String role) {
        super("Home Repair Service Management - " + username + " (" + role + ")");
        boolean admin = role.equals("ADMIN");   // only admins may delete

        DashboardPanel dashboard = new DashboardPanel();

        CrudPanel customers = new CrudPanel("customers", "customer_id", admin,
                new Field("Name", "name", TEXT, true),
                new Field("Phone", "phone", PHONE, true),
                new Field("Email", "email", TEXT, false),
                new Field("Address", "address", TEXT, true));

        CrudPanel technicians = new CrudPanel("technicians", "technician_id", admin,
                new Field("Name", "name", TEXT, true),
                new Field("Phone", "phone", PHONE, true),
                new Field("Skill", "skill", TEXT, true),
                new Field("Availability", "availability", CHOICE, true, "Available", "Busy", "On Leave"));

        CrudPanel services = new CrudPanel("services", "service_id", admin,
                new Field("Service name", "service_name", TEXT, true),
                new Field("Category", "category", TEXT, true),
                new Field("Base price", "base_price", MONEY, true));

        CrudPanel bookings = new CrudPanel("bookings", "booking_id", admin,
                new Field("Customer", "customer_id", LOOKUP, true,
                        "SELECT customer_id, name FROM customers ORDER BY name"),
                new Field("Service", "service_id", LOOKUP, true,
                        "SELECT service_id, service_name FROM services ORDER BY service_name"),
                new Field("Technician", "technician_id", LOOKUP, false,
                        "SELECT technician_id, name FROM technicians ORDER BY name"),
                new Field("Visit date", "visit_date", DATE, true),
                new Field("Status", "status", CHOICE, true,
                        "Pending", "Assigned", "In Progress", "Completed", "Cancelled"),
                new Field("Amount", "amount", MONEY, true),
                new Field("Payment", "payment_status", CHOICE, true, "Unpaid", "Paid"),
                new Field("Notes", "notes", TEXT, false));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboard);
        tabs.addTab("Customers", customers);
        tabs.addTab("Technicians", technicians);
        tabs.addTab("Services", services);
        tabs.addTab("Bookings", bookings);
        tabs.addTab("Account", new AccountPanel(username, admin));
        // Reload data every time a tab is opened, so new records show up
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected instanceof CrudPanel panel) panel.refresh();
            if (selected instanceof DashboardPanel panel) panel.refresh();
        });

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bar.add(logout);

        add(bar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}
