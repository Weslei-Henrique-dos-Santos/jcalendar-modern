/*
 * JCalendar Modern - JavaBeans BeanInfo for JDateChooser
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JDateChooser} supporting Apache NetBeans GUI Builder,
 * Eclipse WindowBuilder, and OpenSwing DateControl compatibility.
 */
public class JDateChooserBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "date-chooser";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JDateChooser.class,
                "JDateChooser",
                "Campo de seleção de data com calendário popup, máscara configurável e compatibilidade OpenSwing.",
                BeanInfoSupport.CATEGORY_DATE
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JDateChooser.class, "date", "Date", "Data selecionada (java.util.Date legado).", true, true),
                BeanInfoSupport.property(JDateChooser.class, "localDate", "LocalDate", "Data selecionada (java.time.LocalDate).", true, true),
                BeanInfoSupport.property(JDateChooser.class, "dateFormatString", "Date Format String", "Padrão de formatação da data (ex.: dd/MM/yyyy).", true, false),
                BeanInfoSupport.property(JDateChooser.class, "calendar", "Calendar", "Instância Calendar correspondente à data selecionada.", false, true),
                BeanInfoSupport.property(JDateChooser.class, "minSelectableDate", "Min Selectable Date", "Data mínima aceita pelo seletor.", false, false),
                BeanInfoSupport.property(JDateChooser.class, "maxSelectableDate", "Max Selectable Date", "Data máxima aceita pelo seletor.", false, false),
                BeanInfoSupport.property(JDateChooser.class, "locale", "Locale", "Localidade aplicada ao campo e ao calendário popup.", true, true),
                BeanInfoSupport.property(JDateChooser.class, "enabled", "Enabled", "Habilita ou desabilita o seletor de data.", true, true),
                BeanInfoSupport.property(JDateChooser.class, "font", "Font", "Fonte aplicada ao campo de data e calendário.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JDateChooser.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JDateChooserBeanInfo.class, ICON_NAME, iconKind);
    }
}
