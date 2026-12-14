/*
 * Original Copyright (C) 1999 - 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (removed deprecated new Integer(...) calls, added HiDPI styling).
 */
package com.toedter.components;

import com.toedter.calendar.theme.FlatLafBridge;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.event.ChangeEvent;

public class JSpinField extends JPanel implements CaretListener, ActionListener, FocusListener {

    private static final long serialVersionUID = 1694904792717740650L;

    protected JSpinner spinner;
    protected JTextField textField;
    protected int min;
    protected int max;
    protected int value;
    protected Color darkGreen = new Color(0, 140, 60);

    public JSpinField() {
        this(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public JSpinField(int min, int max) {
        super(new BorderLayout());
        setName("JSpinField");
        this.min = Math.min(min, max);
        this.max = Math.max(min, max);
        this.value = Math.max(this.min, Math.min(this.max, 0));

        textField = new JTextField(Integer.toString(value));
        textField.addCaretListener(this);
        textField.addActionListener(this);
        textField.addFocusListener(this);
        textField.setHorizontalAlignment(SwingConstants.RIGHT);
        textField.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        spinner = new JSpinner(new SpinnerNumberModel(value, this.min, this.max, 1));
        spinner.setEditor(textField);
        spinner.addChangeListener((ChangeEvent e) -> {
            Object val = spinner.getValue();
            if (val instanceof Integer intVal && intVal != value) {
                setValue(intVal, true, true);
            }
        });
        FlatLafBridge.applyFlatClientProperties(spinner, 6);
        add(spinner, BorderLayout.CENTER);
    }

    public void adjustWidthToMaximumValue() {
        JTextField testTextField = new JTextField(Integer.toString(max));
        int width = testTextField.getPreferredSize().width + 24;
        int height = testTextField.getPreferredSize().height;
        textField.setPreferredSize(new Dimension(width, height));
        textField.revalidate();
    }

    @Override
    public void caretUpdate(CaretEvent e) {
        try {
            int testValue = Integer.parseInt(textField.getText().trim());
            if (testValue >= min && testValue <= max) {
                textField.setForeground(darkGreen);
                setValue(testValue, false, true);
            } else {
                textField.setForeground(Color.RED);
            }
        } catch (NumberFormatException ex) {
            textField.setForeground(Color.RED);
        }
    }

    protected void setValue(int newValue, boolean updateTextField, boolean firePropertyChange) {
        int oldValue = value;
        value = Math.max(min, Math.min(max, newValue));
        if (updateTextField) {
            textField.setText(Integer.toString(value));
            textField.setForeground(getForeground());
        }
        if (firePropertyChange && oldValue != value) {
            firePropertyChange("value", oldValue, value);
        }
    }

    public void setValue(int newValue) {
        setValue(newValue, true, true);
        spinner.setValue(Integer.valueOf(value));
    }

    public int getValue() {
        return value;
    }

    public void setMinimum(int newMinimum) {
        min = newMinimum;
        ((SpinnerNumberModel) spinner.getModel()).setMinimum(Integer.valueOf(min));
        if (value < min) {
            setValue(min);
        }
    }

    public int getMinimum() {
        return min;
    }

    public void setMaximum(int newMaximum) {
        max = newMaximum;
        ((SpinnerNumberModel) spinner.getModel()).setMaximum(Integer.valueOf(max));
        if (value > max) {
            setValue(max);
        }
    }

    public int getMaximum() {
        return max;
    }

    public java.awt.Component getSpinner() {
        return spinner;
    }

    public void setHorizontalAlignment(int alignment) {
        textField.setHorizontalAlignment(alignment);
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (textField != null) {
            textField.setFont(font);
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (spinner != null) {
            spinner.setEnabled(enabled);
        }
        if (textField != null) {
            textField.setEnabled(enabled);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        commitTypedText();
    }

    @Override
    public void focusGained(FocusEvent e) {
    }

    @Override
    public void focusLost(FocusEvent e) {
        commitTypedText();
    }

    private void commitTypedText() {
        try {
            int parsed = Integer.parseInt(textField.getText().trim());
            setValue(parsed);
        } catch (NumberFormatException ex) {
            setValue(value);
        }
    }
}
