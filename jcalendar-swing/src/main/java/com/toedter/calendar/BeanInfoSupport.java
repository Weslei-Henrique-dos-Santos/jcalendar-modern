/*
 * JCalendar Modern - Shared JavaBeans BeanInfo & Palette Icon Support
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import java.awt.Image;
import java.beans.BeanDescriptor;
import java.beans.BeanInfo;
import java.beans.EventSetDescriptor;
import java.beans.IntrospectionException;
import java.beans.PropertyChangeListener;
import java.beans.PropertyDescriptor;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Shared JavaBeans metadata and classpath PNG icon loader for NetBeans GUI Builder
 * (Matisse) and Eclipse WindowBuilder.
 */
public final class BeanInfoSupport {

    public static final String ICON_RESOURCE_PREFIX = "/com/toedter/calendar/modern/icons/";

    public static final String CATEGORY_CALENDAR = "JCalendar Modern — Calendar";
    public static final String CATEGORY_DATE = "JCalendar Modern — Date";
    public static final String CATEGORY_TIME = "JCalendar Modern — Time";
    public static final String CATEGORY_RANGE = "JCalendar Modern — Range";
    public static final String CATEGORY_UTILITIES = "JCalendar Modern — Utilities";

    private static final Map<String, Image> ICON_CACHE = new ConcurrentHashMap<>();

    private BeanInfoSupport() {
    }

    /**
     * Resolves the absolute classpath path for a component's 16x16 or 32x32 PNG icon.
     */
    public static String iconResourcePath(String iconBaseName, int iconKind) {
        int size = (iconKind == BeanInfo.ICON_COLOR_32x32 || iconKind == BeanInfo.ICON_MONO_32x32) ? 32 : 16;
        return ICON_RESOURCE_PREFIX + iconBaseName + "-" + size + ".png";
    }

    /**
     * Loads a transparent PNG icon packaged inside the component JAR via classpath.
     * Uses synchronous {@link ImageIO#read(URL)} with {@link ImageIcon} fallback so IDE palettes
     * always receive a fully realized {@link Image}.
     */
    public static Image loadIcon(Class<?> anchor, String iconBaseName, int iconKind) {
        String path = iconResourcePath(iconBaseName, iconKind);
        return ICON_CACHE.computeIfAbsent(path, resourcePath -> {
            URL url = anchor != null ? anchor.getResource(resourcePath) : null;
            if (url == null) {
                url = BeanInfoSupport.class.getResource(resourcePath);
            }
            if (url == null) {
                ClassLoader cl = Thread.currentThread().getContextClassLoader();
                if (cl != null) {
                    String relative = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
                    url = cl.getResource(relative);
                }
            }
            if (url == null) {
                return null;
            }
            try {
                Image img = ImageIO.read(url);
                if (img != null) {
                    return img;
                }
            } catch (IOException ignored) {
                // Fall back to ImageIcon below
            }
            return new ImageIcon(url).getImage();
        });
    }

    /**
     * Creates a standardized {@link BeanDescriptor} with display name, description,
     * palette category metadata, and leaf-component hints for Matisse and WindowBuilder.
     */
    public static BeanDescriptor createBeanDescriptor(
            Class<?> beanClass, String displayName, String shortDescription, String category) {
        BeanDescriptor bd = new BeanDescriptor(beanClass);
        bd.setDisplayName(displayName);
        bd.setShortDescription(shortDescription);
        bd.setValue("isContainer", Boolean.FALSE);
        bd.setValue("category", category);
        bd.setValue("palette.category", category);
        return bd;
    }

    /**
     * Builds a safe {@link PropertyDescriptor} by resolving getter/setter methods directly
     * (supporting both standard {@code void} setters and legacy JCalendar 1.4 non-void setters).
     */
    public static PropertyDescriptor property(
            Class<?> beanClass,
            String propertyName,
            String displayName,
            String shortDescription,
            boolean preferred,
            boolean bound) {
        Method getter = findGetter(beanClass, propertyName);
        Method setter = findSetter(beanClass, propertyName, getter != null ? getter.getReturnType() : null);
        if (getter == null && setter == null) {
            return null;
        }
        try {
            PropertyDescriptor pd = new PropertyDescriptor(propertyName, getter, setter);
            pd.setDisplayName(displayName);
            pd.setShortDescription(shortDescription);
            pd.setPreferred(preferred);
            pd.setBound(bound);
            return pd;
        } catch (IntrospectionException ex) {
            // Fallback to read-only descriptor if setter signature is non-standard
            if (getter != null) {
                try {
                    PropertyDescriptor pd = new PropertyDescriptor(propertyName, getter, null);
                    pd.setDisplayName(displayName);
                    pd.setShortDescription(shortDescription);
                    pd.setPreferred(preferred);
                    pd.setBound(bound);
                    return pd;
                } catch (IntrospectionException ignored) {
                    return null;
                }
            }
            return null;
        }
    }

    public static PropertyDescriptor[] compact(PropertyDescriptor... descriptors) {
        return Arrays.stream(descriptors)
                .filter(Objects::nonNull)
                .toArray(PropertyDescriptor[]::new);
    }

    public static EventSetDescriptor propertyChangeEventSet(Class<?> beanClass) {
        return eventSet(
                beanClass,
                "propertyChange",
                PropertyChangeListener.class,
                "propertyChange",
                "addPropertyChangeListener",
                "removePropertyChangeListener",
                "Property Change",
                "Notificado quando propriedades JavaBeans do componente são alteradas."
        );
    }

    public static EventSetDescriptor eventSet(
            Class<?> beanClass,
            String eventSetName,
            Class<?> listenerType,
            String listenerMethodName,
            String addListenerMethodName,
            String removeListenerMethodName,
            String displayName,
            String shortDescription) {
        try {
            EventSetDescriptor esd = new EventSetDescriptor(
                    beanClass,
                    eventSetName,
                    listenerType,
                    new String[]{listenerMethodName},
                    addListenerMethodName,
                    removeListenerMethodName
            );
            esd.setDisplayName(displayName);
            esd.setShortDescription(shortDescription);
            return esd;
        } catch (IntrospectionException ex) {
            return null;
        }
    }

    public static EventSetDescriptor[] compactEvents(EventSetDescriptor... descriptors) {
        return Arrays.stream(descriptors)
                .filter(Objects::nonNull)
                .toArray(EventSetDescriptor[]::new);
    }

    private static Method findGetter(Class<?> beanClass, String propertyName) {
        String cap = capitalize(propertyName);
        try {
            return beanClass.getMethod("get" + cap);
        } catch (NoSuchMethodException ignored) {
            // Try boolean 'is' prefix
        }
        try {
            Method m = beanClass.getMethod("is" + cap);
            if (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class) {
                return m;
            }
        } catch (NoSuchMethodException ignored) {
            // No getter found
        }
        return null;
    }

    private static Method findSetter(Class<?> beanClass, String propertyName, Class<?> preferredParamType) {
        String setterName = "set" + capitalize(propertyName);
        if (preferredParamType != null) {
            try {
                return beanClass.getMethod(setterName, preferredParamType);
            } catch (NoSuchMethodException ignored) {
                // Fall back to scanning public single-arg setters
            }
        }
        for (Method m : beanClass.getMethods()) {
            if (m.getName().equals(setterName) && m.getParameterCount() == 1) {
                return m;
            }
        }
        return null;
    }

    private static String capitalize(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }
}
