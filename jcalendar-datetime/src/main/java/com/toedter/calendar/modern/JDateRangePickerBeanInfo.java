/*
 * JCalendar Modern - JavaBeans BeanInfo for JDateRangePicker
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
 * JavaBeans metadata for {@link JDateRangePicker} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JDateRangePickerBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "date-range-picker";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JDateRangePicker.class,
                "JDateRangePicker",
                "Seletor de intervalo de datas (DateRange / LocalDate) com atalhos rápidos e validação cronológica.",
                BeanInfoSupport.CATEGORY_RANGE
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JDateRangePicker.class, "dateRange", "Date Range", "Intervalo de datas imutável atualmente selecionado.", true, true),
                BeanInfoSupport.property(JDateRangePicker.class, "startDate", "Start Date", "Data inicial do período selecionado.", true, false),
                BeanInfoSupport.property(JDateRangePicker.class, "endDate", "End Date", "Data final do período selecionado.", true, false),
                BeanInfoSupport.property(JDateRangePicker.class, "minimumDate", "Minimum Date", "Data mínima aceita para início do intervalo.", false, false),
                BeanInfoSupport.property(JDateRangePicker.class, "maximumDate", "Maximum Date", "Data máxima aceita para término do intervalo.", false, false),
                BeanInfoSupport.property(JDateRangePicker.class, "locale", "Locale", "Localidade aplicada aos seletores e presets.", true, true),
                BeanInfoSupport.property(JDateRangePicker.class, "enabled", "Enabled", "Habilita ou desabilita o seletor de período.", true, true),
                BeanInfoSupport.property(JDateRangePicker.class, "font", "Font", "Fonte do seletor de período.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JDateRangePicker.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JDateRangePickerBeanInfo.class, ICON_NAME, iconKind);
    }
}
