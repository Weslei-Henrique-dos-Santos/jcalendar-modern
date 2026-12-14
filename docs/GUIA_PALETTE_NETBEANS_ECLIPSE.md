# Guia de Integração Visual — NetBeans GUI Builder (Matisse) e Eclipse WindowBuilder

O **JCalendar Modern 2.0.0** fornece suporte completo a JavaBeans (`BeanInfo`), ícones PNG transparentes em `16x16` e `32x32` embutidos diretamente nos JARs, entradas `Java-Bean: True` no `META-INF/MANIFEST.MF` e inicialização segura em tempo de design (`Beans.isDesignTime()`).

---

## 1. Categorias e Componentes Registrados (12 JavaBeans)

| Categoria na Palette | Componente | BeanInfo | Ícones no JAR (`/com/toedter/calendar/modern/icons/`) | Módulo JAR |
| --- | --- | --- | --- | --- |
| **JCalendar Modern — Calendar** | `com.toedter.calendar.JCalendar` | `JCalendarBeanInfo` | `calendar-16.png` / `calendar-32.png` | `jcalendar-swing` |
| **JCalendar Modern — Calendar** | `com.toedter.calendar.JDayChooser` | `JDayChooserBeanInfo` | `day-chooser-16.png` / `day-chooser-32.png` | `jcalendar-swing` |
| **JCalendar Modern — Calendar** | `com.toedter.calendar.JMonthChooser` | `JMonthChooserBeanInfo` | `month-chooser-16.png` / `month-chooser-32.png` | `jcalendar-swing` |
| **JCalendar Modern — Calendar** | `com.toedter.calendar.JYearChooser` | `JYearChooserBeanInfo` | `year-chooser-16.png` / `year-chooser-32.png` | `jcalendar-swing` |
| **JCalendar Modern — Date** | `com.toedter.calendar.JDateChooser` | `JDateChooserBeanInfo` | `date-chooser-16.png` / `date-chooser-32.png` | `jcalendar-swing` |
| **JCalendar Modern — Date** | `com.toedter.calendar.JTextFieldDateEditor` | `JTextFieldDateEditorBeanInfo` | `text-field-date-editor-16.png` / `text-field-date-editor-32.png` | `jcalendar-swing` |
| **JCalendar Modern — Date** | `com.toedter.calendar.JSpinnerDateEditor` | `JSpinnerDateEditorBeanInfo` | `spinner-date-editor-16.png` / `spinner-date-editor-32.png` | `jcalendar-swing` |
| **JCalendar Modern — Time** | `com.toedter.calendar.modern.JTimePicker` | `JTimePickerBeanInfo` | `time-picker-16.png` / `time-picker-32.png` | `jcalendar-datetime` |
| **JCalendar Modern — Time** | `com.toedter.calendar.modern.JDateTimePicker` | `JDateTimePickerBeanInfo` | `date-time-picker-16.png` / `date-time-picker-32.png` | `jcalendar-datetime` |
| **JCalendar Modern — Range** | `com.toedter.calendar.modern.JDateRangePicker` | `JDateRangePickerBeanInfo` | `date-range-picker-16.png` / `date-range-picker-32.png` | `jcalendar-datetime` |
| **JCalendar Modern — Utilities** | `com.toedter.components.JSpinField` | `JSpinFieldBeanInfo` | `spin-field-16.png` / `spin-field-32.png` | `jcalendar-swing` |
| **JCalendar Modern — Utilities** | `com.toedter.components.JLocaleChooser` | `JLocaleChooserBeanInfo` | `locale-chooser-16.png` / `locale-chooser-32.png` | `jcalendar-swing` |

> Todos os 24 PNGs possuem fundo transparente e paleta de alto contraste (azul `#1D8CF8` para Calendar/Date e verde-petróleo `#0FA892` para Time/Range/Utilities), mantendo legibilidade nos temas Claro e Escuro do NetBeans, Eclipse, FlatLaf, Metal e Nimbus.

---

## 2. Compilação e Geração dos JARs (Java 21)

Na raiz de `jcalendar-modern/`:

```bash
mvn clean install
```

Artefatos gerados:
- `jcalendar-core/target/jcalendar-core-2.0.0.jar` — Núcleo `java.time`, feriados e dias úteis.
- `jcalendar-locales/target/jcalendar-locales-2.0.0.jar` — `ResourceBundle` UTF-8 (6 idiomas).
- `jcalendar-themes/target/jcalendar-themes-2.0.0.jar` — `FlatLafBridge`, `JCalendarThemeConfig`, `VectorIcons`.
- `jcalendar-swing/target/jcalendar-swing-2.0.0.jar` — 9 componentes Swing + 9 `BeanInfo` + 18 PNGs + `Java-Bean: True`.
- `jcalendar-datetime/target/jcalendar-datetime-2.0.0.jar` — 3 pickers modernos + 3 `BeanInfo` + 6 PNGs + `Java-Bean: True`.
- **`jcalendar-distribution/target/jcalendar-modern-all-2.0.0.jar`** — **JAR único completo (recomendado para Palette do NetBeans, Eclipse WindowBuilder e SGJ/Shofet)** contendo todos os módulos de produção, 12 `BeanInfo`, 24 PNGs e 12 seções `Java-Bean: True` no manifesto.

---

## 3. Verificação de Empacotamento (`jar tf`) e Assinaturas OpenSwing (`javap`)

```bash
# 1. Conferir os 24 PNGs e os 12 BeanInfo dentro do JAR completo
jar tf jcalendar-distribution/target/jcalendar-modern-all-2.0.0.jar | grep -E 'modern/icons/.*\.png|BeanInfo\.class'

# 2. Conferir os 18 PNGs e 9 BeanInfo no JAR modular Swing
jar tf jcalendar-swing/target/jcalendar-swing-2.0.0.jar | grep -E 'modern/icons/.*\.png|BeanInfo\.class'

# 3. Conferir os 6 PNGs e 3 BeanInfo no JAR modular DateTime
jar tf jcalendar-datetime/target/jcalendar-datetime-2.0.0.jar | grep -E 'modern/icons/.*\.png|BeanInfo\.class'

# 4. Validar assinatura binária exigida pelo OpenSwing DateControl
javap -cp jcalendar-swing/target/jcalendar-swing-2.0.0.jar -s com.toedter.calendar.JDateChooser
```

Confirme no `javap` a presença exata de:
- `public com.toedter.calendar.JDateChooser(com.toedter.calendar.IDateEditor);` → `(Lcom/toedter/calendar/IDateEditor;)V`
- `public void setIcon(javax.swing.ImageIcon);` → `(Ljavax/swing/ImageIcon;)V`

---

## 4. Instalação na Palette do Apache NetBeans (GUI Builder / Matisse)

1. Abra **Tools > Palette > Swing/AWT Components**.
2. Clique em **New Category...** e crie as categorias desejadas (ou uma categoria raiz):
   - `JCalendar Modern — Calendar`
   - `JCalendar Modern — Date`
   - `JCalendar Modern — Time`
   - `JCalendar Modern — Range`
   - `JCalendar Modern — Utilities`
3. Clique em **Add from JAR...** e selecione `jcalendar-distribution/target/jcalendar-modern-all-2.0.0.jar` (ou `netbeans-ant-project/dist/JCalendarModern.jar`).
4. O NetBeans exibirá automaticamente os **12 componentes** com seus ícones próprios (sem ponto de interrogação).
5. Selecione os componentes da categoria correspondente, clique em **Next**, escolha a categoria e clique em **Finish**.
6. No projeto consumidor (ex.: **Shofet**), certifique-se de que `jcalendar-modern-all-2.0.0.jar` (ou os artefatos Maven via `jcalendar-bom`) esteja no classpath do projeto antes de arrastar os componentes para o formulário `.form`.

---

## 5. Instalação no Eclipse WindowBuilder

### Opção A — Palette Manager (Import JAR / Add Component)
1. Adicione `jcalendar-modern-all-2.0.0.jar` (ou as dependências Maven do JCalendar Modern) ao **Build Path** do projeto Eclipse.
2. Abra qualquer classe `JFrame` ou `JPanel` na aba **Design** do WindowBuilder.
3. Clique com o botão direito sobre a **Palette** > **Palette Manager...**.
4. Clique em **Add Category...** para criar as categorias (`JCalendar Modern — Calendar`, `Date`, `Time`, `Range`, `Utilities`).
5. Para importar em lote, clique em **Import Jar...**, selecione `jcalendar-modern-all-2.0.0.jar` e marque os 12 componentes JavaBeans.
6. Para adicionar manualmente um componente específico, clique em **Add Component...**, informe a classe (ex.: `com.toedter.calendar.modern.JDateTimePicker`) — o WindowBuilder preencherá automaticamente nome, descrição, propriedades e ícone via `BeanInfo`.

### Opção B — Choose Component
1. Na Palette do WindowBuilder, clique em **Choose Component**.
2. Digite o nome do componente (ex.: `JDateTimePicker`, `JDateRangePicker`, `JCalendar`, `JDateChooser`).
3. Posicione no layout desejado e edite as propriedades no painel **Properties** (ex.: `dateFormatString`, `minuteStep`, `analogClockVisible`, `todayButtonVisible`).

---

## 6. Roteiro de Validação Manual (NetBeans & Eclipse)

Execute este checklist localmente nos dois IDEs após o `mvn clean install`:

- [ ] **NetBeans Palette**: Adicionar `jcalendar-modern-all-2.0.0.jar`; conferir ícones 16x16 e 32x32 visíveis nos temas Claro e Escuro sem ícones genéricos (`?`).
- [ ] **NetBeans Matisse**: Arrastar `JCalendar`, `JDateChooser`, `JDateTimePicker`, `JTimePicker` e `JDateRangePicker` para um `JFrame`; editar propriedades (`todayButtonVisible`, `minuteStep`, `analogClockVisible`, `dateFormatString`); salvar, fechar e reabrir o `.form`; executar **Clean and Build**.
- [ ] **Eclipse WindowBuilder**: Importar JAR na Palette Custom Controls; testar **Choose Component**; arrastar componentes; verificar geração automática de código Swing, salvar, reabrir e compilar.
- [ ] **OpenSwing**: Instanciar `org.openswing.swing.client.DateControl` em um formulário Swing do Shofet com `jcalendar-swing-2.0.0.jar` no classpath (garantindo ausência de `jcalendar-1.4.jar` duplicado via `mvn dependency:tree`).
- [ ] **Demo Desktop**: Executar `java -jar jcalendar-demo/target/jcalendar-demo-2.0.0.jar` (ou `mvn -pl jcalendar-demo exec:java`) e alternar entre **FlatLaf Light**, **FlatLaf Dark**, **Metal** e **Nimbus**.
