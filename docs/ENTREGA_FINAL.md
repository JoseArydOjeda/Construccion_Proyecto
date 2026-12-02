# Entrega final — Sistema de Gestión de Turnos Universitarios (SGT)

**Proyecto:** `Construccion_Proyecto` · **Equipo:** 8 · **Repositorio:** <https://github.com/JoseArydOjeda/Construccion_Proyecto>
**Stack:** Java 17 + Maven + JavaFX 21 · **Fecha de esta revisión:** 1 de diciembre de 2026
**Alcance de esta entrega:** documentación de cierre y corrección del lanzador en `pom.xml`. No se modificó el código fuente de la aplicación ni el historial de Git.

> Esta entrega documenta el estado real del repositorio, incluyendo las desviaciones frente a la ERS. Se aplicó únicamente el cambio de lanzador descrito en el anexo B; el resto de las correcciones recomendadas **no se aplicaron** por decisión de alcance.

---

## 1. Resumen ejecutivo

| Aspecto | Estado |
|---|---|
| Código fuente | 17 archivos Java de producción + 6 archivos de prueba |
| Interfaz | JavaFX con vista `turnos-vista.fxml` y `TurnosController` |
| Persistencia | CSV local en `SGTU-construccion/data/` |
| Pruebas automatizadas | **67 pruebas, 0 fallos, 0 errores, 0 omitidas** (`BUILD SUCCESS`) |
| Mayor fortaleza | Separación MVC, dominio validado, suite de pruebas amplia y Javadoc consistente |
| Mayor limitación | Desviación funcional en RF-02 (autoasignación al registrar) y persistencia activa no atómica (RD-02/RD-03) |
| Desviación funcional principal | `registrarTurno()` autoasigna turnos, comportamiento contrario a RF-02 |

---

## 2. Producto ejecutable

### 2.1. Estructura del repositorio

```text
Construccion_Proyecto/
├── README.md
├── CONTRIBUTING.md
├── AGENTS.md
├── docs/
│   ├── SETUP.md
│   ├── requisitos_del_sistema.md
│   └── ENTREGA_FINAL.md          ← este documento
├── .github/workflows/java-ci.yml
└── SGTU-construccion/
    ├── pom.xml
    ├── mvnw · mvnw.cmd · .mvn/wrapper/
    ├── data/                     ← datos locales generados en ejecución
    └── src/
        ├── main/java/sgt/proyecto/sgtuconstruccion/
        │   ├── Launcher.java
        │   ├── TurnoApplication.java
        │   ├── HelloApplication.java        (demo, código no funcional)
        │   ├── HelloController.java         (demo)
        │   ├── controlador/TurnosController.java
        │   ├── modelo/  (Turno, Ventanilla, EstadoTurno, ErrorRegistrado)
        │   ├── persistencia/ (TurnoRepositorio, ArchivoTurnoRepositorio, PersistenciaException)
        │   └── servicios/ (ServicioTurnos, ServicioVentanillas, ServicioCancelacion, ServicioErrores)
        ├── main/resources/sgt/proyecto/sgtuconstruccion/
        │   ├── turnos-vista.fxml
        │   └── hello-view.fxml              (demo)
        └── test/java/sgt/proyecto/sgtuconstruccion/
            ├── modelo/TurnoTest.java
            ├── persistencia/ArchivoTurnoRepositorioTest.java
            └── servicios/ (ServicioTurnosTest, ServicioVentanillasTest,
                            ServicioCancelacionTest, ServicioErroresTest)
```

### 2.2. Requisitos y reproducción

- **JDK 17** (Temurin recomendado).
- **Maven 3.8+** o el wrapper incluido (`mvnw`).
- Sistema operativo con entorno gráfico para JavaFX (Linux, macOS o Windows).
- No requiere base de datos, cuentas ni conectividad externa.

```bash
git clone https://github.com/JoseArydOjeda/Construccion_Proyecto.git
cd Construccion_Proyecto/SGTU-construccion
./mvnw -B clean test        # Linux/macOS
.\mvnw.cmd -B clean test    # Windows
```

### 2.3. Ejecución de la interfaz

**Ejecución por CLI (recomendada):**

```bash
cd Construccion_Proyecto/SGTU-construccion
./mvnw clean javafx:run
```

Abre la ventana **“Control de turnos”** con las ventanillas V01–V03, la fila FIFO, el historial y las acciones. Verificado el 2026-12-01 con JDK 17: la ventana reporta la clase `sgt.proyecto.sgtuconstruccion.TurnoApplication` (evidencia en [`docs/evidencias/arranque-javafx-2026-12-01.txt`](evidencias/arranque-javafx-2026-12-01.txt)).

**Alternativa por IDE:** ejecutar la clase `sgt.proyecto.sgtuconstruccion.TurnoApplication` o `sgt.proyecto.sgtuconstruccion.Launcher`, que lanza la misma aplicación.

### 2.4. Persistencia local

`ServicioTurnos` crea el directorio `data/` relativo al directorio de trabajo y escribe tres archivos CSV:

| Archivo | Contenido |
|---|---|
| `data/turnos_pendientes.csv` | Turnos *En espera* y *En atención* |
| `data/turnos_terminados.csv` | Turnos *Atendido* |
| `data/turnos_cancelados.csv` | Turnos *Cancelado* |

Formato (UTF-8, con encabezado):

```csv
id,secuencia,fechaHoraRegistro,estado,ventanilla
T1,1,2026-12-01T17:53:36.860295114,ATENDIDO,V01
```

Los archivos se crean en la primera operación que guarda datos. En un clon limpio, `data/` no existe hasta que se ejecuta la aplicación. La carpeta `SGTU-construccion/data/` no está ignorada por Git y actualmente contiene datos de ejecuciones manuales; véase el hallazgo C-12.

### 2.5. Archivos necesarios para reproducir la ejecución

1. `SGTU-construccion/pom.xml` (dependencias JavaFX 21 y JUnit 5).
2. `SGTU-construccion/mvnw`, `mvnw.cmd` y `.mvn/wrapper/` (Maven Wrapper 3.8.5).
3. `SGTU-construccion/src/main/java/` completo (incluye `module-info.java`).
4. `SGTU-construccion/src/main/resources/sgt/proyecto/sgtuconstruccion/turnos-vista.fxml`.
5. `SGTU-construccion/src/test/java/` para reproducir las pruebas.
6. JDK 17 y permisos de escritura sobre `SGTU-construccion/data/`.

---

## 3. Matriz de cumplimiento

Leyenda: **Cumple** = implementado y con evidencia; **Parcial** = implementado con limitaciones o evidencia incompleta; **No cumple** = comportamiento contrario al requisito; **No verificado** = no existe evidencia.

### 3.1. Requisitos funcionales (RF)

| ID | Requisito (resumen) | Componente | Evidencia | Estado |
|---|---|---|---|---|
| RF-01 | Consultar ventanillas V01–V03 y su turno | `ServicioVentanillas.consultarVentanillas()`, etiquetas de `TurnosController.actualizarUI()` | `ServicioVentanillasTest.iniciaConTresVentanillasLibres`, `asignarOcupaLaVentanillaConElTurno`; guion M-01/M-03 | Cumple |
| RF-02 | Registrar turno único, *En espera*, sin ventanilla, al final de la cola | `ServicioTurnos.registrarTurno()` | `ServicioTurnosTest.registrarTurnoAsignaAutomaticamente` evidencia el comportamiento contrario; guion M-02 | **No cumple** |
| RF-03 | Consultar fila FIFO por secuencia | `ServicioTurnos.consultarCola()` | `laColaRespetaElOrdenDeLlegada`, `elHistorialEstaOrdenadoPorSecuencia`; guion M-02 | Cumple |
| RF-04 | Asignar el turno en espera de menor secuencia a una ventanilla libre | `ServicioTurnos.asignarTurno(String)` | `alLiberarVentanillaSeAsignaElTurnoMasAntiguo`, `asignarSinTurnosEnEsperaDevuelveNulo`; guion M-03 | Cumple con observación¹ |
| RF-05 | Rechazar asignación con ventanilla ocupada o fila vacía sin cambiar estado | `ServicioVentanillas.validarDisponible()`, `asignarTurno()` | `asignarVentanillaOcupadaLanzaIllegalState`, `asignarSinTurnosEnEsperaDevuelveNulo`, `asignarVentanillaInexistenteLanzaIllegalArgument` | Cumple |
| RF-06 | Finalizar atención, pasar a *Atendido* y liberar ventanilla | `ServicioTurnos.finalizarAtencion(String)` | `finalizarAtencionMueveATerminadosYLiberaLaVentanilla`; guion M-06 | Cumple |
| RF-07 | Rechazar finalización en ventanilla libre sin cambios | `ServicioTurnos.finalizarAtencion(String)` | `finalizarAtencionSinAtencionDevuelveNulo`, `finalizarTurnoNuloNoHaceNada`; guion M-07 | Cumple |
| RF-08 | Cancelar solo turnos *En espera*, conservando historial | `ServicioTurnos.cancelarTurno()` / `cancelarTurnoPorId()` | `cancelarTurnoEnEspera`, `elHistorialEstaOrdenadoPorSecuencia`; guion M-08 | Cumple |
| RF-09 | Rechazar cancelación de ID inexistente o turno no pendiente | `cancelarTurnoPorId()` / `cancelarTurno()` | `cancelarTurnoEnAtencionLanzaIllegalArgument`, `cancelarTurnoInexistenteDevuelveFalso`, `cancelarTurnoNuloLanzaIllegalArgument`; guion M-09 | Cumple con evidencia parcial² |
| RF-10 | Consultar historial con ID, fecha, estado y ventanilla | `ServicioTurnos.consultarHistorial()`, tabla de historial | `elHistorialEstaOrdenadoPorSecuencia`, `ArchivoTurnoRepositorioTest.guardarYCargarConservaTodosLosDatos`; guion M-11 | Cumple con evidencia parcial³ |
| RF-11 | Persistir y recuperar turnos, estados, secuencias y ventanillas | `ServicioTurnos.cargarArchivos()` / `guardarArchivos()` | `laPersistenciaRestauraEstadoYContadores`, `alRecargarSeReiniciaElTemporizadorDeLasAtenciones`; guion M-10 | **Parcial** |
| RF-12 | Confirmar éxitos e informar rechazos; no reportar éxito si falla la persistencia | `TurnosController` (mensajes), excepciones de `ServicioTurnos` | Mensajes del controlador; no hay prueba de fallo de escritura en el servicio | **Parcial** |

¹ La asignación manual funciona, pero la autoasignación de `registrarTurno()` vacía la cola y hace que el botón “Solicitar Atención” casi nunca tenga turnos pendientes.
² El código rechaza turnos *Atendido* y *Cancelado* porque ya no están en la cola, pero no hay una prueba explícita para esos dos estados.
³ La prueba de historial cubre *En atención*, *Atendido* y *Cancelado*; los cuatro estados simultáneos se cubren a nivel de persistencia, no en la consulta de historial del servicio.

### 3.2. Reglas de negocio (RN)

| ID | Regla | Componente / evidencia | Estado |
|---|---|---|---|
| RN-01 | Una sola cola FIFO, sin prioridades | `consultarCola()` ordena por secuencia; no existe campo de prioridad | Cumple |
| RN-02 | Orden por secuencia creciente, no por ID | `Comparator.comparingLong(Turno::getSecuencia)`; `laColaRespetaElOrdenDeLlegada` | Cumple |
| RN-03 | Solo V01, V02 y V03 predefinidas | `ServicioVentanillas` crea tres; `Turno.VENTANILLA_VALIDA`; `aceptaVentanillasValidas` | Cumple |
| RN-04 | Un solo turno *En atención* por ventanilla | `ServicioVentanillas.asignar()` valida disponibilidad; `ArchivoTurnoRepositorio.validarConsistencia()`; `rechazaDosTurnosEnAtencionEnLaMismaVentanilla` | Cumple |
| RN-05 | Un turno no puede estar en dos ventanillas | `Turno` tiene un único campo `ventanilla`; la cola reemplaza el objeto al asignar | Cumple por diseño; sin prueba directa |
| RN-06 | Asignar implica iniciar atención | `asignarTurno()` cambia a `EN_ATENCION` en la misma operación | Cumple |
| RN-07 | Solo *En espera* puede cancelarse | `cancelarTurno()` exige `EN_ESPERA`; `cancelarTurnoEnAtencionLanzaIllegalArgument` | Cumple |
| RN-08 | Solo *En atención* puede finalizarse | `finalizarTurno()` busca `EN_ATENCION`; `finalizarAtencionSinAtencionDevuelveNulo` | Cumple con prueba indirecta |
| RN-09 | *Atendido* y *Cancelado* no vuelven ni se eliminan | Listas `terminados` y `cancelados`; `consultarHistorial()`; `laPersistenciaRestauraEstadoYContadores` | Cumple |
| RN-10 | Sin pendientes, la asignación no altera datos | `asignarTurno()` retorna `null` tras validar la ventanilla; `asignarSinTurnosEnEsperaDevuelveNulo` | Cumple |

### 3.3. Interfaces y datos (RI / RD)

| ID | Requisito | Componente | Evidencia | Estado |
|---|---|---|---|---|
| RI-01 | Controles para registrar, consultar, asignar, finalizar, cancelar e historial | `turnos-vista.fxml` + `TurnosController` | Revisión de FXML (botones, tablas, radio buttons); `./mvnw clean javafx:run` abre el SGT | Cumple |
| RI-02 | Actualización consistente tras cada operación | `ServicioTurnos.notificarCambio()` + `Platform.runLater` | Código; guion M-02 a M-11 | Cumple por inspección |
| RI-03 | Etiquetas en español y acciones diferenciadas | FXML: “Registrar Turno”, “Solicitar Atención”, “Finalizar Atención”, “Cancelar Turno” | Revisión de FXML | Cumple |
| RD-01 | Almacenamiento local sin cuentas ni red | Archivos CSV en `data/` | Código; no hay llamadas de red | Cumple |
| RD-02 | Integridad: sin éxito ni almacenamiento parcial ante fallo | `guardarArchivos()` escribe tres archivos por separado; `ArchivoTurnoRepositorio` atómico no se usa | `ServicioTurnos.java:630-653`; `ArchivoTurnoRepositorioTest.fallaDeEscrituraLanzaErrorYConservaElOriginal` (solo repositorio) | **No cumple** en la ruta activa |
| RD-03 | Validar datos persistidos y no sobrescribir si son inválidos | `ServicioTurnos.leerArchivo()` ignora cualquier excepción y devuelve lista vacía | `ServicioTurnos.java:142-173`; `ArchivoTurnoRepositorio` sí valida, pero no se inyecta | **No cumple** en la ruta activa |

### 3.4. Requisitos no funcionales (RNF)

| ID | Requisito | Evidencia | Estado |
|---|---|---|---|
| RNF-U01 | Operar sin comandos internos ni edición de archivos | Interfaz con botones; `./mvnw clean javafx:run` abre el SGT | Cumple |
| RNF-U02 | Mensajes que expliquen la causa e indiquen el ID | `TurnosController` concatena el mensaje de la excepción; guion M-04/M-05/M-07/M-09 | Cumple |
| RNF-U03 | Distinguir estados por texto, no solo color | Tablas muestran `EstadoTurno` y etiquetas “Estado: LIBRE/OCUPADA” | Cumple |
| RNF-U04 | Confirmación explícita antes de cancelar | `Alert.AlertType.CONFIRMATION` en `cancelarTurno()`; guion M-08 | Cumple por inspección |
| RNF-S01 | Reglas de estado y asignación en el dominio | Pruebas de `ServicioTurnos`, `ServicioVentanillas`, `Turno` | Cumple |
| RNF-S02 | Sin secretos embebidos | Búsqueda de `password`, `token`, `api_key`, `secret`, claves privadas: sin hallazgos en código | Cumple |
| RNF-S03 | Alcance local, sin exponer datos a Internet | CSV local; sin clientes HTTP | Cumple |
| RNF-S04 | Validación segura de entradas | `Turno` valida ID, secuencia, fecha, estado y ventanilla; diálogo de cancelación valida ID vacío | Cumple |
| RNF-M01 | Separación de responsabilidades / MVC desacoplado | Paquetes `modelo`, `servicios`, `controlador`, `persistencia` | Parcial (el servicio mezcla dominio y E/S) |
| RNF-M02 | Estándar claro y sin duplicación injustificada | Javadoc y nombres consistentes; lógica de persistencia duplicada | Parcial |
| RNF-M03 | Pruebas automatizadas para FIFO, estados, asignaciones y rechazos | 67 pruebas; `./mvnw -B clean test` | Cumple |
| RNF-M04 | Instrucciones para preparar, ejecutar y probar | `README.md` y `docs/SETUP.md`; el README previo tenía comandos incorrectos | Parcial (mejorado en esta entrega) |
| RNF-R01 | Recuperación íntegra tras cierre normal | `laPersistenciaRestauraEstadoYContadores` | Cumple en el caso feliz |
| RNF-R02 | Operaciones inválidas dejan datos y fila intactos | Pruebas de rechazo; no se cubre el fallo de persistencia | Parcial |
| RNF-P01 | Hasta 200 turnos, respuesta ≤ 2 s | No existe prueba de carga ni medición | No verificado |

### 3.5. Incumplimientos y limitaciones conocidas

| ID | Requisito | Descripción | Impacto |
|---|---|---|---|
| NC-01 | RF-02 | `registrarTurno()` llama a `intentarAutoAsignacion()`: si hay ventanilla libre, el turno nace *En atención* y con ventanilla, no *En espera*. La prueba `registrarTurnoAsignaAutomaticamente` fija ese comportamiento. | Alto: contradice el flujo de la ERS y la semántica de “Registrar turno”. |
| NC-02 | RD-02 / RD-03 | La ruta activa escribe tres CSV sin atomicidad global y `leerArchivo()` silencia errores de lectura. `ArchivoTurnoRepositorio` (atómico y validado) no se usa. | Alto: ante un fallo puede quedar almacenamiento parcial; ante un archivo inválido se arranca vacío y se puede sobrescribir. |
| NC-03 | RF-12 | Si falla `guardarArchivos()` después de mutar las listas en memoria, la UI muestra error pero el estado en memoria ya cambió (`asignarTurno`, `cancelarTurno`). | Alto: retroalimentación contradictoria y pérdida de integridad. |
| NC-04 | RI-01 / RNF-U01 | **Resuelto el 2026-12-01.** `pom.xml:67-68` ahora declara `TurnoApplication`; `./mvnw clean javafx:run` abre la ventana “Control de turnos” (evidencia en `docs/evidencias/arranque-javafx-2026-12-01.txt`). | Sin impacto: corregido y verificado. |
| NC-05 | RF-09 / RF-10 | Faltan pruebas explícitas de cancelación de turnos *Atendido* y *Cancelado*, y de historial con los cuatro estados simultáneos. | Medio: evidencia incompleta, aunque el código los maneja. |
| NC-06 | RNF-P01 | No hay prueba de 200 turnos ni medición de tiempo. | Medio: requisito no verificado. |
| NC-07 | RF-04 / RN-04 | No hay prueba explícita de asignación múltiple (tres turnos distintos en V01/V02/V03, sin duplicados). | Medio: la evidencia es indirecta. |
| NC-08 | RF-06 | `finalizarAtencion(String)` devuelve el objeto previo con estado `EN_ATENCION`, no el turno `ATENDIDO`. | Bajo: la UI solo usa el ID, pero la API es engañosa. |
| NC-09 | RNF-M02 / M04 | Persistencia duplicada, `ServicioTurnos` de 654 líneas y README previo con comandos incorrectos. | Medio: mantenibilidad y reproducibilidad. |
| NC-10 | Proceso | `data/` no está ignorada; hay cambios sin commitear y dos commits locales no integrados a `origin/main`. | Medio: la entrega no es reproducible desde el remoto tal como está. |

> **Nota metodológica:** las pruebas pasan porque validan el comportamiento implementado, no necesariamente el comportamiento de la ERS. El caso más claro es `registrarTurnoAsignaAutomaticamente`, que **confirma** la desviación de RF-02.

---

## 4. Pruebas

### 4.1. Instrucciones

```bash
cd Construccion_Proyecto/SGTU-construccion

# Local (JDK 17)
./mvnw -B clean test

# Modo CI
mvn -B test
```

Criterio de éxito: `BUILD SUCCESS` y `Tests run: 67, Failures: 0, Errors: 0, Skipped: 0`.

### 4.2. Inventario de pruebas

| Clase | Pruebas | Qué cubre |
|---|---:|---|
| `TurnoTest` | 14 | Validación del modelo: ID, secuencia, fecha, estado, ventanilla, igualdad y `toString` |
| `ArchivoTurnoRepositorioTest` | 13 | Persistencia atómica, validación, duplicados, archivo corrupto, fallo de escritura |
| `ServicioTurnosTest` | 20 | Registro, FIFO, asignación, finalización, cancelación, historial, persistencia y contenedores inmutables |
| `ServicioVentanillasTest` | 10 | Creación de V01–V03, asignación, disponibilidad, liberación e inmutabilidad |
| `ServicioCancelacionTest` | 4 | Delegación de cancelación y consulta de cancelados |
| `ServicioErroresTest` | 6 | Registro y consulta de errores |
| **Total** | **67** | |

### 4.3. Resultados de la ejecución

**Comando:** `JAVA_HOME=/usr/lib/jvm/jdk-17.0.16-oracle-x64 ./mvnw -B clean test`
**Entorno:** Linux 7.0.0-43-generic, JDK 17.0.16 (Oracle), Maven 3.8.5 (wrapper), 1 de diciembre de 2026, 18:42:30 -06:00.
**Evidencia cruda:** [`docs/evidencias/pruebas-jdk17-2026-12-01.txt`](evidencias/pruebas-jdk17-2026-12-01.txt).

| Clase | Ejecutadas | Fallos | Errores | Omitidas | Tiempo |
|---|---:|---:|---:|---:|---:|
| `ServicioCancelacionTest` | 4 | 0 | 0 | 0 | 0.141 s |
| `ServicioTurnosTest` | 20 | 0 | 0 | 0 | 0.141 s |
| `ServicioVentanillasTest` | 10 | 0 | 0 | 0 | 0.039 s |
| `ServicioErroresTest` | 6 | 0 | 0 | 0 | 0.013 s |
| `ArchivoTurnoRepositorioTest` | 13 | 0 | 0 | 0 | 0.053 s |
| `TurnoTest` | 14 | 0 | 0 | 0 | 0.020 s |
| **Total** | **67** | **0** | **0** | **0** | **BUILD SUCCESS (5.086 s)** |

### 4.4. Evidencia por tipo de caso

| Tipo | Caso | Prueba(s) | Resultado |
|---|---|---|---|
| Normal | Registro y asignación automática | `registrarTurnoAsignaAutomaticamente` | Pasa (fija la desviación NC-01) |
| Normal | FIFO tras liberar ventanilla | `alLiberarVentanillaSeAsignaElTurnoMasAntiguo` | Pasa |
| Normal | Finalizar atención y liberar ventanilla | `finalizarAtencionMueveATerminadosYLiberaLaVentanilla` | Pasa |
| Normal | Cancelar turno en espera y conservar historial | `cancelarTurnoEnEspera`, `elHistorialEstaOrdenadoPorSecuencia` | Pasa |
| Normal | Persistencia y recarga de estados | `laPersistenciaRestauraEstadoYContadores` | Pasa |
| Inválido | Asignar ventanilla ocupada | `asignarVentanillaOcupadaLanzaIllegalState` | Pasa |
| Inválido | Asignar sin turnos pendientes | `asignarSinTurnosEnEsperaDevuelveNulo` | Pasa |
| Inválido | Finalizar ventanilla libre | `finalizarAtencionSinAtencionDevuelveNulo` | Pasa |
| Inválido | Cancelar turno en atención / inexistente / nulo | `cancelarTurnoEnAtencionLanzaIllegalArgument`, `cancelarTurnoInexistenteDevuelveFalso`, `cancelarTurnoNuloLanzaIllegalArgument` | Pasa |
| Inválido | Modelo con ID, fecha, estado o ventanilla inválidos | `TurnoTest` (varias) | Pasa |
| Inválido | CSV corrupto, duplicados o fallo de escritura | `ArchivoTurnoRepositorioTest` (varias) | Pasa |
| Límite | Cuarto turno espera con las tres ventanillas ocupadas | `registrarCuartoTurnoQuedaEnEspera` | Pasa |
| Límite | Recarga con tres atenciones activas | `alRecargarSeReiniciaElTemporizadorDeLasAtenciones` | Pasa |
| Límite | Listas consultadas inmodificables | `lasListasConsultadasSonInmodificables` | Pasa |
| Límite | 200 turnos y respuesta ≤ 2 s | — | **No verificado (NC-06)** |
| Límite | Asignación múltiple explícita en tres ventanillas | — | **No verificado (NC-07)** |

### 4.5. Casos no cubiertos por la suite actual

1. Asignación de tres turnos distintos a V01, V02 y V03 en una misma prueba, verificando ausencia de duplicados.
2. Cancelación de turnos en estado *Atendido* y *Cancelado* (hoy solo se prueba *En atención* e inexistente).
3. Arranque con un CSV inválido en la ruta activa de `ServicioTurnos` (el repositorio sí lo prueba, pero el servicio lo silencia).
4. Fallo de escritura en `ServicioTurnos` y verificación de que memoria y disco quedan consistentes.
5. Medición de tiempo con 200 turnos (RNF-P01).
6. Pruebas de interfaz JavaFX (no hay TestFX ni pruebas de integración de UI).
7. Finalización automática temporizada (solo se prueba `finalizarSiCoincide` de forma síncrona).

### 4.6. Guion manual de verificación de la interfaz

Ejecutar `./mvnw clean javafx:run` o `TurnoApplication` desde el IDE. Registrar el resultado y adjuntar captura en `docs/evidencias/` (crear la carpeta si se usan imágenes).

| ID | Paso | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| M-01 | Abrir la aplicación | Ventana “Control de turnos” con V01–V03, fila, historial y acciones | |
| M-02 | Registrar 4 turnos | Los turnos aparecen con ID y secuencia crecientes; el 4.º queda en la fila si las ventanillas están ocupadas | |
| M-03 | Seleccionar V03 y “Solicitar Atención” con turnos pendientes | Se asigna el turno de menor secuencia a V03 | |
| M-04 | Intentar asignar a una ventanilla ocupada | Mensaje de error; no cambia el estado | |
| M-05 | Asignar sin turnos pendientes | Mensaje “No hay turnos en espera”; no cambia el estado | |
| M-06 | Finalizar la atención de una ventanilla ocupada | El turno pasa a *Atendido* y la ventanilla queda libre | |
| M-07 | Finalizar una ventanilla libre | Mensaje “no tiene atención activa”; sin cambios | |
| M-08 | Cancelar un turno pendiente | Solicita confirmación; tras aceptar, el turno pasa a *Cancelado* y sale de la fila | |
| M-09 | Cancelar ID inexistente o turno en atención | Mensaje de rechazo; sin cambios | |
| M-10 | Cerrar y reiniciar la aplicación | Se recuperan turnos, estados, secuencias y ventanillas ocupadas | |
| M-11 | Consultar el historial | Aparecen los cuatro estados con ID, fecha, estado y ventanilla | |
| M-12 | Provocar un error de persistencia (p. ej. quitar permisos de escritura sobre `data/`) | Mensaje de error; no debe reportarse éxito | |

### 4.7. Trazabilidad RF → prueba

| RF | Prueba principal | ¿Cubre el criterio de la ERS? |
|---|---|---|
| RF-01 | `ServicioVentanillasTest.iniciaConTresVentanillasLibres` | Sí |
| RF-02 | `ServicioTurnosTest.registrarTurnoAsignaAutomaticamente` | **No**: evidencia la desviación |
| RF-03 | `laColaRespetaElOrdenDeLlegada` | Sí |
| RF-04 | `alLiberarVentanillaSeAsignaElTurnoMasAntiguo` | Sí, con evidencia indirecta |
| RF-05 | `asignarVentanillaOcupadaLanzaIllegalState`, `asignarSinTurnosEnEsperaDevuelveNulo` | Sí |
| RF-06 | `finalizarAtencionMueveATerminadosYLiberaLaVentanilla` | Sí |
| RF-07 | `finalizarAtencionSinAtencionDevuelveNulo` | Sí |
| RF-08 | `cancelarTurnoEnEspera` | Sí |
| RF-09 | `cancelarTurnoEnAtencionLanzaIllegalArgument`, `cancelarTurnoInexistenteDevuelveFalso` | Parcial: faltan *Atendido* y *Cancelado* |
| RF-10 | `elHistorialEstaOrdenadoPorSecuencia` | Parcial: no hay los cuatro estados simultáneos |
| RF-11 | `laPersistenciaRestauraEstadoYContadores` | Parcial: no cubre errores de lectura/escritura |
| RF-12 | — | No hay prueba de fallo de persistencia |

---

## 5. Calidad y documentación

### 5.1. Estándar de codificación identificado

No hay archivo de configuración de estilo (Checkstyle, SpotBugs, PMD ni `.editorconfig`). A partir del código se identifica la siguiente convención:

- **Lenguaje:** Java 17 (`<release>17</release>`), módulos JPMS (`module-info.java`).
- **Indentación:** 4 espacios; llaves estilo K&R.
- **Nombres:** paquetes en minúsculas, clases en `PascalCase`, métodos y variables en `camelCase`, constantes en `UPPER_SNAKE_CASE`.
- **Documentación:** Javadoc en clases, métodos públicos y campos; mensajes de error en español.
- **Inmutabilidad:** `Turno` y `ErrorRegistrado` son `final`; `conEstado()` devuelve copias.
- **Colecciones:** las consultas devuelven listas inmodificables.
- **Pruebas:** JUnit 5 (`org.junit.jupiter`), nombres descriptivos en español, `@TempDir` para persistencia.
- **Formato de commits:** `CONTRIBUTING.md` exige Conventional Commits en imperativo; el historial real no siempre lo cumple.

### 5.2. README

El README previo tenía tres problemas de reproducibilidad:

1. El comando de clonado no incluía `git clone`.
2. Mezclaba `./mvnw` (ejecución) con `./mvn` (pruebas), aunque el wrapper es el mecanismo previsto.
3. El lanzador de `javafx:run` apuntaba a la demo `HelloApplication`, no a la aplicación del SGT.

En esta entrega el README se actualizó con descripción, equipo, requisitos, comandos correctos, ubicación de datos, estructura y enlace a esta entrega. Además, se corrigió el `mainClass` de `pom.xml` para que `javafx:run` abra directamente “Control de turnos”.

### 5.3. Revisión final de calidad (hallazgos)

| ID | Severidad | Ubicación | Hallazgo | Impacto |
|---|---|---|---|---|
| C-01 | Alta (resuelto) | `SGTU-construccion/pom.xml:67-68` | `mainClass` apuntaba a `HelloApplication` (demo). **Resuelto el 2026-12-01:** ahora apunta a `TurnoApplication`. | Sin impacto; verificado con `javafx:run`. |
| C-02 | Alta | `servicios/ServicioTurnos.java:184-194`, `492-538` | `registrarTurno()` autoasigna y `intentarAutoAsignacion()` vacía la cola. | Contradice RF-02 y hace redundante la asignación manual. |
| C-03 | Alta | `servicios/ServicioTurnos.java:142-173`, `630-653` | Carga que silencia errores y escritura de tres CSV no atómica; `ArchivoTurnoRepositorio` no se inyecta. | RD-02/RD-03 no se cumplen en la ruta activa. |
| C-04 | Alta | `servicios/ServicioTurnos.java:231-243`, `464-469` | Se muta el estado en memoria antes de confirmar el guardado. | Si falla la E/S, memoria y disco divergen y la UI puede mentir. |
| C-05 | Media | `servicios/ServicioTurnos.java:320-334` | `finalizarAtencion()` devuelve el turno previo (`EN_ATENCION`). | API engañosa; la UI solo usa el ID. |
| C-06 | Media | `servicios/ServicioTurnos.java:24-26`, `391-408` | Finalización automática a los 10–60 s no especificada. | Estado no determinista en demos y pruebas. |
| C-07 | Media | `controlador/TurnosController.java:195`, `221`, `247`, `293` | Captura genérica de `Exception`; `ServicioErrores` no se integra. | Mensajes poco tipificados y errores no registrados. |
| C-08 | Media | `TurnoApplication.java:22`; `HelloApplication.java`; `hello-view.fxml` | Código de demo convive con la app real y se usa `HelloApplication.class` para cargar el FXML. | Confusión de punto de entrada y código muerto. |
| C-09 | Media | `module-info.java:12` | Solo se exporta el paquete raíz; `modelo`, `servicios` y `persistencia` no se exportan. | Las pruebas funcionan por configuración de Surefire, pero el módulo no es reutilizable como librería. |
| C-10 | Media | `servicios/ServicioTurnos.java` (654 líneas) | Clase “God object”: dominio, FIFO, persistencia, temporizadores y listeners. | Baja cohesión y difícil de probar por partes. |
| C-11 | Baja | `servicios/ServicioTurnos.java:220-227`, `512-519` | Selección del siguiente turno duplicada en dos métodos. | Riesgo de divergencia futura. |
| C-12 | Baja | `SGTU-construccion/data/` | Datos de ejecución sin política de versionado; el `.gitignore` no los excluye. | Riesgo de commitear datos personales/de prueba. |
| C-13 | Baja | `controlador/TurnosController.java:110` | `Paths.get("data")` depende del directorio de trabajo. | La ubicación cambia según cómo se lance la app. |
| C-14 | Baja | `ServicioTurnos` vs. `ArchivoTurnoRepositorio` | Dos formatos/encabezados y dos contratos de error (`IOException` vs. `PersistenciaException`). | Inconsistencia y duplicación. |
| C-15 | Baja | Historial Git | Identidades duplicadas (`Erick Vega`, `er-Vega`, `ErickVega57`; `JOSE ARYD OJEDA PEREZ`, `Jose Aryd Ojeda`). | La tabla de aportaciones requiere normalización manual. |

### 5.4. Oportunidades de refactorización (no implementadas)

1. **Inyectar `TurnoRepositorio` en `ServicioTurnos`** y usar un único archivo `data/turnos.csv` con `ArchivoTurnoRepositorio` (escritura atómica y validación al cargar). Elimina C-03, C-04 y C-14.
2. **Separar el dominio de la persistencia**: extraer `RepositorioTurnos`, `ColaFifo`, `GestorVentanillas` y `NotificadorCambios`; dejar `ServicioTurnos` como fachada. Elimina C-10 y C-11.
3. **Eliminar la autoasignación y la auto-finalización** o convertirlas en estrategias opcionales inyectables. Alinea RF-02/RF-04 y hace deterministas las pruebas (C-02, C-06).
4. **Modelar transiciones de estado** en `Turno` o en un `EstadoTurno` con métodos `puedeCancelarse()`, `puedeFinalizarse()`, etc. Centraliza RN-07/RN-08.
5. **Unificar el contrato de errores** en `PersistenciaException` y una excepción de dominio; el controlador traduce a mensajes y registra en `ServicioErrores` (C-07, C-14).
6. **Retirar la demo** `HelloApplication`, `HelloController` y `hello-view.fxml`; apuntar `TurnoApplication` a su propio `getResource()` (C-08). El `mainClass` ya está corregido.
7. **Externalizar la ruta de datos** (propiedad de sistema o variable de entorno) y añadir `data/` al `.gitignore` (C-12, C-13).
8. **Añadir pruebas de integración de UI** con TestFX o un arnés JavaFX, y pruebas de límites (200 turnos, asignación múltiple, fallo de E/S) (NC-06, NC-07).
9. **Incorporar Checkstyle/SpotBugs y `.editorconfig`**, y normalizar identidades de Git y Conventional Commits (C-15).
10. **Exportar los paquetes públicos** en `module-info.java` o documentar el límite del módulo (C-09).

---

## 6. Proceso y contribuciones

### 6.1. Historial de control de versiones

- **Periodo:** 4 de noviembre de 2026 – 28 de noviembre de 2026.
- **Commits totales:** 24 (`main` local). `origin/main` tiene 22.
- **Rama principal:** `main`. No existe `develop` en el remoto.
- **Ramas remotas:** `feature/persistencia-turnos-csv`, `feature/vista-de-interfaz`, `fix/modelos`, `fix/servicios`, `6-feature-implementar-controlador-de-javafx-del-sgt`.

| Fecha | Hito | Evidencia |
|---|---|---|
| 2026-11-04 | Commit inicial y plantilla del proyecto | `62389cb`, `503a2b4` |
| 2026-11-06 | Guías, plantillas de issues/PR y `AGENTS.md` | `aee46bf`, `1a9a877` |
| 2026-11-11 | Interfaces y clases iniciales | `8510ad3` |
| 2026-11-13 | Ajustes de CI y estructura | `81f5314`, `fd9c912` |
| 2026-11-15 | Requisitos del sistema (PR #2) | `1456ff3` |
| 2026-11-23 | Modelos (PR #8) y persistencia CSV (PR #7) | `0a69615`, `fbf371f`, `49e6dce`, `5ef0bbe` |
| 2026-11-26 | Servicios y pruebas (PR #11) | `f9077db`, `6d0551a` |
| 2026-11-27/28 | Vista JavaFX (PR #12) y controlador | `e2088d9`, `6e2b794`, `0854aec`, `80aee87` |
| 2026-12-01 | Revisión, corrección del lanzador y documentación de cierre | `pom.xml`; esta entrega (sin commit) |

### 6.2. Evidencia de revisiones e integraciones

- **PR #2:** requisitos funcionales/no funcionales, integrado el 2026-11-15.
- **PR #7:** persistencia de turnos en CSV y pruebas unitarias, integrado el 2026-11-25.
- **PR #8:** modelos del dominio, integrado el 2026-11-23.
- **PR #11:** servicios y pruebas, integrado el 2026-11-26.
- **PR #12:** vista inicial de la interfaz, integrado el 2026-11-28.
- La plantilla de PR (`.github/pull_request_template.md`) exige CI en verde, auto-revisión, pruebas y documentación.
- **Limitación de evidencia:** no se dispone localmente de los comentarios de revisión (no hay `gh` instalado ni metadatos de revisión en el clon). La evidencia disponible son los merge commits y el historial de ramas.

**Estado del repositorio al generar esta entrega:** había 19 archivos rastreados modificados antes de esta entrega y 4 archivos de prueba nuevos sin commitear; además, `SGTU-construccion/.gitignore` y `SGTU-construccion/data/` no están rastreados. Esta entrega modifica `README.md` y `pom.xml` (lanzador) y añade `docs/ENTREGA_FINAL.md` y `docs/evidencias/`; no modifica el código de la aplicación. Los dos últimos commits (`0854aec`, `80aee87`) están en la rama `6-feature-implementar-controlador-de-javafx-del-sgt` pero no en `origin/main`. Por ello, **el remoto no reproduce exactamente el estado local** hasta que se integren y se haga commit de los cambios pendientes.

### 6.3. Cambios justificados al entorno ADA-08

El cambio de entorno registrado para ADA-08 fue la **creación de los prompts de rol de los agentes de IA** en `.agents/prompts/`, junto con `AGENTS.md`, en el commit `aee46bf` (2026-11-06; 491 líneas añadidas). Los prompts definen el contrato operativo de cada rol y se usaron durante el resto del proyecto.

| Archivo | Rol | Propósito |
|---|---|---|
| `.agents/prompts/planner.md` | Planner | Descomponer tareas y proponer planes antes de implementar |
| `.agents/prompts/implementer.md` | Implementer | Aplicar cambios mínimos con pruebas asociadas |
| `.agents/prompts/reviewer.md` | Reviewer | Revisar estilo, seguridad, calidad y cobertura |
| `.agents/prompts/tester.md` | Tester | Crear y ejecutar pruebas sin debilitarlas |
| `.agents/prompts/documenter.md` | Documenter | Mantener la documentación sincronizada |
| `.agents/prompts/ci-guardian.md` | CI-Guardian | Proteger workflows y configuración de build |

- **Causa:** el equipo necesitaba estandarizar cómo interactúan los agentes de IA con el repositorio y evitar que excedieran su rol.
- **Procedimiento:** se redactó un prompt por rol (56–60 líneas cada uno) y se conectó con las reglas de `AGENTS.md`; `.agents/skills/` quedó vacío.
- **Validación:** los prompts se aplicaron en las etapas de planeación, implementación y revisión; la suite con JDK 17 (`./mvnw -B clean test`) confirmó 67/67 y sirvió como verificación del código producido bajo ese flujo.

**Otros cambios de entorno técnico registrados** (no forman parte del cambio ADA-08):

| Elemento | Estado registrado | Evidencia | Justificación técnica |
|---|---|---|---|
| Nivel de lenguaje | `source/target 11` → `<release>17</release>` | `pom.xml:49-51` | JavaFX 21 requiere JDK 17 o superior |
| Plugin de pruebas | `maven-surefire-plugin` 3.2.5 | `pom.xml:53-57` | Soporte de JUnit 5 en el ciclo de Maven |
| JDK de CI | Temurin 17 | `.github/workflows/java-ci.yml` | Coincidir con el JDK local y el `release` del proyecto |
| Maven Wrapper | Apache Maven 3.8.5, wrapper 3.3.2 | `.mvn/wrapper/maven-wrapper.properties` | Reproducir el build sin instalar Maven |
| JavaFX | 21.0.6 (`javafx-controls`, `javafx-fxml`) | `pom.xml:18-27` | Versión estable usada por la interfaz |

### 6.4. Aportaciones por integrante

> Tabla validada por el equipo, construida a partir del historial de Git y de los archivos tocados. El número de commits **no mide esfuerzo**: los merges y la integración concentran commits en una sola persona. Por eso las aportaciones se describen por área y con evidencia verificable.

| Integrante | Rol | Aportaciones principales | Evidencia |
|---|---|---|---|
| Erick Vega | Coordinación, build/CI, controlador e integración | CI, `AGENTS.md`, prompts de rol, `pom.xml`, `module-info.java`, `TurnosController` y `ServicioTurnos`; integración de PR #7 y #12; documentación de cierre | `81f5314`, `0854aec`, `80aee87`, `e2088d9`, `49e6dce`, `aee46bf` |
| José Aryd Ojeda Pérez | Modelo de dominio y servicios | Clases iniciales, paquete de modelos y servicios del SGT; integración de PR #8 y #11 | `62389cb`, `fbf371f`, `6d0551a`, `0a69615`, `f9077db` |
| Alexis Morales Solís | Modelo, persistencia y pruebas | `Turno`, `EstadoTurno`, `TurnoRepositorio`, `ArchivoTurnoRepositorio`, `PersistenciaException`, `TurnoTest` y `ArchivoTurnoRepositorioTest` (27 pruebas, 526 líneas) | `5ef0bbe` |
| Valeria Sarai Moo Uc | Interfaz de usuario | Vista completa `turnos-vista.fxml` (249 líneas) con ventanillas, fila, historial y acciones; integración en PR #12 | `6e2b794`, `e2088d9` |

**Conteo normalizado de commits:** Erick Vega 17, José Aryd Ojeda Pérez 5, Valeria Moo Uc 1, Alexis Morales Solís 1 (total 24). Cada integrante cubrió un componente verificable del sistema; el conteo bruto no refleja esa distribución.

### 6.5. Uso y validación de IA

Herramientas reportadas por el equipo:

| Herramienta | Modelo / modo | Uso | Validación |
|---|---|---|---|
| OpenCode (agente de código) | Big Pickle | Revisión del repositorio y de la ERS, ejecución de pruebas, identificación de hallazgos y redacción de esta entrega | Cada afirmación se contrastó con el código o con una prueba; suite 67/67 con JDK 17; revisión del equipo |
| GitHub Copilot | Asistente de autocompletado | Sugerencias durante la codificación de clases, pruebas y documentación | El equipo revisó, ajustó y ejecutó las pruebas sobre todo el código aceptado |

**Documentación elaborada entre el equipo y la IA:** la IA generó borradores y propuestas de redacción; el equipo aportó la información del proyecto, corrigió el contenido y validó cada sección contra el repositorio. Ningún dato de la entrega se aceptó sin verificación.

**Validación aplicada:**

1. Cada afirmación de la matriz se contrastó con el código y con una prueba existente o un paso manual.
2. La suite se ejecutó con JDK 17 y se conservó la salida cruda en `docs/evidencias/`.
3. No se aceptó como “cumple” ningún requisito cuya única evidencia fuera una prueba que fija el comportamiento contrario (caso RF-02).
4. El código fue asistido por IA y validado por el equipo con la suite; esta entrega solo modificó `pom.xml` (lanzador), `README.md` y la documentación.

---

## 7. Anexos

### A. Comandos de verificación

```bash
# Clonar y entrar
git clone https://github.com/JoseArydOjeda/Construccion_Proyecto.git
cd Construccion_Proyecto/SGTU-construccion

# Pruebas (JDK 17)
./mvnw -B clean test

# Ejecución funcional por CLI (abre "Control de turnos")
./mvnw clean javafx:run

# Alternativa por IDE
# Clase principal: sgt.proyecto.sgtuconstruccion.TurnoApplication
```

### B. Cambio aplicado en el lanzador

El 2026-12-01 se aplicó el siguiente cambio en `SGTU-construccion/pom.xml:67-68`, con aprobación del mantenedor:

```diff
-<mainClass>sgt.proyecto.sgtuconstruccion/sgt.proyecto.sgtuconstruccion.HelloApplication</mainClass>
+<mainClass>sgt.proyecto.sgtuconstruccion/sgt.proyecto.sgtuconstruccion.TurnoApplication</mainClass>
```

Verificación: `./mvnw clean javafx:run` abre la ventana “Control de turnos” con la clase `sgt.proyecto.sgtuconstruccion.TurnoApplication` (evidencia en `docs/evidencias/arranque-javafx-2026-12-01.txt`).

### C. Datos pendientes de completar por el equipo

- [x] Descripción de los cambios al entorno ADA-08 (sección 6.3).
- [x] Validación de nombres, roles y aportaciones (sección 6.4).
- [x] Herramientas de IA y su validación (sección 6.5).
- [ ] Capturas de la interfaz para el guion manual (sección 4.6), si el formato de entrega las exige.
- [ ] Decisión sobre versionar o ignorar `SGTU-construccion/data/`.

### D. Referencias

- `docs/requisitos_del_sistema.md` — ERS con RF, RN, RI, RD y RNF.
- `docs/SETUP.md` — guía de entorno.
- `CONTRIBUTING.md` — flujo de contribución y convenciones.
- `AGENTS.md` — límites y responsabilidades de agentes de IA.
- `.github/workflows/java-ci.yml` — pipeline de CI.
