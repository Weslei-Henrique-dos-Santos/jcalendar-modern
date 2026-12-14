/*
 * Original Copyright (C) 2006 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (strict DateTimeFormatter parsing, ResolverStyle.STRICT, mask support)
 * with full JCalendar 1.4 & OpenSwing binary/source compatibility.
 */
package com.toedter.calendar;

import com.toedter.calendar.core.JavaTimeConverters;
import com.toedter.calendar.i18n.JCalendarMessages;
import com.toedter.calendar.theme.FlatLafBridge;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.text.DefaultFormatterFactory;
import javax.swing.text.MaskFormatter;

public class JTextFieldDateEditor extends JFormattedTextField
        implements IDateEditor, CaretListener, FocusListener, ActionListener {

    private static final long serialVersionUID = -8901842591101625304L;

    protected LocalDate localDate;
    protected String datePattern;
    protected String maskPattern;
    protected char placeholder;
    protected boolean isMaskVisible;
    protected Locale locale;
    protected final DateUtil dateUtil = new DateUtil();
    protected Color darkGreen = new Color(0, 128, 55);
    protected Color validForeground = new Color(0, 128, 55);
    protected Color invalidForeground = new Color(200, 30, 30);

    private boolean ignoreDatePatternChange;

    public JTextFieldDateEditor() {
        this(false, null, null, ' ');
    }

    public JTextFieldDateEditor(String datePattern, String maskPattern, char placeholder) {
        this(true, datePattern, maskPattern, placeholder);
    }

    public JTextFieldDateEditor(boolean showMask, String datePattern, String maskPattern, char placeholder) {
        super();
        setName("JTextFieldDateEditor");
        this.locale = Locale.getDefault();
        this.datePattern = datePattern;
        this.maskPattern = maskPattern != null ? maskPattern : createMaskFromDatePattern(datePattern);
        this.placeholder = placeholder;
        this.isMaskVisible = showMask;
        FlatLafBridge.applyFlatClientProperties(this, 6);
        configureMask();

        addCaretListener(this);
        addFocusListener(this);
        addActionListener(this);
    }

    public String createMaskFromDatePattern(String pattern) {
        if (pattern == null || pattern.isBlank()) {
            return null;
        }
        String symbols = "GyMdkHmsSEDFwWahKzZ";
        StringBuilder mask = new StringBuilder();
        for (int i = 0; i < pattern.length(); i++) {
            char ch = pattern.charAt(i);
            if (symbols.indexOf(ch) >= 0) {
                mask.append('#');
            } else {
                mask.append(ch);
            }
        }
        return mask.toString();
    }

    public boolean isMaskVisible() {
        return isMaskVisible;
    }

    public void setMaskVisible(boolean isMaskVisible) {
        this.isMaskVisible = isMaskVisible;
        configureMask();
    }

    private void configureMask() {
        if (isMaskVisible && maskPattern != null && !maskPattern.isBlank()) {
            try {
                MaskFormatter mf = new MaskFormatter(maskPattern);
                mf.setPlaceholderCharacter(placeholder);
                mf.setAllowsInvalid(false);
                mf.setOverwriteMode(true);
                setFormatterFactory(new DefaultFormatterFactory(mf));
            } catch (Exception ignored) {
                // Keep default formatter if invalid mask supplied
            }
        } else {
            setFormatterFactory(null);
        }
    }

    private DateTimeFormatter activeFormatter() {
        if (datePattern != null && !datePattern.isBlank()) {
            String strictPattern = datePattern.replace("yyyy", "uuuu");
            return DateTimeFormatter.ofPattern(strictPattern, getLocale())
                    .withResolverStyle(ResolverStyle.STRICT);
        }
        return JCalendarMessages.defaultDateFormatter(getLocale());
    }

    private void parseAndCommit() {
        String text = getText();
        if (text == null || text.isBlank()
                || (isMaskVisible && maskPattern != null && placeholder != ' ' && text.indexOf(placeholder) >= 0)) {
            setLocalDateInternal(null, true);
            setToolTipText(null);
            return;
        }
        try {
            LocalDate parsed = LocalDate.parse(text.trim(), activeFormatter());
            if (!dateUtil.checkLocalDate(parsed)) {
                setForeground(invalidForeground);
                setToolTipText(JCalendarMessages.get(getLocale(), "validation.outOfRange", "Date out of range"));
                return;
            }
            setForeground(validForeground);
            setToolTipText(null);
            setLocalDateInternal(parsed, true);
        } catch (DateTimeParseException ex) {
            setForeground(invalidForeground);
            setToolTipText(JCalendarMessages.get(getLocale(), "validation.invalidDate", "Invalid date"));
        }
    }

    @Override
    public void caretUpdate(CaretEvent event) {
        if (ignoreDatePatternChange) {
            return;
        }
        String text = getText();
        if (text == null || text.isBlank()) {
            return;
        }
        try {
            LocalDate parsed = LocalDate.parse(text.trim(), activeFormatter());
            if (dateUtil.checkLocalDate(parsed)) {
                setForeground(validForeground);
                setToolTipText(null);
            } else {
                setForeground(invalidForeground);
            }
        } catch (DateTimeParseException ex) {
            setForeground(invalidForeground);
        }
    }

    @Override
    public void focusGained(FocusEvent e) {
    }

    @Override
    public void focusLost(FocusEvent focusEvent) {
        parseAndCommit();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        parseAndCommit();
    }

    @Override
    public Date getDate() {
        return JavaTimeConverters.toLegacyDate(localDate);
    }

    @Override
    public void setDate(Date date) {
        setDate(date, true);
    }

    protected void setDate(Date date, boolean firePropertyChange) {
        setLocalDateInternal(JavaTimeConverters.toLocalDate(date), firePropertyChange);
    }

    @Override
    public LocalDate getLocalDate() {
        return localDate;
    }

    @Override
    public void setLocalDate(LocalDate nextDate) {
        setLocalDateInternal(nextDate, true);
    }

    private void setLocalDateInternal(LocalDate nextDate, boolean firePropertyChange) {
        if (nextDate != null && !dateUtil.checkLocalDate(nextDate)) {
            return;
        }
        LocalDate old = this.localDate;
        this.localDate = nextDate;
        ignoreDatePatternChange = true;
        try {
            if (nextDate == null) {
                setText("");
            } else {
                setText(activeFormatter().format(nextDate));
                setForeground(validForeground);
            }
        } finally {
            ignoreDatePatternChange = false;
        }
        if (firePropertyChange && !Objects.equals(old, nextDate)) {
            firePropertyChange("date",
                    JavaTimeConverters.toLegacyDate(old),
                    JavaTimeConverters.toLegacyDate(nextDate));
            firePropertyChange("localDate", old, nextDate);
        }
    }

    @Override
    public void setDateFormatString(String dateFormatString) {
        this.datePattern = dateFormatString;
        if (isMaskVisible && dateFormatString != null && !dateFormatString.isBlank()) {
            this.maskPattern = createMaskFromDatePattern(dateFormatString);
            configureMask();
        }
        if (localDate != null) {
            ignoreDatePatternChange = true;
            try {
                setText(activeFormatter().format(localDate));
            } finally {
                ignoreDatePatternChange = false;
            }
        }
    }

    @Override
    public String getDateFormatString() {
        return datePattern != null ? datePattern : "";
    }

    @Override
    public void setSelectableDateRange(Date min, Date max) {
        dateUtil.setSelectableDateRange(min, max);
    }

    @Override
    public Date getMaxSelectableDate() {
        return dateUtil.getMaxSelectableDate();
    }

    @Override
    public Date getMinSelectableDate() {
        return dateUtil.getMinSelectableDate();
    }

    @Override
    public void setMaxSelectableDate(Date max) {
        dateUtil.setMaxSelectableDate(max);
    }

    @Override
    public void setMinSelectableDate(Date min) {
        dateUtil.setMinSelectableDate(min);
    }

    @Override
    public JComponent getUiComponent() {
        return this;
    }

    @Override
    public Locale getLocale() {
        return locale != null ? locale : super.getLocale();
    }

    @Override
    public void setLocale(Locale locale) {
        if (locale != null) {
            this.locale = locale;
            super.setLocale(locale);
            if (localDate != null) {
                ignoreDatePatternChange = true;
                try {
                    setText(activeFormatter().format(localDate));
                } finally {
                    ignoreDatePatternChange = false;
                }
            }
        }
    }
}
