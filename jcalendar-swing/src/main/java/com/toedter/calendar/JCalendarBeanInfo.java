/*
 * JCalendar Modern - JavaBeans BeanInfo for JCalendar
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JCalendar} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JCalendarBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "calendar";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JCalendar.class,
                "JCalendar",
                "Calendário visual Java 21 Swing com suporte a java.time, feriados, temas e compatibilidade JCalendar 1.4.",
                BeanInfoSupport.CATEGORY_CALENDAR
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JCalendar.class, "date", "Date", "Data selecionada (java.util.Date legado).", true, true),
                BeanInfoSupport.property(JCalendar.class, "localDate", "LocalDate", "Data selecionada na API java.time.LocalDate.", true, true),
                BeanInfoSupport.property(JCalendar.class, "calendar", "Calendar", "Calendário selecionado (java.util.Calendar).", false, true),
                BeanInfoSupport.property(JCalendar.class, "locale", "Locale", "Localidade de exibição (meses, dias da semana e botões).", true, true),
                BeanInfoSupport.property(JCalendar.class, "weekOfYearVisible", "Week of Year Visible", "Exibe a coluna com o número da semana no ano.", true, true),
                BeanInfoSupport.property(JCalendar.class, "todayButtonVisible", "Today Button Visible", "Exibe o botão rápido 'Hoje' no rodapé.", true, false),
                BeanInfoSupport.property(JCalendar.class, "nullDateButtonVisible", "Null Date Button Visible", "Exibe o botão para limpar a data selecionada.", false, false),
                BeanInfoSupport.property(JCalendar.class, "todayButtonText", "Today Button Text", "Texto personalizado do botão 'Hoje'.", false, false),
                BeanInfoSupport.property(JCalendar.class, "nullDateButtonText", "Null Date Button Text", "Texto personalizado do botão de data nula.", false, false),
                BeanInfoSupport.property(JCalendar.class, "minSelectableDate", "Min Selectable Date", "Data mínima permitida para seleção.", false, false),
                BeanInfoSupport.property(JCalendar.class, "maxSelectableDate", "Max Selectable Date", "Data máxima permitida para seleção.", false, false),
                BeanInfoSupport.property(JCalendar.class, "decorationBackgroundVisible", "Decoration Background Visible", "Exibe fundo colorido no cabeçalho dos dias.", false, false),
                BeanInfoSupport.property(JCalendar.class, "decorationBordersVisible", "Decoration Borders Visible", "Exibe bordas no cabeçalho dos dias.", false, false),
                BeanInfoSupport.property(JCalendar.class, "sundayForeground", "Sunday Foreground", "Cor do texto para domingos.", false, false),
                BeanInfoSupport.property(JCalendar.class, "weekdayForeground", "Weekday Foreground", "Cor do texto para cabeçalho dos dias úteis.", false, false),
                BeanInfoSupport.property(JCalendar.class, "decorationBackgroundColor", "Decoration Background Color", "Cor de fundo da barra de cabeçalho.", false, false),
                BeanInfoSupport.property(JCalendar.class, "maxDayCharacters", "Max Day Characters", "Quantidade máxima de caracteres no rótulo do dia da semana.", false, false),
                BeanInfoSupport.property(JCalendar.class, "enabled", "Enabled", "Habilita ou desabilita a interação do calendário.", true, true),
                BeanInfoSupport.property(JCalendar.class, "font", "Font", "Fonte utilizada nos controles do calendário.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JCalendar.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JCalendarBeanInfo.class, ICON_NAME, iconKind);
    }
}
