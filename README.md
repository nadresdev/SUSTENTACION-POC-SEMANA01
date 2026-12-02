# sqli-lab — SQL Injection: Statement vs PreparedStatement (JDBC + H2)

Laboratorio educativo local. Base H2 **en memoria** con datos ficticios; no usar con datos reales.

## Importar en Spring Tool Suite
1. File → Import → Maven → Existing Maven Projects → seleccionar la carpeta `sqli-lab`.
2. Ejecutar demo: clic derecho en `Main.java` → Run As → Java Application.
3. Ejecutar tests: clic derecho en el proyecto → Run As → JUnit Test (o `mvn test`).

Consola: `mvn compile exec:java` y `mvn test`.

## Checklist de code review
1. **Buscar concatenación en SQL**: `createStatement()`, `executeQuery(... + ...)`, `String.format`/`StringBuilder` con `SELECT|INSERT|UPDATE|DELETE`, y `"... '" + var + "'"`. Todo valor externo debe ir como `?` en `PreparedStatement` (o `:param` en JdbcTemplate/JPA).
2. **Identificadores dinámicos con lista blanca**: nombres de tabla/columna u `ORDER BY` no se pueden parametrizar; deben mapearse contra un conjunto cerrado de valores permitidos (enum/`Map`), nunca copiarse de la entrada.
3. **Automatizar la detección en Maven/CI**: SpotBugs + Find Security Bugs (`SQL_INJECTION_JDBC`), SonarQube (regla S3649) o Semgrep, configurados para romper el build ante hallazgos nuevos.
4. **Defensa en profundidad y pruebas**: usuario de BD con mínimo privilegio, sin registrar SQL con datos de usuario en logs, y tests de regresión con entradas que contengan `'`, `--` y `OR '1'='1` para cada repositorio.

## Video de la POC
Demostración del proyecto compilado y funcionando (requisitos funcionales y no funcionales):
[`docs/video/POC-RF-RFN-SQL-INYECCION.mp4`](docs/video/POC-RF-RFN-SQL-INYECCION.mp4)
