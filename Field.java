package com.homerepair;

/**
 * Describes one input box on a screen.
 *
 * @param label    text shown to the user
 * @param column   column name in the MySQL table
 * @param type     what kind of value it holds (used for checking)
 * @param required true if it cannot be left empty
 * @param options  for CHOICE: the allowed values. For LOOKUP: one SQL query returning (id, name)
 */
public record Field(String label, String column, Type type, boolean required, String... options) {

    public enum Type { TEXT, PHONE, MONEY, DATE, CHOICE, LOOKUP }
}
