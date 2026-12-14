/*
 * JCalendar Modern - JavaBeans BeanInfo for JSpinField
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.components;

import com.toedter.calendar.BeanInfoSupport;
import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JSpinField} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JSpinFieldBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "spin-field";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JSpinField.class,
                "JSpinField",
                "Campo numérico inteiro com spinner integrado, validação em tempo real e limites mínimo/máximo.",
                BeanInfoSupport.CATEGORY_UTILITIES
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JSpinField.class, "value", "Value", "Valor inteiro atual do campo.", true, true),
                BeanInfoSupport.property(JSpinField.class, "minimum", "Minimum", "Limite inferior permitido.", true, false),
                BeanInfoSupport.property(JSpinField.class, "maximum", "Maximum", "Limite superior permitido.", true, false),
                BeanInfoSupport.property(JSpinField.class, "enabled", "Enabled", "Habilita ou desabilita o campo numérico.", true, true),
                BeanInfoSupport.property(JSpinField.class, "font", "Font", "Fonte do campo numérico.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JSpinField.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JSpinFieldBeanInfo.class, ICON_NAME, iconKind);
    }
}
