/*
 * JCalendar Modern - Interactive Desktop Demo & IDE Palette Showcase (Java 21 Swing)
 * Replaces deprecated JApplet from JCalendar 1.4 with a categorized JFrame gallery.
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.demo;

import com.toedter.calendar.JCalendar;
import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.JDayChooser;
import com.toedter.calendar.JMonthChooser;
import com.toedter.calendar.JSpinnerDateEditor;
import com.toedter.calendar.JTextFieldDateEditor;
import com.toedter.calendar.JYearChooser;
import com.toedter.calendar.core.DateRange;
import com.toedter.calendar.core.HolidayProvider;
import com.toedter.calendar.core.HolidayProvider.CalendarEvent;
import com.toedter.calendar.modern.JDateRangePicker;
import com.toedter.calendar.modern.JDateTimePicker;
import com.toedter.calendar.modern.JTimePicker;
import com.toedter.calendar.theme.FlatLafBridge;
import com.toedter.calendar.theme.JCalendarThemeConfig;
import com.toedter.components.JLocaleChooser;
import com.toedter.components.JSpinField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.beans.BeanInfo;
import java.beans.Introspector;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class JCalendarModernDemo extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainArea = new JPanel(cardLayout);
    private final List<JCalendar> themedCalendars = new ArrayList<>();
    private final List<JDateTimePicker> themedDateTimePickers = new ArrayList<>();
    private final List<JTimePicker> themedTimePickers = new ArrayList<>();

    public JCalendarModernDemo() {
        super("JCalendar Modern 2.0 — Galeria Java 21 Swing & Paleta IDE");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setLayout(new BorderLayout());

        DefaultListModel<String> sections = new DefaultListModel<>();
        String[] keys = {
                "1. Calendar — JCalendar / Day / Month / Year",
                "2. Date — JDateChooser & Editores",
                "3. Time — JTimePicker & JDateTimePicker",
                "4. Range — JDateRangePicker",
                "5. Utilities — JSpinField & JLocaleChooser",
                "6. Paleta IDE (12 BeanInfo & Ícones PNG)",
                "7. Integração Shofet"
        };
        for (String key : keys) {
            sections.addElement(key);
        }

        JList<String> sidebar = new JList<>(sections);
        sidebar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sidebar.setSelectedIndex(0);
        sidebar.setFixedCellHeight(36);
        sidebar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        mainArea.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        mainArea.add(buildCalendarCategory(), keys[0]);
        mainArea.add(buildDateCategory(), keys[1]);
        mainArea.add(buildTimeCategory(), keys[2]);
        mainArea.add(buildRangeCategory(), keys[3]);
        mainArea.add(buildUtilitiesCategory(), keys[4]);
        mainArea.add(buildIdePaletteOverview(), keys[5]);
        mainArea.add(ShofetIntegrationExamples.buildLegalFormPanel(), keys[6]);

        sidebar.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && sidebar.getSelectedValue() != null) {
                cardLayout.show(mainArea, sidebar.getSelectedValue());
            }
        });

        JScrollPane navScroll = new JScrollPane(sidebar);
        navScroll.setPreferredSize(new Dimension(280, 0));

        add(buildTopThemeToolbar(), BorderLayout.NORTH);
        add(navScroll, BorderLayout.WEST);
        add(mainArea, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildTopThemeToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xCBD5E1)));

        JLabel title = new JLabel("Alternar Tema / Look & Feel:");
        JButton flatLight = new JButton("FlatLaf Light");
        flatLight.addActionListener(e -> applyTheme(true, "flat-light"));

        JButton flatDark = new JButton("FlatLaf Dark");
        flatDark.addActionListener(e -> applyTheme(false, "flat-dark"));

        JButton metalBtn = new JButton("Metal");
        metalBtn.addActionListener(e -> applyTheme(true, "metal"));

        JButton nimbusBtn = new JButton("Nimbus");
        nimbusBtn.addActionListener(e -> applyTheme(true, "nimbus"));

        bar.add(title);
        bar.add(flatLight);
        bar.add(flatDark);
        bar.add(metalBtn);
        bar.add(nimbusBtn);
        return bar;
    }

    private void applyTheme(boolean light, String mode) {
        try {
            switch (mode) {
                case "flat-light" -> {
                    if (!FlatLafBridge.installLight()) {
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                    }
                }
                case "flat-dark" -> {
                    if (!FlatLafBridge.installDark()) {
                        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                    }
                }
                case "metal" -> UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                case "nimbus" -> {
                    for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                        if ("Nimbus".equals(info.getName())) {
                            UIManager.setLookAndFeel(info.getClassName());
                            break;
                        }
                    }
                }
                default -> { }
            }
        } catch (Exception ignored) {
            // Keep active Look & Feel if requested one is unavailable
        }
        JCalendarThemeConfig cfg = light ? JCalendarThemeConfig.light() : JCalendarThemeConfig.darkTheme();
        for (JCalendar cal : themedCalendars) {
            cal.setThemeConfig(cfg);
        }
        for (JDateTimePicker dtp : themedDateTimePickers) {
            dtp.setThemeConfig(cfg);
        }
        for (JTimePicker tp : themedTimePickers) {
            tp.setThemeConfig(cfg);
        }
        SwingUtilities.updateComponentTreeUI(this);
    }

    private JPanel buildCalendarCategory() {
        JPanel root = new JPanel(new BorderLayout(12, 12));

        JCalendar calendar = new JCalendar(LocalDate.now(), Locale.forLanguageTag("pt-BR"), true, true);
        calendar.setTodayButtonVisible(true);
        calendar.setNullDateButtonVisible(true);
        calendar.setHolidayProvider(HolidayProvider.brazilNational());
        calendar.addEvent(new CalendarEvent(LocalDate.now().plusDays(2), "Prazo Contestação", "Prazo", new Color(0xDC2626)));
        calendar.addEvent(new CalendarEvent(LocalDate.now().plusDays(4), "Audiência", "Audiência", new Color(0x2563EB)));
        themedCalendars.add(calendar);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JCheckBox weekBox = new JCheckBox("Número da semana", true);
        weekBox.addActionListener(e -> calendar.setWeekOfYearVisible(weekBox.isSelected()));
        JCheckBox todayBox = new JCheckBox("Botão Hoje", true);
        todayBox.addActionListener(e -> calendar.setTodayButtonVisible(todayBox.isSelected()));
        JCheckBox weekendsBox = new JCheckBox("Bloquear fins de semana", false);
        weekendsBox.addActionListener(e -> calendar.setWeekendsDisabled(weekendsBox.isSelected()));
        controls.add(weekBox);
        controls.add(todayBox);
        controls.add(weekendsBox);

        JPanel standaloneRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        standaloneRow.setBorder(BorderFactory.createTitledBorder("Componentes individuais da categoria Calendar"));
        standaloneRow.add(new JLabel("JMonthChooser:"));
        standaloneRow.add(new JMonthChooser());
        standaloneRow.add(new JLabel("JYearChooser:"));
        standaloneRow.add(new JYearChooser());
        JDayChooser miniDay = new JDayChooser();
        miniDay.setPreferredSize(new Dimension(240, 150));
        standaloneRow.add(miniDay);

        root.add(controls, BorderLayout.NORTH);
        root.add(calendar, BorderLayout.CENTER);
        root.add(standaloneRow, BorderLayout.SOUTH);
        return wrapWithSnippet(root,
                "JCalendar cal = new JCalendar();\ncal.setTodayButtonVisible(true);\ncal.setHolidayProvider(HolidayProvider.brazilNational());");
    }

    private JPanel buildDateCategory() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JDateChooser defaultChooser = new JDateChooser();
        JDateChooser maskedChooser = new JDateChooser("dd/MM/yyyy", "##/##/####", '_');
        JTextFieldDateEditor standaloneText = new JTextFieldDateEditor(true, "dd/MM/yyyy", "##/##/####", '_');
        JSpinnerDateEditor standaloneSpinner = new JSpinnerDateEditor();
        JDateChooser openSwingStyle = new JDateChooser(new JSpinnerDateEditor());

        addRow(panel, c, 0, "JDateChooser padrão:", defaultChooser);
        addRow(panel, c, 1, "JDateChooser com máscara:", maskedChooser);
        addRow(panel, c, 2, "JDateChooser(IDateEditor) [OpenSwing]:", openSwingStyle);
        addRow(panel, c, 3, "JTextFieldDateEditor isolado:", standaloneText);
        addRow(panel, c, 4, "JSpinnerDateEditor isolado:", standaloneSpinner);

        return wrapWithSnippet(panel,
                "JDateChooser chooser = new JDateChooser(new JTextFieldDateEditor());\nchooser.setDateFormatString(\"dd/MM/yyyy\");");
    }

    private JPanel buildTimeCategory() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 16, 12));

        JTimePicker timePicker = new JTimePicker(LocalTime.of(14, 30));
        timePicker.setAnalogClockVisible(true);
        timePicker.setSecondsVisible(true);
        themedTimePickers.add(timePicker);

        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBorder(BorderFactory.createTitledBorder("JTimePicker (LocalTime)"));
        JCheckBox format24 = new JCheckBox("Formato 24h", true);
        format24.addActionListener(e -> timePicker.setUse24HourFormat(format24.isSelected()));
        left.add(format24, BorderLayout.NORTH);
        left.add(timePicker, BorderLayout.CENTER);

        JDateTimePicker dtp = new JDateTimePicker(LocalDateTime.now().withSecond(0));
        dtp.setMinuteStep(5);
        dtp.setSecondsVisible(true);
        themedDateTimePickers.add(dtp);

        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBorder(BorderFactory.createTitledBorder("JDateTimePicker (LocalDateTime)"));
        JCheckBox showSec = new JCheckBox("Exibir segundos", true);
        showSec.addActionListener(e -> dtp.setSecondsVisible(showSec.isSelected()));
        right.add(showSec, BorderLayout.NORTH);
        right.add(dtp, BorderLayout.CENTER);

        panel.add(left);
        panel.add(right);
        return wrapWithSnippet(panel,
                "JDateTimePicker dtp = new JDateTimePicker();\ndtp.setMinuteStep(5);\nJTimePicker tp = new JTimePicker();\ntp.setAnalogClockVisible(true);");
    }

    private JPanel buildRangeCategory() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JDateRangePicker rangePicker = new JDateRangePicker(DateRange.QuickPreset.LAST_15_DAYS.resolve(LocalDate.now()));
        JLabel status = new JLabel("Período ativo: " + rangePicker.getStartDate() + " até " + rangePicker.getEndDate());
        rangePicker.addPropertyChangeListener("dateRange", evt ->
                status.setText("Período ativo: " + rangePicker.getStartDate() + " até " + rangePicker.getEndDate()));
        panel.add(status, BorderLayout.NORTH);
        panel.add(rangePicker, BorderLayout.CENTER);
        return wrapWithSnippet(panel,
                "JDateRangePicker range = new JDateRangePicker();\nLocalDate ini = range.getStartDate();\nLocalDate fim = range.getEndDate();");
    }

    private JPanel buildUtilitiesCategory() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        JSpinField spinField = new JSpinField(0, 100);
        spinField.setValue(42);
        JLocaleChooser localeChooser = new JLocaleChooser();
        JLabel activeLocale = new JLabel("Locale atual: " + localeChooser.getLocale().toLanguageTag());
        localeChooser.addPropertyChangeListener("locale", evt ->
                activeLocale.setText("Locale atual: " + localeChooser.getLocale().toLanguageTag()));

        addRow(panel, c, 0, "JSpinField (0..100):", spinField);
        addRow(panel, c, 1, "JLocaleChooser:", localeChooser);
        addRow(panel, c, 2, "Evento locale:", activeLocale);
        return wrapWithSnippet(panel,
                "JSpinField spin = new JSpinField(0, 100);\nJLocaleChooser locales = new JLocaleChooser(calendar);");
    }

    private JPanel buildIdePaletteOverview() {
        Class<?>[] beans = {
                JCalendar.class, JDayChooser.class, JMonthChooser.class, JYearChooser.class,
                JDateChooser.class, JTextFieldDateEditor.class, JSpinnerDateEditor.class,
                JTimePicker.class, JDateTimePicker.class, JDateRangePicker.class,
                JSpinField.class, JLocaleChooser.class
        };
        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 10));
        grid.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
        for (Class<?> bean : beans) {
            JPanel card = new JPanel(new BorderLayout(10, 4));
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xCBD5E1)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            try {
                BeanInfo info = Introspector.getBeanInfo(bean);
                Image icon32 = info.getIcon(BeanInfo.ICON_COLOR_32x32);
                String cat = String.valueOf(info.getBeanDescriptor().getValue("category"));
                JLabel iconLabel = icon32 != null ? new JLabel(new ImageIcon(icon32)) : new JLabel("?");
                JLabel nameLabel = new JLabel(info.getBeanDescriptor().getDisplayName() + "  [" + cat + "]");
                nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD));
                JLabel descLabel = new JLabel(info.getBeanDescriptor().getShortDescription());
                JPanel text = new JPanel(new GridLayout(2, 1));
                text.setOpaque(false);
                text.add(nameLabel);
                text.add(descLabel);
                card.add(iconLabel, BorderLayout.WEST);
                card.add(text, BorderLayout.CENTER);
            } catch (Exception ex) {
                card.add(new JLabel(bean.getSimpleName() + " — " + ex.getMessage()), BorderLayout.CENTER);
            }
            grid.add(card);
        }
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.add(new JLabel("Metadados JavaBeans carregados via Introspector.getBeanInfo(...) — ícones 32x32 embutidos nos JARs:"),
                BorderLayout.NORTH);
        wrapper.add(new JScrollPane(grid), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel wrapWithSnippet(Component center, String codeSnippet) {
        JPanel container = new JPanel(new BorderLayout(8, 10));
        container.add(center, BorderLayout.CENTER);
        JTextArea codeArea = new JTextArea(codeSnippet);
        codeArea.setEditable(false);
        codeArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        codeArea.setBorder(BorderFactory.createTitledBorder("Exemplo de uso (Java 21)"));
        container.add(codeArea, BorderLayout.SOUTH);
        return container;
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, String label, JComponent comp) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0.0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1.0;
        panel.add(comp, c);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            if (!FlatLafBridge.installLight()) {
                FlatLafBridge.installSystemLookAndFeel();
            }
            new JCalendarModernDemo().setVisible(true);
        });
    }
}
