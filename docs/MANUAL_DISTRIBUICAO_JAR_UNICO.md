# Manual Oficial — Distribuição em JAR Único (`jcalendar-modern-all-2.0.0.jar`)

O módulo **`jcalendar-distribution`** empacota todos os módulos de produção do **JCalendar Modern 2.0.0** em uma única biblioteca Swing independente, mantendo internamente a arquitetura modular Maven e preservando 100% da compatibilidade binária com o JCalendar 1.4 e o OpenSwing.

---

## 1. Como Gerar e Localizar o JAR Único (Java 21 + Maven)

Na raiz do projeto (`jcalendar-modern/`):

```bash
# Compilar módulos, executar JUnit 5, gerar jcalendar-modern-all-2.0.0.jar e validar o JAR isolado
mvn clean install
```

Para gerar apenas o empacotamento (sem instalar no `~/.m2`):

```bash
mvn clean package
```

### Perfis opcionais de distribuição
- **Gerar `-sources.jar` e `-javadoc.jar` complementares**:
  ```bash
  mvn clean install -Pdist-docs
  ```
- **Incluir FlatLaf 3.5.4 dentro do JAR único** (recomendado apenas para aplicações standalone que ainda não possuem FlatLaf no classpath; para a Palette do NetBeans 21+, mantenha o padrão sem embutir FlatLaf para evitar conflito com o FlatLaf interno da própria IDE):
  ```bash
  mvn clean install -Pwith-flatlaf
  ```

### Localização dos artefatos gerados
```text
jcalendar-modern/
└── jcalendar-distribution/
    └── target/
        ├── jcalendar-modern-all-2.0.0.jar          <- Biblioteca principal (instalar nas IDEs e no SGJ/Shofet)
        ├── jcalendar-modern-all-2.0.0-sources.jar  <- Opcional (-Pdist-docs)
        └── jcalendar-modern-all-2.0.0-javadoc.jar  <- Opcional (-Pdist-docs)
```

---

## 2. Relatório de Classes, Recursos e Dependências Incluídos

### Módulos empacotados (produção apenas)
| Módulo | Conteúdo incluído no `jcalendar-modern-all-2.0.0.jar` |
| --- | --- |
| `jcalendar-core` | `BusinessDayCalculator`, `DateRange`, `HolidayProvider`, `JavaTimeConverters` |
| `jcalendar-locales` | `JCalendarMessages` + 7 bundles UTF-8 (`jcalendar.properties`, `_pt_BR`, `_pt_PT`, `_en`, `_es`, `_de`, `_fr`) |
| `jcalendar-themes` | `FlatLafBridge`, `JCalendarThemeConfig`, `VectorIcons`, `JCalendarTheme` |
| `jcalendar-swing` | `JCalendar`, `JDayChooser`, `JMonthChooser`, `JYearChooser`, `JDateChooser`, `JTextFieldDateEditor`, `JSpinnerDateEditor`, `JDateChooserCellEditor`, `JSpinField`, `JLocaleChooser`, `JTitlePanel`, `IDateEditor`, `IDateEvaluator`, `MinMaxDateEvaluator`, `DateUtil`, `UTF8ResourceBundle`, `BeanInfoSupport` + **9 classes `BeanInfo`** + **18 PNGs transparentes** (`16x16` e `32x32`) |
| `jcalendar-datetime` | `JTimePicker`, `JDateTimePicker`, `JDateRangePicker` + **3 classes `BeanInfo`** + **6 PNGs transparentes** (`16x16` e `32x32`) |
| `jcalendar-distribution` | `META-INF/MANIFEST.MF` (12 seções `Java-Bean: True`, sem `Main-Class`), `LICENSE.txt` (LGPL v2.1 integral na raiz), `META-INF/LICENSE.txt`, `META-INF/NOTICE.txt` |

### Módulos e artefatos explicitamente EXCLUÍDOS
- `jcalendar-demo` (`com.toedter.calendar.demo.*`) — excluído.
- `jcalendar-tests` (`*Test.class`, `*IT.class`, JUnit 5) — excluído.
- Assinaturas antigas (`META-INF/*.SF`, `*.DSA`, `*.RSA`) e `module-info.class` conflitantes — excluídos via filtro Shade.

### Dependências de terceiros
- **Obrigatórias em runtime**: **nenhuma** (100% JDK 21 `java.base` + `java.desktop`).
- **Opcional**: `com.formdev:flatlaf:3.5.4` (integrada via reflexão em `FlatLafBridge`, sem causar `ClassNotFoundException` se ausente e sem conflitar com o FlatLaf da IDE).

### Correções de compilação verificadas
- **`JDateTimePicker.java`**: o erro anterior `variable popup might not have been initialized` foi corrigido garantindo que todos os campos `final` (`editorField`, `triggerButton`, `calendar`, `timePicker`, `nowButton`, `clearButton`, `cancelButton`, `popup`) sejam instanciados antes do registro de qualquer listener/lambda.

---

## 3. Relatório de Compatibilidade Binária com OpenSwing

O Maven Shade Plugin foi configurado **sem relocação de pacotes** e com **`<minimizeJar>false</minimizeJar>`**, mantendo intactos os pacotes `com.toedter.calendar` e `com.toedter.components`.

Validação obrigatória com `javap` diretamente sobre o JAR único:
```bash
javap -cp jcalendar-distribution/target/jcalendar-modern-all-2.0.0.jar -s com.toedter.calendar.JDateChooser
```

Assinaturas críticas preservadas para o `org.openswing.swing.client.DateControl`:
- `public JDateChooser(IDateEditor)` → `(Lcom/toedter/calendar/IDateEditor;)V`
- `public JDateChooser()` → `()V`
- `public JDateChooser(Date)` → `(Ljava/util/Date;)V`
- `public JDateChooser(Date, String)` → `(Ljava/util/Date;Ljava/lang/String;)V`
- `public JDateChooser(Date, String, IDateEditor)` → `(Ljava/util/Date;Ljava/lang/String;Lcom/toedter/calendar/IDateEditor;)V`
- `public JDateChooser(String, String, char)` → `(Ljava/lang/String;Ljava/lang/String;C)V`
- `public JDateChooser(JCalendar, Date, String, IDateEditor)` → `(Lcom/toedter/calendar/JCalendar;Ljava/util/Date;Ljava/lang/String;Lcom/toedter/calendar/IDateEditor;)V`
- `public void setIcon(ImageIcon)` → `(Ljavax/swing/ImageIcon;)V`

---

## 4. Verificação de Integridade do JAR (`jar tf`)

```bash
# Inspecionar classes, 12 BeanInfo, 24 PNGs, 7 bundles i18n e licença LGPL v2.1
jar tf jcalendar-distribution/target/jcalendar-modern-all-2.0.0.jar | grep -E '^LICENSE\.txt$|META-INF/(LICENSE|NOTICE)\.txt$|BeanInfo\.class|modern/icons/.*\.png|i18n/.*\.properties'

# Confirmar ausência de demo e testes
jar tf jcalendar-distribution/target/jcalendar-modern-all-2.0.0.jar | grep -E 'calendar/demo/|Test\.class' || echo "OK: sem demo nem testes"

# Conferir as 12 seções Java-Bean: True no MANIFEST.MF
unzip -p jcalendar-distribution/target/jcalendar-modern-all-2.0.0.jar META-INF/MANIFEST.MF
```

Durante `mvn clean install`, o teste de integração **`UnifiedJarIntegrityIT`** (Maven Failsafe) executa automaticamente a inspeção do `JarFile` e instancia os 14 componentes + 12 `BeanInfo`/ícones + `JDateChooser(IDateEditor)` em um `URLClassLoader` completamente isolado apontando exclusivamente para `jcalendar-modern-all-2.0.0.jar`.

---

## 5. Instalação no Apache NetBeans GUI Builder (Matisse)

1. Gere o JAR com `mvn clean install`.
2. Abra **Tools > Palette > Swing/AWT Components**.
3. Crie uma categoria (ou as 5 categorias: `Calendar`, `Date`, `Time`, `Range`, `Utilities`) via **New Category...**.
4. Clique em **Add from JAR...** e selecione `jcalendar-distribution/target/jcalendar-modern-all-2.0.0.jar`.
5. Selecione os 12 componentes exibidos com seus ícones PNG próprios, clique em **Next**, escolha a categoria e conclua em **Finish**.
6. Adicione o mesmo JAR às bibliotecas/dependências do projeto de destino antes de arrastar os componentes para um formulário `.form`.

---

## 6. Instalação no Eclipse WindowBuilder

1. Copie ou referencie `jcalendar-modern-all-2.0.0.jar` no **Java Build Path > Libraries > Classpath** do projeto Eclipse (ou via Maven).
2. Abra um `JFrame`/`JPanel` na aba **Design** do WindowBuilder.
3. Clique com o botão direito na **Palette > Palette Manager...**.
4. Clique em **Add Category...** (ex.: `JCalendar Modern`) e em seguida **Import Jar...**, selecionando `jcalendar-modern-all-2.0.0.jar`.
5. Marque os componentes desejados (ou use **Choose Component** na Palette Custom Controls). Nome, ícone, propriedades e construtor sem argumentos serão reconhecidos automaticamente via `BeanInfo`.

---

## 7. Exemplos de Uso (Swing, OpenSwing, FlatLaf e SGJ/Shofet)

### Formulário Swing com `java.time`
```java
JDateChooser dataDistribuicao = new JDateChooser(LocalDate.now());
dataDistribuicao.setDateFormatString("dd/MM/yyyy");

JDateTimePicker audiencia = new JDateTimePicker(LocalDateTime.of(2026, 10, 20, 14, 30));
audiencia.setMinuteStep(15);

JDateRangePicker filtroPeriodo = new JDateRangePicker();
LocalDate inicio = filtroPeriodo.getStartDate();
LocalDate fim = filtroPeriodo.getEndDate();
```

### Integração com OpenSwing (`DateControl`)
```java
// OpenSwing instancia internamente new JDateChooser(IDateEditor) — totalmente preservado:
org.openswing.swing.client.DateControl dateControl = new org.openswing.swing.client.DateControl();
dateControl.setDate(new java.util.Date());
```

### Integração com FlatLaf (opcional)
```java
if (com.toedter.calendar.theme.FlatLafBridge.installLight()) {
    // FlatLaf 3.5.4 ativo no classpath
}
```

### Uso no SGJ / Shofet via Maven (JAR único)
```xml
<dependency>
    <groupId>com.toedter.calendar</groupId>
    <artifactId>jcalendar-distribution</artifactId>
    <version>2.0.0</version>
</dependency>
```

---

## 8. Verificação de Versões e Resolução de Conflitos (JCalendar 1.4 legado)

Ao migrar o SGJ/Shofet ou projetos com OpenSwing, confirme que **não** existe nenhum `jcalendar-1.4.jar` antigo no classpath simultaneamente:

```bash
mvn dependency:tree | grep -i jcalendar
```

Caso alguma dependência transitiva (como o OpenSwing) ainda puxe o artefato antigo `com.toedter:jcalendar`, adicione uma exclusão explícita no `pom.xml` consumidor:

```xml
<dependency>
    <groupId>org.openswing</groupId>
    <artifactId>openswing-client</artifactId>
    <version>...</version>
    <exclusions>
        <exclusion>
            <groupId>com.toedter</groupId>
            <artifactId>jcalendar</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

---

## 9. Diferença entre Validação Automatizada e Validação Manual nas IDEs

- **Validação automatizada (Maven + JUnit 5 + Failsafe)**: `mvn clean install` compila em Java 21, roda as 6 suítes de testes em `jcalendar-tests`, empacota `jcalendar-modern-all-2.0.0.jar` e executa `UnifiedJarIntegrityIT` em `URLClassLoader` isolado.
- **Validação manual nas IDEs (obrigatória na estação do desenvolvedor)**:
  - **NetBeans**: importar JAR na Palette, conferir ícones 16x16/32x32 nos temas claro e escuro, arrastar componentes, alterar propriedades, salvar, reabrir `.form`, fazer **Clean and Build** e executar.
  - **Eclipse**: importar JAR no Build Path e Palette Custom Controls, testar **Choose Component**, arrastar componentes, inspecionar código gerado e executar o formulário.
