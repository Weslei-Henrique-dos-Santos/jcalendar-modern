/*
 * Original Copyright (C) 2004 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 in JCalendar Modern.
 */
package com.toedter.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;

public class JTitlePanel extends JPanel {

    private static final long serialVersionUID = 9104873267039717087L;

    protected JPanel northPanel;
    protected JLabel label;

    public JTitlePanel() {
        this("", null, null, null);
    }

    public JTitlePanel(String title, Icon icon, JComponent content, Border outerBorder) {
        super(new BorderLayout());
        label = new JLabel(title, icon, JLabel.LEADING);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        label.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(new Color(0xF1F5F9));
        northPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xCBD5E1)));
        northPanel.add(label, BorderLayout.WEST);

        add(northPanel, BorderLayout.NORTH);
        if (content != null) {
            add(content, BorderLayout.CENTER);
        }
        if (outerBorder != null) {
            setBorder(outerBorder);
        }
    }

    public void setTitle(String title, Icon icon) {
        label.setText(title);
        label.setIcon(icon);
    }
}
