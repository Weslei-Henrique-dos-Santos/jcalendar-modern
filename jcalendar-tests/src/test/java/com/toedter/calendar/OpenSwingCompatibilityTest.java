/*
 * JCalendar Modern - JCalendar 1.4 & OpenSwing Binary Compatibility Tests (JUnit 5)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import static org.junit.jupiter.api.Assertions.*;

import com.toedter.calendar.core.JavaTimeConverters;
import com.toedter.calendar.theme.FlatLafBridge;
import java.awt.image.BufferedImage;
import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyChangeListener;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.UIManager;
import org.junit.jupiter.api.Test;

/**
 * Verifies strict binary and behavioral compatibility with JCalendar 1.4.x
 * and OpenSwing {@code org.openswing.swing.client.DateControl}.
 */
class OpenSwingCompatibilityTest {

    @Test
    void verifiesAllLegacyJDateChooserBinaryConstructorsAndMethods() throws Exception {
        Constructor<JDateChooser> noArg = JDateChooser.class.getConstructor();
        Constructor<JDateChooser> editorCtor = JDateChooser.class.getConstructor(IDateEditor.class);
        Constructor<JDateChooser> dateCtor = JDateChooser.class.getConstructor(Date.class);
        Constructor<JDateChooser> dateFmtCtor = JDateChooser.class.getConstructor(Date.class, String.class);
        Constructor<JDateChooser> dateFmtEditorCtor =
                JDateChooser.class.getConstructor(Date.class, String.class, IDateEditor.class);
        Constructor<JDateChooser> maskCtor =
                JDateChooser.class.getConstructor(String.class, String.class, char.class);
        Constructor<JDateChooser> fullCtor = JDateChooser.class.getConstructor(
                JCalendar.class, Date.class, String.class, IDateEditor.class);

        assertNotNull(noArg);
        assertNotNull(editorCtor);
        assertNotNull(dateCtor);
        assertNotNull(dateFmtCtor);
        assertNotNull(dateFmtEditorCtor);
        assertNotNull(maskCtor);
        assertNotNull(fullCtor);

        Method setImageIcon = JDateChooser.class.getMethod("setIcon", ImageIcon.class);
        Method getCalendarButton = JDateChooser.class.getMethod("getCalendarButton");
        Method cleanup = JDateChooser.class.getMethod("cleanup");
        assertNotNull(setImageIcon);
        assertNotNull(getCalendarButton);
        assertNotNull(cleanup);
    }

    @Test
    void instantiatesJDateChooserWithoutParameters() {
        JDateChooser chooser = new JDateChooser();
        assertNotNull(chooser.getDateEditor());
        assertNotNull(chooser.getJCalendar());
        assertNotNull(chooser.getCalendarButton());
        assertTrue(chooser.getDateEditor() instanceof JTextFieldDateEditor);
        assertNull(chooser.getDate());
    }

    @Test
    void instantiatesJDateChooserWithCustomIDateEditorPreservingInstance() {
        LegacyOpenSwingStyleEditor customEditor = new LegacyOpenSwingStyleEditor();
        JDateChooser chooser = new JDateChooser(customEditor);

        assertSame(customEditor, chooser.getDateEditor(),
                "JDateChooser(IDateEditor) must preserve the exact IDateEditor instance supplied");

        Date expected = JavaTimeConverters.toLegacyDate(LocalDate.of(2026, 9, 15));
        AtomicReference<Date> fired = new AtomicReference<>();
        chooser.addPropertyChangeListener("date", evt -> fired.set((Date) evt.getNewValue()));

        chooser.setDate(expected);
        assertEquals(expected, customEditor.getDate());
        assertEquals(expected, chooser.getDate());
        assertEquals(expected, fired.get());

        // Simulates OpenSwing styling the calendar button and swapping icon with ImageIcon
        ImageIcon icon = new ImageIcon(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB));
        chooser.setIcon(icon);
        assertSame(icon, chooser.getCalendarButton().getIcon());
        chooser.cleanup();
    }

    @Test
    void instantiatesWithJTextFieldDateEditorAndJSpinnerDateEditor() {
        JTextFieldDateEditor textEditor = new JTextFieldDateEditor(true, "dd/MM/yyyy", "##/##/####", '_');
        Date d1 = JavaTimeConverters.toLegacyDate(LocalDate.of(2026, 4, 21));
        JDateChooser textChooser = new JDateChooser(d1, "dd/MM/yyyy", textEditor);
        assertSame(textEditor, textChooser.getDateEditor());
        assertEquals(LocalDate.of(2026, 4, 21), textChooser.getLocalDate());
        assertTrue(textEditor.isMaskVisible());
        assertEquals("##/##/####", textEditor.createMaskFromDatePattern("dd/MM/yyyy"));

        JSpinnerDateEditor spinnerEditor = new JSpinnerDateEditor();
        JDateChooser spinnerChooser = new JDateChooser(spinnerEditor);
        Date d2 = JavaTimeConverters.toLegacyDate(LocalDate.of(2026, 11, 15));
        spinnerChooser.setDate(d2);
        assertSame(spinnerEditor, spinnerChooser.getDateEditor());
        assertEquals(LocalDate.of(2026, 11, 15), spinnerChooser.getLocalDate());
    }

    @Test
    void verifiesNetBeansGuiBuilderBeanInfoContract() throws Exception {
        BeanInfo info = Introspector.getBeanInfo(JDateChooser.class);
        assertNotNull(info.getBeanDescriptor());
        assertEquals(JDateChooser.class, info.getBeanDescriptor().getBeanClass());
        assertNotNull(info.getIcon(BeanInfo.ICON_COLOR_16x16));
        assertNotNull(info.getIcon(BeanInfo.ICON_COLOR_32x32));
        assertTrue(info.getPropertyDescriptors().length > 0);
    }

    @Test
    void worksWithStandardSwingLookAndFeelAndOptionalFlatLaf() throws Exception {
        String originalLaf = UIManager.getLookAndFeel().getClass().getName();
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            JDateChooser swingChooser = new JDateChooser(new JTextFieldDateEditor());
            swingChooser.updateUI();
            assertNotNull(swingChooser.getUI());

            // FlatLaf is optional: if present on runtime classpath, verify activation + updateUI
            if (FlatLafBridge.isFlatLafAvailable()) {
                assertTrue(FlatLafBridge.installLight());
                swingChooser.updateUI();
                assertTrue(FlatLafBridge.isFlatLafActive());
            }
        } finally {
            UIManager.setLookAndFeel(originalLaf);
        }
    }

    @Test
    void instantiatesRealOpenSwingDateControlWhenPresentOnClasspath() throws Exception {
        Class<?> dateControlClass;
        try {
            dateControlClass = Class.forName("org.openswing.swing.client.DateControl");
        } catch (ClassNotFoundException ignored) {
            // OpenSwing JAR is not declared as a mandatory Maven dependency of JCalendar Modern.
            // When executed with OpenSwing on the test classpath, this test instantiates DateControl directly.
            return;
        }
        Object dateControl = dateControlClass.getDeclaredConstructor().newInstance();
        assertNotNull(dateControl);
    }

    /**
     * Minimal legacy {@link IDateEditor} implementing only the JCalendar 1.4 interface methods,
     * mirroring how OpenSwing {@code DateControl} wraps its own text field editor.
     */
    private static final class LegacyOpenSwingStyleEditor extends JTextField implements IDateEditor {
        private static final long serialVersionUID = 1L;
        private Date value;
        private String pattern = "dd/MM/yyyy";
        private Date min;
        private Date max;

        @Override
        public Date getDate() {
            return value;
        }

        @Override
        public void setDate(Date date) {
            Date old = this.value;
            this.value = date;
            firePropertyChange("date", old, date);
        }

        @Override
        public void setDateFormatString(String dateFormatString) {
            this.pattern = dateFormatString;
        }

        @Override
        public String getDateFormatString() {
            return pattern;
        }

        @Override
        public void setSelectableDateRange(Date min, Date max) {
            this.min = min;
            this.max = max;
        }

        @Override
        public Date getMaxSelectableDate() {
            return max;
        }

        @Override
        public Date getMinSelectableDate() {
            return min;
        }

        @Override
        public void setMaxSelectableDate(Date max) {
            this.max = max;
        }

        @Override
        public void setMinSelectableDate(Date min) {
            this.min = min;
        }

        @Override
        public JComponent getUiComponent() {
            return this;
        }

        @Override
        public void setLocale(Locale locale) {
            super.setLocale(locale);
        }

        @Override
        public void addPropertyChangeListener(PropertyChangeListener listener) {
            super.addPropertyChangeListener(listener);
        }

        @Override
        public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
            super.addPropertyChangeListener(propertyName, listener);
        }

        @Override
        public void removePropertyChangeListener(PropertyChangeListener listener) {
            super.removePropertyChangeListener(listener);
        }

        @Override
        public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
            super.removePropertyChangeListener(propertyName, listener);
        }
    }
}
