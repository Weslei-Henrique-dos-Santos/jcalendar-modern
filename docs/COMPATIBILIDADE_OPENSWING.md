# Relatório de Compatibilidade Binária — JCalendar Modern 2.0.0 & OpenSwing

## 1. Causa do erro `NoSuchMethodError` no OpenSwing
`org.openswing.swing.client.DateControl.<init>(DateControl.java:83)` invoca diretamente o descritor JVM do JCalendar 1.4:

```text
com.toedter.calendar.JDateChooser.<init>(Lcom/toedter/calendar/IDateEditor;)V
```

Na versão anterior do `jcalendar-swing`, apenas os construtores `()`, `(Date)`, `(LocalDate)`, `(String, String, char)` e `(JCalendar, Date, String, IDateEditor)` estavam presentes, faltando os sobrecargas intermediárias originais do JCalendar 1.4 (incluindo `JDateChooser(IDateEditor)`).

## 2. Assinaturas públicas restauradas e preservadas

### `com.toedter.calendar.JDateChooser` (`implements ActionListener, PropertyChangeListener`)
- `public JDateChooser()` — `()V`
- `public JDateChooser(IDateEditor dateEditor)` — `(Lcom/toedter/calendar/IDateEditor;)V`
- `public JDateChooser(Date date)` — `(Ljava/util/Date;)V`
- `public JDateChooser(Date date, String dateFormatString)` — `(Ljava/util/Date;Ljava/lang/String;)V`
- `public JDateChooser(Date date, String dateFormatString, IDateEditor dateEditor)` — `(Ljava/util/Date;Ljava/lang/String;Lcom/toedter/calendar/IDateEditor;)V`
- `public JDateChooser(String datePattern, String maskPattern, char placeholder)` — `(Ljava/lang/String;Ljava/lang/String;C)V`
- `public JDateChooser(JCalendar jcal, Date date, String dateFormatString, IDateEditor dateEditor)` — `(Lcom/toedter/calendar/JCalendar;Ljava/util/Date;Ljava/lang/String;Lcom/toedter/calendar/IDateEditor;)V`
- `public JDateChooser(LocalDate localDate)` — `(Ljava/time/LocalDate;)V` *(adição moderna Java 21)*
- Métodos restaurados: `getCalendarButton()`, `setIcon(ImageIcon)` (`(Ljavax/swing/ImageIcon;)V`) + `setIcon(Icon)`, `actionPerformed(ActionEvent)`, `cleanup()`, `setFont(Font)`, `updateUI()`, `requestFocusInWindow()`, `isEnabled()`.
- Campos `protected` preservados sem `final`: `dateEditor`, `calendarButton`, `jcalendar`, `popup`, `isInitialized`, `dateSelected`, `lastSelectedDate`.
- *Observação*: `JDateChooser(String)` **não existia** no JCalendar 1.4 original (que utiliza `JDateChooser(Date, String)` ou `JDateChooser(String, String, char)`), portanto não foi inventado para preservar fidelidade à API original.

### `com.toedter.calendar.JTextFieldDateEditor` (`implements IDateEditor, CaretListener, FocusListener, ActionListener`)
- `public JTextFieldDateEditor()`
- `public JTextFieldDateEditor(String datePattern, String maskPattern, char placeholder)`
- `public JTextFieldDateEditor(boolean showMask, String datePattern, String maskPattern, char placeholder)`
- Métodos restaurados: `createMaskFromDatePattern(String)`, `isMaskVisible()`, `setMaskVisible(boolean)`, `protected setDate(Date, boolean)`, `caretUpdate`, `focusGained`, `focusLost`, `actionPerformed`.

### `com.toedter.calendar.JSpinnerDateEditor` (`implements IDateEditor, FocusListener, ChangeListener`)
- `public JSpinnerDateEditor()`
- Métodos restaurados: `setDate(Date, boolean)`, `stateChanged`, `focusGained`, `focusLost`.

### `com.toedter.calendar.JCalendar`
- Todos os 9 construtores originais do JCalendar 1.4 restaurados (`()`, `(Date)`, `(Calendar)`, `(Locale)`, `(Date, Locale)`, `(Date, boolean)`, `(Locale, boolean)`, `(boolean)`, `(Date, Locale, boolean, boolean)`) + construtor moderno `(LocalDate, Locale, boolean, boolean)`.

## 3. Verificação local obrigatória (Java 21 + `javap` + OpenSwing)

```bash
# 1. Compilar e instalar todos os módulos no repositório Maven local
mvn clean install

# 2. Validar o descritor JVM exato no JAR gerado
javap -cp jcalendar-swing/target/jcalendar-swing-2.0.0.jar -s com.toedter.calendar.JDateChooser | grep -A1 "JDateChooser("

# 3. Verificar ausência de JARs antigos duplicados no projeto consumidor (Shofet)
mvn dependency:tree | grep -i jcalendar

# 4. Executar o teste real com o JAR do OpenSwing no classpath (ex.: openswing-client.jar)
mvn -pl jcalendar-tests test -Dtest=OpenSwingCompatibilityTest \
    -DargLine="-Djava.awt.headless=true" \
    -Dmaven.test.additionalClasspath=/caminho/para/openswing-client.jar
```
