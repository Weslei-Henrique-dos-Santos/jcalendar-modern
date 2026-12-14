/*
 * JCalendar Modern - JavaBeans BeanInfo for JDayChooser
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JDayChooser} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JDayChooserBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "day-chooser";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JDayChooser.class,
                "JDayChooser",
                "Grade mensal de seleção de dias com suporte a feriados, bloqueio de fins de semana e eventos.",
                BeanInfoSupport.CATEGORY_CALENDAR
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JDayChooser.class, "day", "Day", "Dia do mês atualmente selecionado (1-31).", true, true),
                BeanInfoSupport.property(JDayChooser.class, "localDate", "LocalDate", "Data completa selecionada na grade.", true, true),
                BeanInfoSupport.property(JDayChooser.class, "weekOfYearVisible", "Week of Year Visible", "Exibe coluna lateral com números das semanas.", true, true),
                BeanInfoSupport.property(JDayChooser.class, "dayBordersVisible", "Day Borders Visible", "Exibe bordas nas células de cada dia.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "decorationBackgroundVisible", "Decoration Background Visible", "Exibe cor de fundo na faixa dos dias da semana.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "decorationBordersVisible", "Decoration Borders Visible", "Exibe borda na faixa de cabeçalho.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "weekendsDisabled", "Weekends Disabled", "Desabilita seleção de sábados e domingos.", true, false),
                BeanInfoSupport.property(JDayChooser.class, "maxDayCharacters", "Max Day Characters", "Número máximo de letras exibidas no cabeçalho do dia.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "sundayForeground", "Sunday Foreground", "Cor de destaque para domingos.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "weekdayForeground", "Weekday Foreground", "Cor do cabeçalho de dias úteis.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "decorationBackgroundColor", "Decoration Background Color", "Cor de fundo da área de cabeçalho.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "minSelectableDate", "Min Selectable Date", "Limite mínimo de data selecionável.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "maxSelectableDate", "Max Selectable Date", "Limite máximo de data selecionável.", false, false),
                BeanInfoSupport.property(JDayChooser.class, "locale", "Locale", "Localidade utilizada para nomes de dias e primeiro dia da semana.", true, true),
                BeanInfoSupport.property(JDayChooser.class, "enabled", "Enabled", "Habilita ou desabilita os botões de dias.", true, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(BeanInfoSupport.propertyChangeEventSet(JDayChooser.class));
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JDayChooserBeanInfo.class, ICON_NAME, iconKind);
    }
}
