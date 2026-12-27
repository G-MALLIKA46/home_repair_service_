package com.homerepair;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Change your own password. Admins can also create staff logins. */
public class AccountPanel extends JPanel {

    public AccountPanel(String username, boolean admin) {
        super(new FlowLayout(FlowLayout.LEFT, 30, 30));

        JPasswordField current = new JPasswordField(14);
        JPasswordField fresh = new JPasswordField(14);
        JButton change = new JButton("Change password");
        change.addActionListener(e -> {
            String newPassword = new String(fresh.getPassword());
            try {
                if (UserDao.login(username, new String(current.getPassword())) == null) {
                    say("Current password is wrong.");
                } else if (newPassword.length() < 8) {
                    say("New password needs at least 8 characters.");
                } else {
                    UserDao.changePassword(username, newPassword);
                    current.setText("");
                    fresh.setText("");
                    say("Password changed.");
                }
            } catch (SQLException ex) {
                Ui.error(this, ex);
            }
        });
        add(box("My password", "Current password", current, "New password", fresh, change));

        if (admin) {
            JTextField name = new JTextField(14);
            JPasswordField password = new JPasswordField(14);
            JButton create = new JButton("Create staff login");
            create.addActionListener(e -> {
                String user = name.getText().trim();
                String pass = new String(password.getPassword());
                if (user.isEmpty() || pass.length() < 8) {
                    say("Enter a username and a password of at least 8 characters.");
                    return;
                }
                try {
                    UserDao.add(user, pass, "STAFF");
                    name.setText("");
                    password.setText("");
                    say("Staff login created.");
                } catch (SQLException ex) {
                    Ui.error(this, ex);
                }
            });
            add(box("New staff user", "Username", name, "Password", password, create));
        }
    }

    private JPanel box(String title, String label1, JComponent input1,
                       String label2, JComponent input2, JButton button) {
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(new JLabel(label1)); p.add(input1);
        p.add(new JLabel(label2)); p.add(input2);
        p.add(new JLabel()); p.add(button);
        return p;
    }

    private void say(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
