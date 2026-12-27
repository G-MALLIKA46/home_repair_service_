package com.homerepair;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Small helpers shared by the screens. */
public class Ui {

    /** Turns a database error into a message a normal user understands. */
    public static void error(Component parent, SQLException e) {
        String message;
        if (e.getErrorCode() == 1062) {
            message = "That record already exists (phone number or name is already used).";
        } else if (e.getErrorCode() == 1451) {
            message = "Cannot delete: this record is used in a booking.";
        } else if (e.getErrorCode() == 1406) {
            message = "One of the values is too long.";
        } else {
            message = "Database error: " + e.getMessage();
        }
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
