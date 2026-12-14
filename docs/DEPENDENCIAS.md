# Lista de Dependências — JCalendar Modern 2.0

## Dependências de Produção (Núcleo)
- **JDK 21** (`java.desktop`, `java.sql` apenas nos exemplos JDBC do demo): **zero dependências externas obrigatórias** nos módulos `jcalendar-core`, `jcalendar-locales`, `jcalendar-swing` e `jcalendar-datetime`.

## Dependências Opcionais
- `com.formdev:flatlaf:3.5.4` (`<optional>true</optional>` em `jcalendar-themes` e `jcalendar-demo`) — integração visual opcional via reflexão segura em `FlatLafBridge`.

## Dependências de Teste (`scope=test`)
- `org.junit:junit-bom:5.11.4` / `org.junit.jupiter:junit-jupiter` em `jcalendar-tests`.

## Dependências Legadas Removidas
- `jgoodies-looks-2.4.1.jar` (substituído por Swing nativo + FlatLaf opcional)
- `jgoodies-common-1.2.0.jar` (removido)
- `junit-4.6.jar` e JUnit 3 (`test-junit3/`) (substituídos por JUnit 5)
- `com.sun.jersey.*` / `javax.ws.rs.*` / `org.json.simple.*` de `JCalendar-Locale-Util` (removidos por estarem obsoletos e acoplados a serviço externo com chave hardcoded)
