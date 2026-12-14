/*
 * JCalendar Modern - JavaBeans BeanInfo for JSpinnerDateEditor
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;
import javax.swing.event.ChangeListener;

/**
 * JavaBeans metadata for {@link JSpinnerDateEditor} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JSpinnerDateEditorBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "spinner-date-editor";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JSpinnerDateEditor.class,
                "JSpinnerDateEditor",
                "Editor de data baseado em JSpinner com formato configurável e compatibilidade OpenSwing.",
                BeanInfoSupport.CATEGORY_DATE
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JSpinnerDateEditor.class, "date", "Date", "Data atual do spinner (java.util.Date).", true, true),
                BeanInfoSupport.property(JSpinnerDateEditor.class, "dateFormatString", "Date Format String", "Padrão de formatação exibido no spinner.", true, false),
                BeanInfoSupport.property(JSpinnerDateEditor.class, "minSelectableDate", "Min Selectable Date", "Data mínima aceita pelo spinner.", false, false),
                BeanInfoSupport.property(JSpinnerDateEditor.class, "maxSelectableDate", "Max Selectable Date", "Data máxima aceita pelo spinner.", false, false),
                BeanInfoSupport.property(JSpinnerDateEditor.class, "locale", "Locale", "Localidade aplicada ao editor.", true, true),
                BeanInfoSupport.property(JSpinnerDateEditor.class, "enabled", "Enabled", "Habilita ou desabilita o editor spinner.", true, true),
                BeanInfoSupport.property(JSpinnerDateEditor.class, "font", "Font", "Fonte do editor spinner.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(
                BeanInfoSupport.propertyChangeEventSet(JSpinnerDateEditor.class),
                BeanInfoSupport.eventSet(
                        JSpinnerDateEditor.class,
                        "change",
                        ChangeListener.class,
                        "stateChanged",
                        "addChangeListener",
                        "removeChangeListener",
                        "Change",
                        "Disparado quando o valor do spinner é incrementado ou alterado."
                )
        );
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JSpinnerDateEditorBeanInfo.class, ICON_NAME, iconKind);
    }
}
