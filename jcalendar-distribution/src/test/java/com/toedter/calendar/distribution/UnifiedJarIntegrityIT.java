/*
 * JCalendar Modern - Isolated Unified JAR Integration Test (Maven Failsafe / JUnit 5)
 * Verifies jcalendar-modern-all-2.0.0.jar independently of modular target/classes folders.
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.distribution;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Image;
import java.beans.BeanInfo;
import java.beans.Beans;
import java.beans.Introspector;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import javax.swing.ImageIcon;
import org.junit.jupiter.api.Test;

/**
 * Post-package integration test validating that {@code jcalendar-modern-all-2.0.0.jar}
 * is complete, self-contained, free of demo/test/signature artifacts, and loadable in an
 * isolated {@link URLClassLoader} with OpenSwing and IDE Palette compatibility intact.
 */
class UnifiedJarIntegrityIT {

    private static final List<String> REQUIRED_COMPONENTS = List.of(
            "com.toedter.calendar.JCalendar",
            "com.toedter.calendar.JDayChooser",
            "com.toedter.calendar.JMonthChooser",
            "com.toedter.calendar.JYearChooser",
            "com.toedter.calendar.JDateChooser",
            "com.toedter.calendar.JTextFieldDateEditor",
            "com.toedter.calendar.JSpinnerDateEditor",
            "com.toedter.calendar.JDateChooserCellEditor",
            "com.toedter.calendar.modern.JTimePicker",
            "com.toedter.calendar.modern.JDateTimePicker",
            "com.toedter.calendar.modern.JDateRangePicker",
            "com.toedter.components.JSpinField",
            "com.toedter.components.JLocaleChooser",
            "com.toedter.components.JTitlePanel"
    );

    private static final List<String> PALETTE_JAVABEANS = List.of(
            "com.toedter.calendar.JCalendar",
            "com.toedter.calendar.JDayChooser",
            "com.toedter.calendar.JMonthChooser",
            "com.toedter.calendar.JYearChooser",
            "com.toedter.calendar.JDateChooser",
            "com.toedter.calendar.JTextFieldDateEditor",
            "com.toedter.calendar.JSpinnerDateEditor",
            "com.toedter.calendar.modern.JTimePicker",
            "com.toedter.calendar.modern.JDateTimePicker",
            "com.toedter.calendar.modern.JDateRangePicker",
            "com.toedter.components.JSpinField",
            "com.toedter.components.JLocaleChooser"
    );

    private static Path resolveDistJar() {
        String configured = System.getProperty("jcalendar.dist.jar", "target/jcalendar-modern-all-2.0.0.jar");
        return Path.of(configured).toAbsolutePath();
    }

    @Test
    void verifiesJarContentsManifestAndExclusions() throws Exception {
        Path jarPath = resolveDistJar();
        assertTrue(Files.isRegularFile(jarPath), "Unified JAR not found at: " + jarPath);
        assertTrue(Files.size(jarPath) > 20_000, "Unified JAR appears unexpectedly small/empty: " + jarPath);

        Set<String> entries = new HashSet<>();
        int pngIconCount = 0;
        int beanInfoCount = 0;
        int localeBundleCount = 0;

        try (JarFile jar = new JarFile(jarPath.toFile())) {
            Manifest manifest = jar.getManifest();
            assertNotNull(manifest, "META-INF/MANIFEST.MF missing in unified JAR");

            Attributes mainAttrs = manifest.getMainAttributes();
            assertNull(mainAttrs.getValue("Main-Class"),
                    "Library distribution JAR must not declare Main-Class");
            assertEquals("com.toedter.calendar.modern", mainAttrs.getValue("Automatic-Module-Name"));

            Map<String, Attributes> sections = manifest.getEntries();
            for (String beanFqn : PALETTE_JAVABEANS) {
                String entryKey = beanFqn.replace('.', '/') + ".class";
                Attributes attrs = sections.get(entryKey);
                assertNotNull(attrs, "Missing manifest section for " + entryKey);
                assertEquals("True", attrs.getValue("Java-Bean"),
                        "Expected Java-Bean: True for " + entryKey);
            }

            Enumeration<JarEntry> en = jar.entries();
            while (en.hasMoreElements()) {
                String name = en.nextElement().getName();
                assertTrue(entries.add(name), "Duplicate JAR entry detected: " + name);

                assertFalse(name.startsWith("com/toedter/calendar/demo/"),
                        "Demo classes must not be packaged in distribution JAR: " + name);
                assertFalse(name.endsWith("Test.class") || name.endsWith("IT.class"),
                        "Test classes must not be packaged in distribution JAR: " + name);
                assertFalse(name.matches("META-INF/.*\\.(SF|DSA|RSA)"),
                        "Stale signature file must be excluded: " + name);
                assertNotEquals("module-info.class", name,
                        "Conflicting module-info.class must be excluded");

                if (name.startsWith("com/toedter/calendar/modern/icons/") && name.endsWith(".png")) {
                    pngIconCount++;
                }
                if (name.endsWith("BeanInfo.class")) {
                    beanInfoCount++;
                }
                if (name.startsWith("com/toedter/calendar/i18n/") && name.endsWith(".properties")) {
                    localeBundleCount++;
                }
            }

            // Verify verbatim LGPL v2.1 license at JAR root and META-INF, plus preserved NOTICE.txt
            JarEntry rootLicenseEntry = jar.getJarEntry("LICENSE.txt");
            JarEntry metaLicenseEntry = jar.getJarEntry("META-INF/LICENSE.txt");
            JarEntry metaNoticeEntry = jar.getJarEntry("META-INF/NOTICE.txt");
            assertNotNull(rootLicenseEntry, "LGPL v2.1 LICENSE.txt must be included at JAR root");
            assertNotNull(metaLicenseEntry, "LGPL v2.1 META-INF/LICENSE.txt must be included");
            assertNotNull(metaNoticeEntry, "META-INF/NOTICE.txt must be preserved");

            String rootLicenseText = readEntryUtf8(jar, rootLicenseEntry);
            String metaLicenseText = readEntryUtf8(jar, metaLicenseEntry);
            String noticeText = readEntryUtf8(jar, metaNoticeEntry);

            assertTrue(rootLicenseText.length() > 25_000,
                    "LICENSE.txt must contain the complete verbatim LGPL v2.1 text");
            assertTrue(rootLicenseText.contains("GNU LESSER GENERAL PUBLIC LICENSE"),
                    "LICENSE.txt must contain the GNU LESSER GENERAL PUBLIC LICENSE header");
            assertTrue(rootLicenseText.contains("Version 2.1, February 1999"),
                    "LICENSE.txt must specify LGPL Version 2.1, February 1999");
            assertEquals(rootLicenseText, metaLicenseText,
                    "Root LICENSE.txt and META-INF/LICENSE.txt must match verbatim");
            assertTrue(noticeText.contains("Kai Toedter"),
                    "META-INF/NOTICE.txt must preserve original author credit (Kai Toedter)");
            assertTrue(noticeText.contains("LGPL v2.1"),
                    "META-INF/NOTICE.txt must reference LGPL v2.1");
        }

        for (String component : REQUIRED_COMPONENTS) {
            String path = component.replace('.', '/') + ".class";
            assertTrue(entries.contains(path), "Missing production component class: " + path);
        }

        assertEquals(24, pngIconCount, "Expected 24 transparent PNG icons (12 components x 16px & 32px)");
        assertEquals(12, beanInfoCount, "Expected 12 BeanInfo classes");
        assertEquals(7, localeBundleCount, "Expected 7 UTF-8 locale .properties bundles");
        assertTrue(entries.contains("LICENSE.txt"), "LGPL v2.1 LICENSE.txt must be included");
        assertTrue(entries.contains("META-INF/LICENSE.txt"), "LGPL v2.1 META-INF/LICENSE.txt must be included");
        assertTrue(entries.contains("META-INF/NOTICE.txt"), "META-INF/NOTICE.txt must be included");
    }

    @Test
    void loadsAndInstantiatesComponentsFromIsolatedUnifiedJarOnly() throws Exception {
        Path jarPath = resolveDistJar();
        boolean previousDesignTime = Beans.isDesignTime();
        Beans.setDesignTime(true);

        // Parent is platform ClassLoader ONLY -> zero access to individual module target/classes
        try (URLClassLoader isolated = new URLClassLoader(
                new URL[]{jarPath.toUri().toURL()},
                ClassLoader.getPlatformClassLoader())) {

            // 1. Instantiate all 14 production components strictly from the unified JAR
            for (String fqn : REQUIRED_COMPONENTS) {
                Class<?> cls = Class.forName(fqn, true, isolated);
                assertSame(isolated, cls.getClassLoader(),
                        fqn + " must be loaded from isolated unified JAR");
                Object instance = cls.getConstructor().newInstance();
                assertNotNull(instance);
            }

            // 2. Verify all 12 BeanInfo classes + 16x16 & 32x32 PNG icons strictly from the unified JAR
            for (String beanFqn : PALETTE_JAVABEANS) {
                Class<?> beanClass = Class.forName(beanFqn, true, isolated);
                BeanInfo info = Introspector.getBeanInfo(beanClass);
                Image icon16 = info.getIcon(BeanInfo.ICON_COLOR_16x16);
                Image icon32 = info.getIcon(BeanInfo.ICON_COLOR_32x32);
                assertNotNull(icon16, "Missing 16x16 icon in isolated JAR for " + beanFqn);
                assertNotNull(icon32, "Missing 32x32 icon in isolated JAR for " + beanFqn);
                assertEquals(16, icon16.getWidth(null));
                assertEquals(32, icon32.getWidth(null));
            }

            // 3. Verify OpenSwing DateControl binary constructor JDateChooser(IDateEditor) & setIcon(ImageIcon)
            Class<?> chooserClass = Class.forName("com.toedter.calendar.JDateChooser", true, isolated);
            Class<?> editorInterface = Class.forName("com.toedter.calendar.IDateEditor", true, isolated);
            Class<?> textEditorClass = Class.forName("com.toedter.calendar.JTextFieldDateEditor", true, isolated);

            Constructor<?> openSwingCtor = chooserClass.getConstructor(editorInterface);
            Object editor = textEditorClass.getConstructor().newInstance();
            Object chooser = openSwingCtor.newInstance(editor);
            assertSame(editor, chooserClass.getMethod("getDateEditor").invoke(chooser));
            assertNotNull(chooserClass.getMethod("setIcon", ImageIcon.class));
        } finally {
            Beans.setDesignTime(previousDesignTime);
        }
    }

    private static String readEntryUtf8(JarFile jar, JarEntry entry) throws IOException {
        try (InputStream in = jar.getInputStream(entry)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
