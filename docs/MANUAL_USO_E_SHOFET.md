# Manual de Utilização e Integração com o Shofet (Swing + Java 21 + SQLite/JDBC)

## 1. Dependência Maven (com BOM opcional)
Após executar `mvn clean install` em `jcalendar-modern/`, adicione ao `pom.xml` do **Shofet**:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.toedter.calendar</groupId>
            <artifactId>jcalendar-bom</artifactId>
            <version>2.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>com.toedter.calendar</groupId>
        <artifactId>jcalendar-datetime</artifactId>
    </dependency>
</dependencies>
```

## 2. Exemplos de Uso no Shofet
```java
Locale ptBr = Locale.forLanguageTag("pt-BR");

// 1. Cadastro de Processos / Distribuição (com feriados nacionais + estaduais)
JDateChooser dataDistribuicao = new JDateChooser(LocalDate.now());
dataDistribuicao.setLocale(ptBr);
dataDistribuicao.setHolidayProvider(HolidayProvider.brazilWithState("SP"));

// 2. Agendamento de Audiências
JDateTimePicker dataAudiencia = new JDateTimePicker(LocalDateTime.now().plusDays(7));
dataAudiencia.setLocale(ptBr);
dataAudiencia.setMinuteStep(15);
dataAudiencia.setSecondsVisible(false);

// 3. Filtro de Relatórios e Prazos Processuais (CPC Art. 219 & Art. 220)
JDateRangePicker filtroPrazos = new JDateRangePicker();
filtroPrazos.applyPreset(DateRange.QuickPreset.THIS_MONTH, LocalDate.now());
long diasUteis = filtroPrazos.getDateRange().businessDays(HolidayProvider.brazilWithState("SP"));

var prazo = ShofetIntegrationExamples.calculateCpcDeadline(
        dataDistribuicao.getLocalDate(), 15, "SP", true);
```

## 3. Persistência JDBC e SQLite
No SQLite, recomenda-se gravar datas e horários em formato ISO-8601 (`TEXT`) para ordenação lexicográfica e filtros `BETWEEN` confiáveis:

```java
try (PreparedStatement ps = conn.prepareStatement(
        "INSERT INTO audiencias (processo_cnj, data_distribuicao, data_hora_audiencia) VALUES (?, ?, ?)")) {
    ps.setString(1, "0001234-56.2026.8.26.0100");
    ShofetIntegrationExamples.bindLocalDateForSqlite(ps, 2, dataDistribuicao.getLocalDate());
    ShofetIntegrationExamples.bindLocalDateTimeForSqlite(ps, 3, dataAudiencia.getDateTime());
    ps.executeUpdate();
}
```
