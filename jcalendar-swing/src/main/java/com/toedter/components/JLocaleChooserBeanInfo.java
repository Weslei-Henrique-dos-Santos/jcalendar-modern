/*
 * JCalendar Modern - JavaBeans BeanInfo for JLocaleChooser
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.components;

import com.toedter.calendar.BeanInfoSupport;
import java.awt.Image;
import java.awt.event.ItemListener;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JLocaleChooser} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JLocaleChooserBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "locale-chooser";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JLocaleChooser.class,
                "JLocaleChooser",
                "Combo tipado para seleção dinâmica de localidade (pt-BR, pt-PT, en-US, es-ES, de-DE, fr-FR).",
                BeanInfoSupport.CATEGORY_UTILITIES
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JLocaleChooser.class, "locale", "Locale", "Localidade atualmente selecionada.", true, true),
                BeanInfoSupport.property(JLocaleChooser.class, "enabled", "Enabled", "Habilita ou desabilita a troca de idioma.", true, true),
                BeanInfoSupport.property(JLocaleChooser.class, "font", "Font", "Fonte do seletor de localidade.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(
                BeanInfoSupport.propertyChangeEventSet(JLocaleChooser.class),
                BeanInfoSupport.eventSet(
                        JLocaleChooser.class,
                        "item",
                        ItemListener.class,
                        "itemStateChanged",
                        "addItemListener",
                        "removeItemListener",
                        "Item State Changed",
                        "Disparado quando o usuário escolhe outra localidade."
                )
        );
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JLocaleChooserBeanInfo.class, ICON_NAME, iconKind);
    }
}
