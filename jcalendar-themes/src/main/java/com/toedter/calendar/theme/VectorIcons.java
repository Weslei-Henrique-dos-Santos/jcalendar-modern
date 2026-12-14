/*
 * JCalendar Modern - HiDPI Vector Icons
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.Icon;

/**
 * Resolution-independent {@link Icon} factories rendered via Java2D
 * to replace legacy 16x16 GIF icons on HiDPI displays.
 */
public final class VectorIcons {

    private VectorIcons() {
    }

    /**
     * Converts any {@link Icon} to a translucent {@link Image} for NetBeans Matisse
     * Palette {@code BeanInfo#getIcon(int)} rendering.
     */
    public static Image toAwtImage(Icon icon) {
        int w = Math.max(16, icon.getIconWidth());
        int h = Math.max(16, icon.getIconHeight());
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        try {
            icon.paintIcon(null, g2, 0, 0);
        } finally {
            g2.dispose();
        }
        return img;
    }

    public static Icon calendarIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(color != null ? color : (c != null ? c.getForeground() : Color.DARK_GRAY));
                    float stroke = Math.max(1.2f, size / 12f);
                    g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    float pad = size * 0.14f;
                    float w = size - pad * 2;
                    float h = size - pad * 2.4f;
                    float top = y + pad * 1.4f;
                    g2.draw(new RoundRectangle2D.Float(x + pad, top, w, h, size * 0.18f, size * 0.18f));
                    g2.draw(new Line2D.Float(x + pad, top + h * 0.34f, x + pad + w, top + h * 0.34f));
                    g2.draw(new Line2D.Float(x + pad + w * 0.28f, y + pad * 0.6f, x + pad + w * 0.28f, top + h * 0.14f));
                    g2.draw(new Line2D.Float(x + pad + w * 0.72f, y + pad * 0.6f, x + pad + w * 0.72f, top + h * 0.14f));
                } finally {
                    g2.dispose();
                }
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static Icon clockIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(color != null ? color : (c != null ? c.getForeground() : Color.DARK_GRAY));
                    float stroke = Math.max(1.2f, size / 12f);
                    g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int pad = Math.max(2, Math.round(size * 0.12f));
                    int d = size - pad * 2;
                    g2.drawOval(x + pad, y + pad, d, d);
                    int cx = x + size / 2;
                    int cy = y + size / 2;
                    g2.drawLine(cx, cy, cx, cy - Math.round(d * 0.28f));
                    g2.drawLine(cx, cy, cx + Math.round(d * 0.22f), cy + Math.round(d * 0.12f));
                } finally {
                    g2.dispose();
                }
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static Icon chevronLeftIcon(int size, Color color) {
        return chevronIcon(size, color, true);
    }

    public static Icon chevronRightIcon(int size, Color color) {
        return chevronIcon(size, color, false);
    }

    private static Icon chevronIcon(int size, Color color, boolean left) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(color != null ? color : (c != null ? c.getForeground() : Color.DARK_GRAY));
                    g2.setStroke(new BasicStroke(Math.max(1.4f, size / 10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    float midY = y + size / 2f;
                    float padX = size * 0.32f;
                    float padY = size * 0.24f;
                    if (left) {
                        g2.draw(new Line2D.Float(x + size - padX, y + padY, x + padX, midY));
                        g2.draw(new Line2D.Float(x + padX, midY, x + size - padX, y + size - padY));
                    } else {
                        g2.draw(new Line2D.Float(x + padX, y + padY, x + size - padX, midY));
                        g2.draw(new Line2D.Float(x + size - padX, midY, x + padX, y + size - padY));
                    }
                } finally {
                    g2.dispose();
                }
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}
