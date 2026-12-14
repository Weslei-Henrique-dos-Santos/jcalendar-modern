/*
 * JCalendar Modern - Shofet & JDBC/SQLite Integration Examples
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.demo;

import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.core.BusinessDayCalculator;
import com.toedter.calendar.core.BusinessDayCalculator.DeadlineResult;
import com.toedter.calendar.core.DateRange;
import com.toedter.calendar.core.HolidayProvider;
import com.toedter.calendar.modern.JDateRangePicker;
import com.toedter.calendar.modern.JDateTimePicker;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Decoupled integration reference showing how the Shofet system
 * can use JCalendar Modern in Swing forms and persist values to JDBC / SQLite.
 */
public final class ShofetIntegrationExamples {

    private static final DateTimeFormatter SQLITE_DATE_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private ShofetIntegrationExamples() {
    }

    public static JPanel buildLegalFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Shofet — Cadastro de Processo, Audiência e Prazos"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JTextField numeroProcesso = new JTextField("0001234-56.2026.8.26.0100", 24);
        JDateChooser dataDistribuicao = new JDateChooser(LocalDate.now());
        dataDistribuicao.setLocale(Locale.forLanguageTag("pt-BR"));
        dataDistribuicao.setHolidayProvider(HolidayProvider.brazilWithState("SP"));

        JDateTimePicker dataAudiencia = new JDateTimePicker(LocalDateTime.now().plusDays(10).withHour(14).withMinute(0));
        dataAudiencia.setMinuteStep(15);

        JDateRangePicker filtroPrazos = new JDateRangePicker(
                DateRange.QuickPreset.LAST_30_DAYS.resolve(LocalDate.now()));

        JLabel resumo = new JLabel(" ");
        JButton validarBtn = new JButton("Calcular Dias Úteis do Período");
        validarBtn.addActionListener(e -> {
            DateRange range = filtroPrazos.getDateRange();
            long uteis = range.businessDays(HolidayProvider.brazilWithState("SP"));
            resumo.setText("Período: " + range.startDate() + " a " + range.endDate()
                    + " (" + range.totalDays() + " dias corridos / " + uteis + " dias úteis)");
        });

        int row = 0;
        addField(form, c, row++, "Nº do Processo (CNJ):", numeroProcesso);
        addField(form, c, row++, "Data de Distribuição:", dataDistribuicao);
        addField(form, c, row++, "Audiência Agendada:", dataAudiencia);
        addField(form, c, row++, "Filtro de Prazos:", filtroPrazos);
        addField(form, c, row++, "", validarBtn);
        addField(form, c, row, "Resumo:", resumo);
        return form;
    }

    // --- JDBC / SQLite persistence helpers (ISO-8601 TEXT or java.sql types) ---

    public static void bindLocalDateForSqlite(PreparedStatement ps, int index, LocalDate date) throws SQLException {
        if (date == null) {
            ps.setNull(index, java.sql.Types.VARCHAR);
        } else {
            ps.setString(index, date.toString()); // yyyy-MM-dd (sortable in SQLite)
        }
    }

    public static LocalDate readLocalDateFromSqlite(ResultSet rs, String column) throws SQLException {
        String raw = rs.getString(column);
        return (raw == null || raw.isBlank()) ? null : LocalDate.parse(raw);
    }

    public static void bindLocalDateTimeForSqlite(PreparedStatement ps, int index, LocalDateTime dateTime)
            throws SQLException {
        if (dateTime == null) {
            ps.setNull(index, java.sql.Types.VARCHAR);
        } else {
            ps.setString(index, dateTime.format(SQLITE_DATE_TIME));
        }
    }

    public static LocalDateTime readLocalDateTimeFromSqlite(ResultSet rs, String column) throws SQLException {
        String raw = rs.getString(column);
        return (raw == null || raw.isBlank()) ? null : LocalDateTime.parse(raw, SQLITE_DATE_TIME);
    }

    public static DeadlineResult calculateCpcDeadline(LocalDate publicationDate, int businessDays) {
        return calculateCpcDeadline(publicationDate, businessDays, null, true);
    }

    public static DeadlineResult calculateCpcDeadline(
            LocalDate publicationDate, int businessDays, String uf, boolean suspendJudicialRecess) {
        HolidayProvider provider = (uf == null || uf.isBlank())
                ? HolidayProvider.brazilNational()
                : HolidayProvider.brazilWithState(uf);
        return BusinessDayCalculator.calculateDeadline(
                publicationDate, businessDays, provider, suspendJudicialRecess);
    }

    private static void addField(JPanel panel, GridBagConstraints c, int row, String label, javax.swing.JComponent comp) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0.0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1.0;
        panel.add(comp, c);
    }
}
