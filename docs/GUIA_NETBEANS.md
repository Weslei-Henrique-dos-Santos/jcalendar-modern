# Guia de Uso no Apache NetBeans (21+ / Java 21)

O **JCalendar Modern 2.0** oferece suporte completo ao **Apache NetBeans** em dois formatos, além de integração nativa com a **Paleta Swing/AWT (Matisse GUI Builder)**.

---

## Opção 1 — Projeto Maven Multi-Módulo (Recomendado para Java 21)

1. Extraia `jcalendar-modern.zip`.
2. No Apache NetBeans, acesse **File → Open Project...** e selecione a pasta `jcalendar-modern/`.
3. Marque **Open Required Projects** para carregar os 7 módulos (`jcalendar-core`, `jcalendar-locales`, `jcalendar-themes`, `jcalendar-swing`, `jcalendar-datetime`, `jcalendar-demo`, `jcalendar-tests`).
4. Clique com o botão direito no projeto pai **JCalendar Modern** → **Clean and Build**.
5. Selecione o módulo **JCalendar Modern - Demo Application** (`jcalendar-demo`) e pressione **F6 (Run)** — o arquivo `jcalendar-demo/nbactions.xml` já está configurado para abrir a galeria `JCalendarModernDemo`.

---

## Opção 2 — Projeto Clássico NetBeans Ant (`Java with Ant`)

Para equipes que preferem o formato tradicional do NetBeans (`nbproject/` + `build.xml`):

1. No Apache NetBeans, acesse **File → Open Project...** e selecione `jcalendar-modern/netbeans-ant-project/`.
2. O NetBeans reconhecerá automaticamente `nbproject/project.xml`, `nbproject/project.properties` (JDK 21, UTF-8) e `manifest.mf`, gerando `nbproject/build-impl.xml` na primeira abertura.
3. Pressione **Shift+F11 (Clean and Build)** para gerar `dist/JCalendarModern.jar` (já com entradas `Java-Bean: True`) ou **F6 (Run)** para executar o demo.

---

## Instalar os Componentes na Paleta Visual (Matisse Drag & Drop)

Todos os componentes possuem classes `BeanInfo` com ícones vetoriais e marcação `Java-Bean: True` no `MANIFEST.MF`:

- `JCalendar` (`JCalendarBeanInfo`)
- `JDateChooser` (`JDateChooserBeanInfo`)
- `JDateTimePicker` (`JDateTimePickerBeanInfo`)
- `JTimePicker` (`JTimePickerBeanInfo`)
- `JDateRangePicker` (`JDateRangePickerBeanInfo`)
- `JDayChooser`, `JMonthChooser`, `JYearChooser`, `JSpinField`, `JLocaleChooser`

### Passo a passo no NetBeans:
1. Compile o projeto (**Clean and Build**) para gerar os JARs (`jcalendar-swing/target/jcalendar-swing-2.0.0.jar` e `jcalendar-datetime/target/jcalendar-datetime-2.0.0.jar`, ou `netbeans-ant-project/dist/JCalendarModern.jar`).
2. Acesse **Tools → Palette → Swing/AWT Components**.
3. Clique em **New Category...** e crie a categoria **JCalendar Modern**.
4. Clique em **Add from JAR...**, selecione o JAR gerado e marque todos os componentes desejados.
5. Abra o formulário pronto `ShofetNetBeansForm.java` (em `jcalendar-demo`) na aba **Design** para visualizar e arrastar componentes diretamente no Matisse!
