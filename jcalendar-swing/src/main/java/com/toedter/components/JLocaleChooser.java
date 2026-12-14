/*
 * Original Copyright (C) 1999 - 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (Locale.forLanguageTag, typed JComboBox<String>).
 */
package com.toedter.components;

import com.toedter.calendar.i18n.JCalendarMessages;
import java.awt.event.ItemEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JComponent;

public class JLocaleChooser extends JComboBox<String> {

    private static final long serialVersionUID = 8152430789764877431L;

    protected JComponent component;
    private final List<Locale> locales;
    private Locale locale;

    public JLocaleChooser() {
        this(null);
    }

    public JLocaleChooser(JComponent component) {
        super();
        setName("JLocaleChooser");
        this.component = component;
        this.locales = new ArrayList<>(JCalendarMessages.PRIMARY_LOCALES);
        this.locale = Locale.getDefault();
        if (!locales.contains(this.locale)) {
            locales.add(0, this.locale);
        }

        for (Locale loc : locales) {
            addItem(loc.getDisplayName(loc));
        }

        addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                int idx = getSelectedIndex();
                if (idx >= 0 && idx < locales.size()) {
                    setLocale(locales.get(idx), false);
                }
            }
        });
        setLocale(this.locale, true);
    }

    private void setLocale(Locale l, boolean select) {
        Locale oldLocale = this.locale;
        this.locale = l;
        if (select && locales != null) {
            int idx = locales.indexOf(l);
            if (idx >= 0) {
                setSelectedIndex(idx);
            }
        }
        firePropertyChange("locale", oldLocale, l);
        if (component != null) {
            component.setLocale(l);
        }
    }

    @Override
    public void setLocale(Locale l) {
        if (l != null) {
            if (locales != null && !locales.contains(l)) {
                locales.add(l);
                addItem(l.getDisplayName(l));
            }
            setLocale(l, true);
        }
    }

    @Override
    public Locale getLocale() {
        return locale != null ? locale : super.getLocale();
    }
}
