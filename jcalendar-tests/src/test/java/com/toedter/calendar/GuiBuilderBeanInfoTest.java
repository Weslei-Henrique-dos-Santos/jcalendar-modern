/*
 * JCalendar Modern - NetBeans GUI Builder & Eclipse WindowBuilder BeanInfo Tests (JUnit 5)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import static org.junit.jupiter.api.Assertions.*;

import com.toedter.calendar.modern.JDateRangePicker;
import com.toedter.calendar.modern.JDateTimePicker;
import com.toedter.calendar.modern.JTimePicker;
import com.toedter.calendar.theme.FlatLafBridge;
import com.toedter.components.JLocaleChooser;
import com.toedter.components.JSpinField;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.beans.BeanDescriptor;
import java.beans.BeanInfo;
import java.beans.Beans;
import java.beans.EventSetDescriptor;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.UIManager;
import org.junit.jupiter.api.Test;

/**
 * Automated JavaBeans &amp; Palette verification suite covering NetBeans GUI Builder,
 * Eclipse WindowBuilder, classpath PNG icons, design-time safety, and OpenSwing compatibility.
 */
class GuiBuilderBeanInfoTest {

    private record BeanSpec(
            Class<? extends JComponent> beanClass,
            String iconBaseName,
            String expectedCategory,
            String expectedDefaultProperty) {
    }

    private static final List<BeanSpec> ALL_PALETTE_BEANS = List.of(
            new BeanSpec(JCalendar.class, "calendar", BeanInfoSupport.CATEGORY_CALENDAR, "date"),
            new BeanSpec(JDayChooser.class, "day-chooser", BeanInfoSupport.CATEGORY_CALENDAR, "day"),
            new BeanSpec(JMonthChooser.class, "month-chooser", BeanInfoSupport.CATEGORY_CALENDAR, "month"),
            new BeanSpec(JYearChooser.class, "year-chooser", BeanInfoSupport.CATEGORY_CALENDAR, "year"),
            new BeanSpec(JDateChooser.class, "date-chooser", BeanInfoSupport.CATEGORY_DATE, "date"),
            new BeanSpec(JTextFieldDateEditor.class, "text-field-date-editor", BeanInfoSupport.CATEGORY_DATE, "date"),
            new BeanSpec(JSpinnerDateEditor.class, "spinner-date-editor", BeanInfoSupport.CATEGORY_DATE, "date"),
            new BeanSpec(JTimePicker.class, "time-picker", BeanInfoSupport.CATEGORY_TIME, "time"),
            new BeanSpec(JDateTimePicker.class, "date-time-picker", BeanInfoSupport.CATEGORY_TIME, "dateTime"),
            new BeanSpec(JDateRangePicker.class, "date-range-picker", BeanInfoSupport.CATEGORY_RANGE, "dateRange"),
            new BeanSpec(JSpinField.class, "spin-field", BeanInfoSupport.CATEGORY_UTILITIES, "value"),
            new BeanSpec(JLocaleChooser.class, "locale-chooser", BeanInfoSupport.CATEGORY_UTILITIES, "locale")
    );

    @Test
    void verifiesExplicitBeanInfoClassExistsForEveryPaletteComponent() throws Exception {
        for (BeanSpec spec : ALL_PALETTE_BEANS) {
            String beanInfoName = spec.beanClass().getName() + "BeanInfo";
            Class<?> beanInfoClass = Class.forName(beanInfoName);
            assertTrue(BeanInfo.class.isAssignableFrom(beanInfoClass),
                    beanInfoName + " must implement java.beans.BeanInfo");
            assertTrue(Modifier.isPublic(beanInfoClass.getModifiers()),
                    beanInfoName + " must be public");
        }
    }

    @Test
    void loads16x16And32x32IconsForEveryPaletteComponent() throws Exception {
        for (BeanSpec spec : ALL_PALETTE_BEANS) {
            BeanInfo info = Introspector.getBeanInfo(spec.beanClass());

            Image icon16 = info.getIcon(BeanInfo.ICON_COLOR_16x16);
            Image icon32 = info.getIcon(BeanInfo.ICON_COLOR_32x32);

            assertNotNull(icon16, "Missing 16x16 icon for " + spec.beanClass().getSimpleName());
            assertNotNull(icon32, "Missing 32x32 icon for " + spec.beanClass().getSimpleName());

            assertEquals(16, icon16.getWidth(null), "Expected 16px width for " + spec.beanClass().getSimpleName());
            assertEquals(16, icon16.getHeight(null), "Expected 16px height for " + spec.beanClass().getSimpleName());
            assertEquals(32, icon32.getWidth(null), "Expected 32px width for " + spec.beanClass().getSimpleName());
            assertEquals(32, icon32.getHeight(null), "Expected 32px height for " + spec.beanClass().getSimpleName());
        }
    }

    @Test
    void verifiesAll24PngResourcesExistOnClasspathWithValidTransparency() throws Exception {
        for (BeanSpec spec : ALL_PALETTE_BEANS) {
            for (int size : new int[]{16, 32}) {
                String path = BeanInfoSupport.ICON_RESOURCE_PREFIX + spec.iconBaseName() + "-" + size + ".png";
                try (InputStream in = spec.beanClass().getResourceAsStream(path)) {
                    assertNotNull(in, "Classpath PNG missing: " + path);
                    BufferedImage img = ImageIO.read(in);
                    assertNotNull(img, "Unreadable PNG resource: " + path);
                    assertEquals(size, img.getWidth(), "Wrong width for " + path);
                    assertEquals(size, img.getHeight(), "Wrong height for " + path);
                    assertTrue(img.getColorModel().hasAlpha(), "Icon must have transparent alpha channel: " + path);
                }
            }
        }
    }

    @Test
    void verifiesPublicNoArgConstructorsForAllPaletteComponents() throws Exception {
        for (BeanSpec spec : ALL_PALETTE_BEANS) {
            assertTrue(Modifier.isPublic(spec.beanClass().getModifiers()),
                    spec.beanClass().getSimpleName() + " must be public");
            Constructor<? extends JComponent> ctor = spec.beanClass().getConstructor();
            assertTrue(Modifier.isPublic(ctor.getModifiers()),
                    spec.beanClass().getSimpleName() + " must declare a public no-arg constructor");
            JComponent instance = ctor.newInstance();
            assertNotNull(instance);
            assertNotNull(instance.getName());
        }
    }

    @Test
    void verifiesJavaBeansPropertiesMetadataAndEventSets() throws Exception {
        for (BeanSpec spec : ALL_PALETTE_BEANS) {
            BeanInfo info = Introspector.getBeanInfo(spec.beanClass());
            BeanDescriptor bd = info.getBeanDescriptor();
            assertNotNull(bd, "BeanDescriptor missing for " + spec.beanClass().getSimpleName());
            assertEquals(spec.beanClass().getSimpleName(), bd.getDisplayName());
            assertNotNull(bd.getShortDescription());
            assertFalse(bd.getShortDescription().isBlank());
            assertEquals(spec.expectedCategory(), bd.getValue("category"));
            assertEquals(Boolean.FALSE, bd.getValue("isContainer"));

            PropertyDescriptor[] props = info.getPropertyDescriptors();
            assertNotNull(props);
            assertTrue(props.length >= 3, "Expected curated properties for " + spec.beanClass().getSimpleName());

            int defaultIdx = info.getDefaultPropertyIndex();
            assertTrue(defaultIdx >= 0 && defaultIdx < props.length,
                    "Valid defaultPropertyIndex required for " + spec.beanClass().getSimpleName());
            assertEquals(spec.expectedDefaultProperty(), props[defaultIdx].getName());

            for (PropertyDescriptor pd : props) {
                assertNotNull(pd.getReadMethod(),
                        "Property " + pd.getName() + " on " + spec.beanClass().getSimpleName() + " must have a getter");
            }

            EventSetDescriptor[] events = info.getEventSetDescriptors();
            assertNotNull(events);
            boolean hasPropertyChange = Arrays.stream(events)
                    .anyMatch(e -> "propertyChange".equals(e.getName()));
            assertTrue(hasPropertyChange,
                    "propertyChange EventSetDescriptor missing on " + spec.beanClass().getSimpleName());
        }
    }

    @Test
    void instantiatesAllComponentsSafelyInDesignTimeModeWithoutPopups() throws Exception {
        boolean previous = Beans.isDesignTime();
        Beans.setDesignTime(true);
        try {
            for (BeanSpec spec : ALL_PALETTE_BEANS) {
                JComponent instance = spec.beanClass().getConstructor().newInstance();
                assertNotNull(instance);
                instance.setEnabled(false);
                assertFalse(instance.isEnabled());
                instance.setEnabled(true);
                assertTrue(instance.isEnabled());
            }

            // Confirm popups do not open in design time
            JDateTimePicker dtp = new JDateTimePicker();
            dtp.openPopup();
            assertFalse(dtp.isPopupVisible(), "Popup must stay closed in design time");
        } finally {
            Beans.setDesignTime(previous);
        }
    }

    @Test
    void preservesOpenSwingBinaryCompatibilityAlongsideBeanInfo() throws Exception {
        Constructor<JDateChooser> openSwingCtor = JDateChooser.class.getConstructor(IDateEditor.class);
        JTextFieldDateEditor editor = new JTextFieldDateEditor();
        JDateChooser chooser = openSwingCtor.newInstance(editor);
        assertSame(editor, chooser.getDateEditor());
        assertNotNull(JDateChooser.class.getMethod("setIcon", ImageIcon.class));
    }

    @Test
    void instantiatesAllComponentsAcrossMetalNimbusAndOptionalFlatLaf() throws Exception {
        String originalLaf = UIManager.getLookAndFeel().getClass().getName();
        try {
            // 1. Metal / CrossPlatform L&F
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            instantiateAllAndUpdateUi();

            // 2. Nimbus L&F (when registered by JDK)
            for (UIManager.LookAndFeelInfo lafInfo : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(lafInfo.getName())) {
                    UIManager.setLookAndFeel(lafInfo.getClassName());
                    instantiateAllAndUpdateUi();
                    break;
                }
            }

            // 3. Optional FlatLaf Light & Dark
            if (FlatLafBridge.isFlatLafAvailable()) {
                assertTrue(FlatLafBridge.installLight());
                instantiateAllAndUpdateUi();
                assertTrue(FlatLafBridge.installDark());
                instantiateAllAndUpdateUi();
            }
        } finally {
            UIManager.setLookAndFeel(originalLaf);
        }
    }

    private void instantiateAllAndUpdateUi() throws Exception {
        for (BeanSpec spec : ALL_PALETTE_BEANS) {
            JComponent comp = spec.beanClass().getConstructor().newInstance();
            comp.updateUI();
            assertNotNull(comp.getPreferredSize());
        }
    }
}
