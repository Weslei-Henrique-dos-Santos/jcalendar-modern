# Guia de Migração — JCalendar 1.4 para JCalendar Modern 2.0

## 1. Compatibilidade Direta (Drop-in)
Os pacotes `com.toedter.calendar` e `com.toedter.components` foram preservados. Código existente continua compilando sem alterações imediatas:

```java
JDateChooser chooser = new JDateChooser();
chooser.setDate(new Date());
Date selecionada = chooser.getDate();
```

## 2. Migração Gradual para `java.time`
Novas telas podem adotar diretamente `LocalDate`, `LocalTime`, `LocalDateTime` e `DateRange`:

```java
// Antes (JCalendar 1.4)
JDateChooser chooser = new JDateChooser(new Date());
Date dt = chooser.getDate();

// Depois (JCalendar Modern 2.0)
JDateChooser chooser = new JDateChooser(LocalDate.now());
chooser.setLocale(Locale.forLanguageTag("pt-BR"));
chooser.setHolidayProvider(HolidayProvider.brazilNational());
LocalDate localDate = chooser.getLocalDate();
```

## 3. Novos Componentes
- **Data + Hora**: `JDateTimePicker` (`getDateTime()` / `setDateTime(LocalDateTime)`, `setMinuteStep(int)`, `setSecondsVisible(boolean)`, `setMinimumDateTime(...)`, `setMaximumDateTime(...)`).
- **Horário Isolado**: `JTimePicker` (`getTime()` / `setTime(LocalTime)`, `setUse24HourFormat(boolean)`, `setAnalogClockVisible(boolean)`).
- **Períodos**: `JDateRangePicker` (`getDateRange()` retornando o record imutável `DateRange`, com 10 atalhos rápidos e validação cronológica).

## 4. Substituição do JGoodies por FlatLaf (Opcional)
Remova `jgoodies-looks` e `jgoodies-common` do classpath. Se desejar usar FlatLaf:
```java
FlatLafBridge.installLight(); // ou FlatLafBridge.installDark()
```
Caso FlatLaf não esteja no classpath, a biblioteca funciona normalmente com o Look and Feel padrão do Swing.
