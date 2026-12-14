/*
 * Original Copyright (C) 2006 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (supports both java.util.Date and java.time.LocalDate table cells).
 */
package com.toedter.calendar;

import java.awt.Component;
import java.time.LocalDate;
import java.util.Date;
import javax.swing.AbstractCellEditor;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

public class JDateChooserCellEditor extends AbstractCellEditor implements TableCellEditor {

    private static final long serialVersionUID = 917881575221755609L;

    private final JDateChooser dateChooser = new JDateChooser();
    private boolean returnLocalDate;

    @Override
    public Component getTableCellEditorComponent(
            JTable table, Object value, boolean isSelected, int row, int column) {
        if (value instanceof LocalDate localDate) {
            returnLocalDate = true;
            dateChooser.setLocalDate(localDate);
        } else if (value instanceof Date legacyDate) {
            returnLocalDate = false;
            dateChooser.setDate(legacyDate);
        } else {
            returnLocalDate = false;
            dateChooser.setDate(null);
        }
        return dateChooser;
    }

    @Override
    public Object getCellEditorValue() {
        return returnLocalDate ? dateChooser.getLocalDate() : dateChooser.getDate();
    }
}
