/*
 * JCalendar Modern - JavaBeans BeanInfo for JYearChooser
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JYearChooser} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JYearChooserBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "year-chooser";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JYearChooser.class,
                "JYearChooser",
                "Seletor numérico de ano com limites configuráveis e integração com JDayChooser.",
                BeanInfoSupport.CATEGORY_CALENDAR
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JYearChooser.class, "year", "Year", "Ano atualmente selecionado.", true, true),
                BeanInfoSupport.property(JYearChooser.class, "startYear", "Start Year", "Menor ano permitido no seletor.", true, false),
                BeanInfoSupport.property(JYearChooser.class, "endYear", "End Year", "Maior ano permitido no seletor.", true, false),
                BeanInfoSupport.property(JYearChooser.class, "minimum", "Minimum", "Valor mínimo numérico do spinner.", false, false),
                BeanInfoSupport.property(JYearChooser.class, "maximum", "Maximum", "Valor máximo numérico do spinner.", false, false),
                BeanInfoSupport.property(JYearChooser.class, "enabled", "Enabled", "Habilita ou desabilita a edição do ano.", true, true),
                BeanInfoSupport.property(JYearChooser.class, "font", "Font", "Fonte do campo numérico.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JYearChooser.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JYearChooserBeanInfo.class, ICON_NAME, iconKind);
    }
}
