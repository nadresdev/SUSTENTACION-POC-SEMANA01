# Requisitos del laboratorio — SQL Injection (JDBC + H2)

> Documento de respaldo para la sustentación. Reconstruye los **requisitos funcionales y no funcionales** que dan origen al diseño del laboratorio y, en particular, explica por qué de ellos **se derivan ciertas violaciones a los principios SOLID**. Algunas de esas violaciones son defectos reales; otras son concesiones deliberadas en favor de la claridad pedagógica. El documento distingue unas de otras.

## 1. Contexto y alcance

Pieza educativa, ligera y autocontenida, para **ilustrar una mala práctica de SQL Injection y su corrección** en un entorno local de laboratorio, sin datos reales. Se ejecuta e importa en Spring Tool Suite (STS) como proyecto Maven, usando Java, JDBC puro y una base de datos H2 en memoria. No es software de producción.

## 2. Requisitos funcionales (RF)

| ID | Requisito | Descripción |
|----|-----------|-------------|
| RF-01 | Inicializar la base en memoria | Al arrancar, crear el esquema y cargar datos **ficticios** desde `init.sql` sobre una BD H2 en memoria. |
| RF-02 | Buscar usuario por `username` | Ofrecer una operación de consulta de usuarios a partir de un nombre introducido por el usuario. |
| RF-03 | Implementación **vulnerable** | Construir la consulta concatenando directamente la entrada (`java.sql.Statement`) y **mostrar en pantalla el SQL exacto que se ejecuta**. |
| RF-04 | Implementación **segura** | Resolver la misma consulta con `java.sql.PreparedStatement` y parámetros enlazados (`?`). |
| RF-05 | Demostración visual en navegador | Exponer un **formulario** en `http://localhost:8080` donde se escribe la entrada a probar. |
| RF-06 | Comparación lado a lado | Para cada entrada, mostrar en la misma página el SQL resultante y las filas devueltas por **ambas** implementaciones, y el conteo final. |
| RF-07 | Entrada exclusivamente desde el formulario | La única fuente de entrada es lo que el usuario teclea; **no debe haber entradas de prueba incrustadas en la lógica** del programa. |
| RF-08 | Atajos de payloads en la interfaz | Ofrecer textos de ejemplo (`bob`, `x' OR '1'='1`, `bob'--`) como atajos de UI que copian al campo, sin formar parte de la lógica de ejecución. |
| RF-09 | Pruebas automatizadas | Verificar con JUnit 5 el comportamiento ante entrada normal y ante un intento de alterar la condición lógica, demostrando que la versión segura bloquea el efecto. |

## 3. Requisitos no funcionales (RNF)

| ID | Requisito | Descripción |
|----|-----------|-------------|
| RNF-01 | Sin frameworks pesados | Prohibido Spring Boot, JPA o Hibernate. Solo **JDBC puro**, para que la frontera comando/dato quede visible y sin capas que la oculten. |
| RNF-02 | Importable en STS | Proyecto Maven estándar, que compile e importe sin pasos manuales adicionales. |
| RNF-03 | Solo laboratorio local | El servidor escucha en loopback (`127.0.0.1`); datos ficticios; nada se expone a la red ni a terceros. |
| RNF-04 | Dependencias mínimas | Únicamente H2 y JUnit. El servidor web se construye con el `HttpServer` del propio JDK, sin añadir librerías. |
| RNF-05 | Claridad pedagógica prioritaria | El código debe leerse como material de enseñanza: las dos implementaciones son **explícitas, separadas y de nombres opuestos** (`Vulnerable` vs `Safe`). La legibilidad del contraste prima sobre la elegancia arquitectónica. |
| RNF-06 | Arranque simple | Un único punto de entrada ejecutable; sin configuración externa ni servidor de aplicaciones. |
| RNF-07 | La propia demo debe ser segura | Mostrar la entrada del usuario **escapada como HTML**, para enseñar SQL Injection sin introducir de paso un XSS. |

## 4. Trazabilidad: cómo estos requisitos originan las violaciones SOLID

| Requisito(s) de origen | Decisión de diseño que inducen | Principio afectado | ¿Defecto o concesión? |
|------------------------|--------------------------------|--------------------|-----------------------|
| RF-05 + RF-06 + RNF-04 + RNF-06 | Concentrar en una sola clase (`DemoWeb`) el servidor HTTP, el parseo de parámetros, la orquestación de los repositorios y la generación del HTML. | **SRP** (Responsabilidad Única): la clase tiene varias razones de cambio (transporte, presentación, orquestación). | **Defecto real.** En producción se separaría la presentación de la gestión de la petición. |
| RF-03 + RF-06 | La vista vuelve a construir la cadena SQL vulnerable para poder mostrarla, duplicando la concatenación que ya vive en `VulnerableRepository`. | SRP + DRY: riesgo de que el SQL mostrado y el ejecutado se desincronicen. | **Defecto real**, consecuencia del anterior. |
| RNF-01 + RNF-04 + RNF-05 | No introducir ninguna abstracción (interfaz) común; la demo depende directamente de las dos clases concretas. | **DIP** (Inversión de Dependencias): el módulo de alto nivel depende de detalles, no de una abstracción. | **Mixto.** Mínimas dependencias y claridad lo justifican en el lab; en real se extraería una interfaz `UsuarioRepository`. |
| RF-02 + RF-03 + RF-04 | Dos implementaciones con idéntico contrato (`findByUsername`) pero sin un tipo común que las haga intercambiables. | **OCP / LSP**: para añadir una variante hay que modificar la demo; la sustituibilidad existe de hecho pero no está expresada. | **Mixto.** La separación explícita es intencional (pedagogía); la ausencia de interfaz es mejorable. |
| RNF-05 + RF-07 | Mantener las implementaciones duplicadas en lugar de factorizar su parte común (apertura de recursos, mapeo de `ResultSet` a `Usuario`). | SRP/DRY a menor escala. | **Concesión deliberada:** factorizar escondería el único punto donde difieren (`Statement` vs `PreparedStatement`), que es justo lo que se quiere enseñar. |

## 5. Lectura recomendada para la sustentación

El laboratorio **cumple sus requisitos funcionales** (demuestra la inyección y su corrección de forma visual) y los no funcionales de ligereza y claridad. A cambio, el RNF-05 ("claridad pedagógica prioritaria") entra en tensión con SOLID y es el origen consciente de la mayoría de las observaciones: la violación de **SRP en `DemoWeb`** es el defecto que sí conviene corregir en un proyecto real, mientras que la ausencia de una interfaz común (**DIP/OCP/LSP**) es una mejora recomendable pero sacrificada a propósito para que el contraste entre lo vulnerable y lo seguro quede lo más explícito posible.

### Mejora propuesta (fuera del alcance del lab)
Extraer `interface UsuarioRepository { List<Usuario> findByUsername(String) }`, implementada por ambos repositorios, y separar de `DemoWeb` una capa de presentación que reciba ya los resultados calculados. Esto satisface SRP y DIP sin perder el valor didáctico, y permitiría mostrar un "antes y después".
