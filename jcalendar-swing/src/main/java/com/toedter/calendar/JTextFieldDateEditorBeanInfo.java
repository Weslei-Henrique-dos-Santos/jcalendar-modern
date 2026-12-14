/*
 * JCalendar Modern - JavaBeans BeanInfo for JTextFieldDateEditor
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import java.awt.Image;
import java.awt.event.ActionListener;
import java.beans.BeanDescriptor;
import java.beans.EventSetDescriptor;
import java.beans.PropertyDescriptor;
import java.beans.SimpleBeanInfo;

/**
 * JavaBeans metadata for {@link JTextFieldDateEditor} supporting Apache NetBeans GUI Builder
 * and Eclipse WindowBuilder.
 */
public class JTextFieldDateEditorBeanInfo extends SimpleBeanInfo {

    private static final String ICON_NAME = "text-field-date-editor";

    @Override
    public BeanDescriptor getBeanDescriptor() {
        return BeanInfoSupport.createBeanDescriptor(
                JTextFieldDateEditor.class,
                "JTextFieldDateEditor",
                "Campo de texto formatado para datas com validação estrita (ResolverStyle.STRICT) e máscara opcional.",
                BeanInfoSupport.CATEGORY_DATE
        );
    }

    @Override
    public PropertyDescriptor[] getPropertyDescriptors() {
        return BeanInfoSupport.compact(
                BeanInfoSupport.property(JTextFieldDateEditor.class, "date", "Date", "Data editada no campo (java.util.Date).", true, true),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "localDate", "LocalDate", "Data editada no campo (java.time.LocalDate).", true, true),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "dateFormatString", "Date Format String", "Padrão de data aceito pelo editor (ex.: dd/MM/yyyy).", true, false),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "maskVisible", "Mask Visible", "Ativa ou desativa a máscara de digitação.", true, false),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "minSelectableDate", "Min Selectable Date", "Data mínima aceita na validação.", false, false),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "maxSelectableDate", "Max Selectable Date", "Data máxima aceita na validação.", false, false),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "locale", "Locale", "Localidade de formatação da data.", true, true),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "editable", "Editable", "Permite ou bloqueia digitação manual.", false, true),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "enabled", "Enabled", "Habilita ou desabilita o campo.", true, true),
                BeanInfoSupport.property(JTextFieldDateEditor.class, "font", "Font", "Fonte do campo de texto.", false, true)
        );
    }

    @Override
    public EventSetDescriptor[] getEventSetDescriptors() {
        return BeanInfoSupport.compactEvents(
                BeanInfoSupport.propertyChangeEventSet(JTextFieldDateEditor.class),
                BeanInfoSupport.eventSet(
                        JTextFieldDateEditor.class,
                        "action",
                        ActionListener.class,
                        "actionPerformed",
                        "addActionListener",
                        "removeActionListener",
                        "Action",
                        "Disparado ao pressionar Enter para confirmar a data digitada."
                )
        );
    }

    @Override
    public int getDefaultPropertyIndex() {
        return 0;
    }

    @Override
    public Image getIcon(int iconKind) {
        return BeanInfoSupport.loadIcon(JTextFieldDateEditorBeanInfo.class, ICON_NAME, iconKind);
    }
}
