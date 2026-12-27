package com.homerepair;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** The first window: asks for username and password. */
public class LoginFrame extends JFrame {
    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);

    public LoginFrame() {
        super("Home Repair Service - Login");
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Home Repair Service Management", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; panel.add(title, c);
        c.gridwidth = 1;
        c.gridy = 1; panel.add(new JLabel("Username"), c);
        c.gridx = 1; panel.add(username, c);
        c.gridx = 0; c.gridy = 2; panel.add(new JLabel("Password"), c);
        c.gridx = 1; panel.add(password, c);

        JButton login = new JButton("Login");
        login.addActionListener(e -> doLogin());
        c.gridx = 1; c.gridy = 3; panel.add(login, c);
        getRootPane().setDefaultButton(login);   // Enter key = Login

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void doLogin() {
        String user = username.getText().trim();
        try {
            String role = UserDao.login(user, new String(password.getPassword()));
            if (role == null) {
                JOptionPane.showMessageDialog(this, "Wrong username or password.");
                password.setText("");
                return;
            }
            new MainFrame(user, role).setVisible(true);
            dispose();
        } catch (SQLException e) {
            Ui.error(this, e);
        }
    }
}
