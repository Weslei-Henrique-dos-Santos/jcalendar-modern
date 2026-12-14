/*
 * JCalendar Modern - Apache NetBeans Matisse GUI Builder Sample Form (Shofet)
 * Open this file in Apache NetBeans to edit visually in Design view.
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.demo;

import com.toedter.calendar.core.BusinessDayCalculator;
import com.toedter.calendar.core.BusinessDayCalculator.DeadlineResult;
import com.toedter.calendar.core.HolidayProvider;
import com.toedter.calendar.theme.FlatLafBridge;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.SwingUtilities;

public class ShofetNetBeansForm extends javax.swing.JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter BR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ShofetNetBeansForm() {
        initComponents();
        Locale ptBr = Locale.forLanguageTag("pt-BR");
        dateChooserDistribuicao.setLocale(ptBr);
        dateChooserDistribuicao.setHolidayProvider(HolidayProvider.brazilWithState("SP"));
        dateChooserDistribuicao.setLocalDate(LocalDate.now());
        dateTimePickerAudiencia.setLocale(ptBr);
        dateTimePickerAudiencia.setMinuteStep(15);
        dateRangePickerFiltro.setLocale(ptBr);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblDistribuicao = new javax.swing.JLabel();
        dateChooserDistribuicao = new com.toedter.calendar.JDateChooser();
        lblAudiencia = new javax.swing.JLabel();
        dateTimePickerAudiencia = new com.toedter.calendar.modern.JDateTimePicker();
        lblPeriodo = new javax.swing.JLabel();
        dateRangePickerFiltro = new com.toedter.calendar.modern.JDateRangePicker();
        btnCalcularPrazo = new javax.swing.JButton();
        lblResultado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Shofet — Formulário NetBeans Matisse (JCalendar Modern)");

        lblTitulo.setFont(lblTitulo.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        lblTitulo.setText("Cadastro Processual Shofet (NetBeans Form Designer)");

        lblDistribuicao.setText("Data de Distribuição:");

        lblAudiencia.setText("Audiência Agendada:");

        lblPeriodo.setText("Filtro de Prazos:");

        btnCalcularPrazo.setText("Calcular Prazo CPC (15 dias úteis)");
        btnCalcularPrazo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCalcularPrazoActionPerformed(evt);
            }
        });

        lblResultado.setText("Selecione a data de distribuição e clique em calcular.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo)
                    .addComponent(lblResultado, javax.swing.GroupLayout.DEFAULT_SIZE, 560, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDistribuicao)
                            .addComponent(lblAudiencia)
                            .addComponent(lblPeriodo))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(dateChooserDistribuicao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(dateTimePickerAudiencia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(dateRangePickerFiltro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(btnCalcularPrazo))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblTitulo)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDistribuicao)
                    .addComponent(dateChooserDistribuicao, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblAudiencia)
                    .addComponent(dateTimePickerAudiencia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPeriodo)
                    .addComponent(dateRangePickerFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnCalcularPrazo)
                .addGap(12, 12, 12)
                .addComponent(lblResultado)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCalcularPrazoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalcularPrazoActionPerformed
        LocalDate base = dateChooserDistribuicao.getLocalDate();
        if (base == null) {
            lblResultado.setText("Informe uma data de distribuição válida.");
            return;
        }
        DeadlineResult res = BusinessDayCalculator.calculateDeadline(
                base, 15, HolidayProvider.brazilWithState("SP"), true);
        lblResultado.setText("Vencimento CPC (15 dias úteis): " + res.dueDate().format(BR_DATE)
                + " (" + res.calendarDays() + " dias corridos, " + res.skippedHolidays().size()
                + " feriados, " + res.skippedRecessDays() + " dias de recesso)");
    }//GEN-LAST:event_btnCalcularPrazoActionPerformed

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            if (!FlatLafBridge.installLight()) {
                FlatLafBridge.installSystemLookAndFeel();
            }
            new ShofetNetBeansForm().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCalcularPrazo;
    private com.toedter.calendar.JDateChooser dateChooserDistribuicao;
    private com.toedter.calendar.modern.JDateRangePicker dateRangePickerFiltro;
    private com.toedter.calendar.modern.JDateTimePicker dateTimePickerAudiencia;
    private javax.swing.JLabel lblAudiencia;
    private javax.swing.JLabel lblDistribuicao;
    private javax.swing.JLabel lblPeriodo;
    private javax.swing.JLabel lblResultado;
    private javax.swing.JLabel lblTitulo;
    // End of variables declaration//GEN-END:variables
}
