package com.homerepair;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * One reusable screen: a form, buttons and a table.
 * CRUD = Create, Read, Update, Delete.
 * The same class is used for customers, technicians, services and bookings.
 */
public class CrudPanel extends JPanel {
    private final String table;
    private final String idColumn;
    private final Field[] fields;
    private final JComponent[] inputs;
    private final DefaultTableModel model;
    private final JTable grid;
    private final JTextField search = new JTextField(20);
    private List<Object[]> rows = new ArrayList<>();   // raw database values of each row
    private String selectedId;                          // null = nothing selected

    /** An item in a drop-down: we show the name but save the id. */
    private record Item(String id, String name) {
        @Override public String toString() { return name; }
    }

    public CrudPanel(String table, String idColumn, boolean canDelete, Field... fields) {
        super(new BorderLayout(8, 8));
        this.table = table;
        this.idColumn = idColumn;
        this.fields = fields;
        this.inputs = new JComponent[fields.length];
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. The form
        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        for (int i = 0; i < fields.length; i++) {
            Field f = fields[i];
            boolean dropDown = f.type() == Field.Type.CHOICE || f.type() == Field.Type.LOOKUP;
            inputs[i] = dropDown ? new JComboBox<Item>() : new JTextField();
            String hint = f.type() == Field.Type.DATE ? " (YYYY-MM-DD)" : "";
            form.add(new JLabel(f.label() + hint + (f.required() ? " *" : "")));
            form.add(inputs[i]);
        }

        // 2. Buttons and search
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButton(buttons, "Add", () -> save(false));
        addButton(buttons, "Update", () -> save(true));
        if (canDelete) {
            addButton(buttons, "Delete", this::delete);
        }
        addButton(buttons, "Clear", this::clear);
        buttons.add(new JLabel("     Search:"));
        buttons.add(search);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // 3. The table of saved records
        List<String> headings = new ArrayList<>();
        headings.add("ID");
        for (Field f : fields) headings.add(f.label());
        model = new DefaultTableModel(headings.toArray(), 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        grid = new JTable(model);
        grid.setRowHeight(24);
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        grid.setRowSorter(sorter);
        grid.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });
        add(new JScrollPane(grid), BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filter() {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(search.getText())));
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });

        refresh();
    }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    /** Reloads drop-downs and the table from the database. */
    public void refresh() {
        try {
            for (int i = 0; i < fields.length; i++) loadChoices(i);

            StringBuilder sql = new StringBuilder("SELECT " + idColumn);
            for (Field f : fields) sql.append(", ").append(f.column());
            sql.append(" FROM ").append(table).append(" ORDER BY ").append(idColumn);
            rows = Database.query(sql.toString());

            model.setRowCount(0);
            for (Object[] row : rows) {
                Object[] shown = row.clone();
                for (int i = 0; i < fields.length; i++) {
                    if (fields[i].type() == Field.Type.LOOKUP) {
                        shown[i + 1] = nameFor(i, (String) row[i + 1]);
                    }
                }
                model.addRow(shown);
            }
            clear();
        } catch (SQLException e) {
            Ui.error(this, e);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadChoices(int i) throws SQLException {
        Field f = fields[i];
        if (!(inputs[i] instanceof JComboBox)) return;
        JComboBox<Item> box = (JComboBox<Item>) inputs[i];
        box.removeAllItems();
        if (f.type() == Field.Type.CHOICE) {
            for (String option : f.options()) box.addItem(new Item(option, option));
        } else {
            box.addItem(new Item(null, "-- select --"));
            for (Object[] r : Database.query(f.options()[0])) {
                box.addItem(new Item((String) r[0], r[1] + " (#" + r[0] + ")"));
            }
        }
    }

    private String nameFor(int i, String id) {
        JComboBox<?> box = (JComboBox<?>) inputs[i];
        for (int n = 0; n < box.getItemCount(); n++) {
            Item item = (Item) box.getItemAt(n);
            if (id != null && id.equals(item.id())) return item.name();
        }
        return "";
    }

    /** Copies the clicked table row into the form. */
    private void fillForm() {
        int viewRow = grid.getSelectedRow();
        if (viewRow < 0) return;
        Object[] row = rows.get(grid.convertRowIndexToModel(viewRow));
        selectedId = (String) row[0];
        for (int i = 0; i < fields.length; i++) {
            String value = (String) row[i + 1];
            if (inputs[i] instanceof JTextField text) {
                text.setText(value == null ? "" : value);
            } else {
                JComboBox<?> box = (JComboBox<?>) inputs[i];
                box.setSelectedIndex(0);
                for (int n = 0; n < box.getItemCount(); n++) {
                    String id = ((Item) box.getItemAt(n)).id();
                    if (id != null && id.equals(value)) box.setSelectedIndex(n);
                }
            }
        }
    }

    /** Reads the form and checks it. Returns null (after showing why) if something is wrong. */
    private List<Object> readForm() {
        List<Object> values = new ArrayList<>();
        for (int i = 0; i < fields.length; i++) {
            Field f = fields[i];
            String value;
            if (inputs[i] instanceof JTextField text) {
                value = text.getText().trim();
            } else {
                Item item = (Item) ((JComboBox<?>) inputs[i]).getSelectedItem();
                value = item == null || item.id() == null ? "" : item.id();
            }
            String problem = check(f, value);
            if (problem != null) {
                JOptionPane.showMessageDialog(this, problem);
                return null;
            }
            values.add(value.isEmpty() ? null : value);
        }
        return values;
    }

    private String check(Field f, String value) {
        if (value.isEmpty()) {
            return f.required() ? f.label() + " is required." : null;
        }
        if (f.type() == Field.Type.PHONE && !value.matches("\\d{10}")) {
            return f.label() + " must be exactly 10 digits.";
        }
        if (f.type() == Field.Type.MONEY) {
            try {
                if (new BigDecimal(value).signum() < 0) return f.label() + " cannot be negative.";
            } catch (NumberFormatException e) {
                return f.label() + " must be a number, for example 450 or 450.50";
            }
        }
        if (f.type() == Field.Type.DATE) {
            try {
                LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                return f.label() + " must be a real date written as YYYY-MM-DD.";
            }
        }
        return null;
    }

    private void save(boolean updating) {
        if (updating && selectedId == null) {
            JOptionPane.showMessageDialog(this, "Click a row in the table first.");
            return;
        }
        List<Object> values = readForm();
        if (values == null) return;

        List<String> columns = new ArrayList<>();
        for (Field f : fields) columns.add(f.column());

        String sql;
        if (updating) {
            sql = "UPDATE " + table + " SET " + String.join(" = ?, ", columns) + " = ? WHERE " + idColumn + " = ?";
            values.add(selectedId);
        } else {
            sql = "INSERT INTO " + table + " (" + String.join(", ", columns) + ") VALUES ("
                    + "?, ".repeat(columns.size() - 1) + "?)";
        }
        try {
            Database.update(sql, values.toArray());
            refresh();
            JOptionPane.showMessageDialog(this, "Saved.");
        } catch (SQLException e) {
            Ui.error(this, e);
        }
    }

    private void delete() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Click a row in the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete record " + selectedId + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            Database.update("DELETE FROM " + table + " WHERE " + idColumn + " = ?", selectedId);
            refresh();
        } catch (SQLException e) {
            Ui.error(this, e);
        }
    }

    private void clear() {
        selectedId = null;
        grid.clearSelection();
        for (JComponent input : inputs) {
            if (input instanceof JTextField text) text.setText("");
            else if (((JComboBox<?>) input).getItemCount() > 0) ((JComboBox<?>) input).setSelectedIndex(0);
        }
    }
}
