# Auditoria Técnica e Relatório de Compatibilidade Java 21 — JCalendar Modern

## 1. Inventário do Projeto Original (`jcalendar-master.zip`)
- **Versão original**: JCalendar 1.4.1 (2011), autoria de Kai Toedter (`kai@toedter.com`), licença GNU LGPL v2.1.
- **Sistema de build original**: Apache Ant (`JCalendar/src/build.xml`) com `source="1.4"` (produção) e `source="1.5"` (testes), além de caminho fixo Windows (`d:/Apache2.2/htdocs/jcalendar/ibuild`).
- **Dependências legadas encontradas em `JCalendar/lib/`**:
  - `jgoodies-looks-2.4.1.jar` e `jgoodies-common-1.2.0.jar` (Look & Feel Plastic3D de 2011).
  - `junit-4.6.jar` e suítes duplicadas em `test-junit3/` e `test-junit4/`.
- **Módulo auxiliar `JCalendar-Locale-Util`**:
  - Contém `LocalizationService.java` com dependências removidas no Java 11+/Jakarta (`com.sun.jersey.*`, `javax.ws.rs.*`, `org.json.simple.*`) e uma chave de API Google Translate hardcoded. Foi isolado e removido do núcleo obrigatório.

## 2. Incompatibilidades Reais com Java 21 Encontradas
1. **`javac source="1.4"` / `1.5`**: rejeitado pelo compilador do JDK 21 (mínimo suportado: `--release 8`).
2. **`javax.swing.JApplet`** em `JCalendarDemo.java`: obsoleto para remoção desde o Java 9/17. Substituído por `JCalendarModernDemo extends JFrame`.
3. **Construtores primitivos obsoletos para remoção**:
   - `new Integer(...)` em `JDayChooser.java:581`, `JYearChooser.java:69`, `JSpinField.java:177` → substituídos por `Integer.parseInt` / `Integer.valueOf`.
   - `new Boolean(...)` em `JCalendarDemo.java:486,491` → removidos.
   - `new Locale(String)` → substituído por `Locale.forLanguageTag("pt-BR")`.
4. **`UTF8ResourceBundle.java`**: contorno da era Java 1.4 para propriedades ISO-8859-1. Mantido apenas como fachada de compatibilidade delegando ao `ResourceBundle.getBundle(...)` (UTF-8 nativo desde o Java 9).
5. **Ícones raster 16×16 `.gif`**: substituídos por ícones vetoriais Java2D (`VectorIcons`) compatíveis com telas HiDPI.
6. **Dependência forte de `Date` / `Calendar` / `SimpleDateFormat`**: núcleo interno migrado para `java.time` (`LocalDate`, `LocalTime`, `LocalDateTime`, `DateTimeFormatter` com `ResolverStyle.STRICT`), preservando adaptadores públicos para `Date` e `Calendar`.

## 3. Quadro Comparativo: Original 1.4 vs JCalendar Modern 2.0

| Aspecto | JCalendar 1.4 (Original) | JCalendar Modern 2.0 |
|---|---|---|
| Compilação | Ant (`source="1.4"`) | Maven Multi-módulo (`maven.compiler.release=21`) |
| API Temporal | `java.util.Date` / `Calendar` | `java.time` + camada de compatibilidade `JavaTimeConverters` |
| Novos Componentes | — | `JDateTimePicker`, `JTimePicker`, `JDateRangePicker`, `DateRange` |
| Feriados e Eventos | Apenas `IDateEvaluator` manual | `IDateEvaluator` preservado + `HolidayProvider.brazilNational()` + `CalendarEvent` |
| Temas / Visual | Metal / JGoodies Plastic3D | Tema Claro/Escuro, `JCalendarThemeConfig`, `VectorIcons`, `FlatLafBridge` opcional |
| Testes | JUnit 3 + JUnit 4.6 | JUnit 5 (`junit-jupiter 5.11.4`) + Maven Surefire |
| Localização | 110+ arquivos com `Data Inexistente` em `pt_BR` | `ResourceBundle` UTF-8 (`pt-BR`, `pt-PT`, `en`, `es`, `de`, `fr`) com troca em runtime |

## 4. Nota sobre Execução no Ambiente Atual
O container de pré-visualização web deste ambiente possui apenas Node.js 22 (sem JDK 21 / Maven instalados). Portanto:
- Os artefatos Java 21, `pom.xml`, testes JUnit 5 e documentação foram gerados integralmente em `jcalendar-modern/` e empacotados em `jcalendar-modern.zip`.
- Para compilar os JARs e executar os testes JUnit 5 localmente em sua estação Java 21:
  ```bash
  cd jcalendar-modern
  mvn clean test package javadoc:javadoc
  ```
