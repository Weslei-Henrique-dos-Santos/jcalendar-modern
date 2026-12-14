/*
 * JCalendar Modern - JavaBeans BeanInfo for JDateTimePicker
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
 * JavaBeans metadata for {@link JDateTimePicker} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JDateTimePickerBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "date-time-picker";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JDateTimePicker.class,
                "JDateTimePicker",
                "Seletor integrado de data e hora (java.time.LocalDateTime) com calendário, relógio e validação de limites.",
                BeanInfoSupport.CATEGORY_TIME
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JDateTimePicker.class, "dateTime", "DateTime", "Data e hora selecionadas (java.time.LocalDateTime).", true, true),
                BeanInfoSupport.property(JDateTimePicker.class, "timeVisible", "Time Visible", "Exibe ou oculta a parte de horário.", true, false),
                BeanInfoSupport.property(JDateTimePicker.class, "secondsVisible", "Seconds Visible", "Exibe segundos na edição e formatação.", true, false),
                BeanInfoSupport.property(JDateTimePicker.class, "use24HourFormat", "Use 24-Hour Format", "Usa formato 24h ou 12h AM/PM.", true, false),
                BeanInfoSupport.property(JDateTimePicker.class, "minuteStep", "Minute Step", "Passo de minutos no seletor de horário.", true, false),
                BeanInfoSupport.property(JDateTimePicker.class, "dateTimeFormatPattern", "DateTime Format Pattern", "Padrão customizado de formatação (ex.: dd/MM/yyyy HH:mm).", false, false),
                BeanInfoSupport.property(JDateTimePicker.class, "minimumDateTime", "Minimum DateTime", "Data e hora mínimas permitidas.", false, false),
                BeanInfoSupport.property(JDateTimePicker.class, "maximumDateTime", "Maximum DateTime", "Data e hora máximas permitidas.", false, false),
                BeanInfoSupport.property(JDateTimePicker.class, "locale", "Locale", "Localidade do calendário e formatação.", true, true),
                BeanInfoSupport.property(JDateTimePicker.class, "enabled", "Enabled", "Habilita ou desabilita o seletor.", true, true),
                BeanInfoSupport.property(JDateTimePicker.class, "font", "Font", "Fonte do campo de data e hora.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JDateTimePicker.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JDateTimePickerBeanInfo.class, ICON_NAME, iconKind);
    }
}
