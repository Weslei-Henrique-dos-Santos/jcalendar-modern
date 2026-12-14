# JCalendar Modern (Java 21 + Swing + Maven)

Modernização completa do JCalendar original (Kai Toedter, LGPL v2.1) para **Java 21**, preservando compatibilidade com `com.toedter.calendar.*` e introduzindo suporte nativo a `java.time`, temas claro/escuro com FlatLaf opcional, feriados brasileiros, `JDateTimePicker`, `JTimePicker`, `JDateRangePicker` e exemplos de integração com o Shofet (Swing + JDBC/SQLite).

## Estrutura Multi-Módulo Maven
- `jcalendar-core/` — `DateRange`, `JavaTimeConverters`, `HolidayProvider`, `CalendarEvent`
- `jcalendar-locales/` — `JCalendarMessages` e `ResourceBundle` UTF-8 (`pt_BR`, `pt_PT`, `en`, `es`, `de`, `fr`)
- `jcalendar-themes/` — `JCalendarThemeConfig`, `FlatLafBridge` (opcional), `VectorIcons`, `JCalendarTheme`
- `jcalendar-swing/` — `JCalendar`, `JDateChooser`, `JDayChooser`, `JMonthChooser`, `JYearChooser`, `JTextFieldDateEditor`, `JSpinnerDateEditor`, `JDateChooserCellEditor`, `JSpinField`, `JLocaleChooser`, `JTitlePanel`, `UTF8ResourceBundle`
- `jcalendar-datetime/` — `JDateTimePicker`, `JTimePicker`, `JDateRangePicker`
- `jcalendar-demo/` — `JCalendarModernDemo` (`JFrame`), `ShofetIntegrationExamples` e `ShofetNetBeansForm`
- `jcalendar-tests/` — Suíte JUnit 5 (`JCalendarModernTestSuite`, `BusinessDayCalculatorTest`)
- `docs/` — Auditoria Java 21, Guia de Migração, Manual Shofet/JDBC, Guia NetBeans e Lista de Dependências

## Compilação e Testes (Java 21 + Maven 3.9+)
```bash
mvn clean test package javadoc:javadoc
```

## Executar a Aplicação de Demonstração Swing
```bash
java -cp "jcalendar-demo/target/*:jcalendar-datetime/target/*:jcalendar-swing/target/*:jcalendar-themes/target/*:jcalendar-locales/target/*:jcalendar-core/target/*" com.toedter.calendar.demo.JCalendarModernDemo
```

## Abrir no Apache NetBeans (21+ / Java 21)
- **Maven (recomendado)**: **File → Open Project** em `jcalendar-modern/` (inclui `nb-configuration.xml` e `jcalendar-demo/nbactions.xml` prontos para **F6 Run**).
- **Ant clássico (`nbproject/`)**: **File → Open Project** em `jcalendar-modern/netbeans-ant-project/`.
- **Paleta Matisse (Drag & Drop)**: após o build, importe os JARs via **Tools → Palette → Swing/AWT Components → Add from JAR...** (`BeanInfo` + `Java-Bean: True` já configurados) e abra `ShofetNetBeansForm.java` no modo **Design**. Veja `docs/GUIA_NETBEANS.md`.

## Licença
GNU Lesser General Public License v2.1 — Copyright (C) 1999–2011 Kai Toedter e contribuidores. Veja `LICENSE`.
