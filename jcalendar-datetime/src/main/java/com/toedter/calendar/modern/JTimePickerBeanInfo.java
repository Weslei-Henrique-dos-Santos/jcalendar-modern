/*
 * JCalendar Modern - JavaBeans BeanInfo for JTimePicker
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.modern;

import com.toedter.calendar.BeanInfoSupport;
import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JTimePicker} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JTimePickerBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "time-picker";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JTimePicker.class,
                "JTimePicker",
                "Seletor de horário baseado em java.time.LocalTime com formato 24h/12h, segundos e relógio analógico.",
                BeanInfoSupport.CATEGORY_TIME
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JTimePicker.class, "time", "Time", "Horário selecionado (java.time.LocalTime).", true, true),
                BeanInfoSupport.property(JTimePicker.class, "use24HourFormat", "Use 24-Hour Format", "Alterna entre formato 24h e 12h AM/PM.", true, false),
                BeanInfoSupport.property(JTimePicker.class, "secondsVisible", "Seconds Visible", "Exibe o seletor de segundos.", true, false),
                BeanInfoSupport.property(JTimePicker.class, "analogClockVisible", "Analog Clock Visible", "Exibe o mostrador analógico interativo.", true, false),
                BeanInfoSupport.property(JTimePicker.class, "minuteStep", "Minute Step", "Incremento em minutos (1 a 30).", true, false),
                BeanInfoSupport.property(JTimePicker.class, "minimumTime", "Minimum Time", "Horário mínimo permitido.", false, false),
                BeanInfoSupport.property(JTimePicker.class, "maximumTime", "Maximum Time", "Horário máximo permitido.", false, false),
                BeanInfoSupport.property(JTimePicker.class, "enabled", "Enabled", "Habilita ou desabilita o seletor de horário.", true, true),
                BeanInfoSupport.property(JTimePicker.class, "font", "Font", "Fonte do componente.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JTimePicker.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JTimePickerBeanInfo.class, ICON_NAME, iconKind);
    }
}
