/*
 * JCalendar Modern - JavaBeans BeanInfo for JMonthChooser
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JMonthChooser} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JMonthChooserBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "month-chooser";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JMonthChooser.class,
                "JMonthChooser",
                "Seletor de mês localizado (0-11) com combo tipado e spinner opcional.",
                BeanInfoSupport.CATEGORY_CALENDAR
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JMonthChooser.class, "month", "Month", "Mês selecionado (0 = janeiro até 11 = dezembro).", true, true),
                BeanInfoSupport.property(JMonthChooser.class, "locale", "Locale", "Localidade usada para exibir os nomes dos meses.", true, true),
                BeanInfoSupport.property(JMonthChooser.class, "enabled", "Enabled", "Habilita ou desabilita o seletor de mês.", true, true),
                BeanInfoSupport.property(JMonthChooser.class, "font", "Font", "Fonte do combo de meses.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JMonthChooser.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JMonthChooserBeanInfo.class, ICON_NAME, iconKind);
    }
}
