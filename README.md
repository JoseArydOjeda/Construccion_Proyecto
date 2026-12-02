# SGT — Sistema de Gestión de Turnos Universitarios

Proyecto del **Equipo 8** para la gestión de turnos de atención en tres ventanillas (V01, V02 y V03), con cola FIFO, estados de turno y persistencia local en archivos CSV.

**Stack:** Java 17 + Maven + JavaFX 21.

## Equipo

- Erick Vega
- José Aryd Ojeda Pérez
- Alexis Morales Solís
- Valeria Sarai Moo Uc

## Requisitos

- **JDK 17** (Temurin recomendado). Verifica con `java -version`.
- **Maven 3.8+** o el wrapper incluido (`mvnw`), que no requiere instalación.
- Entorno gráfico para ejecutar JavaFX.

## Clonar el repositorio

```bash
git clone https://github.com/JoseArydOjeda/Construccion_Proyecto.git
cd Construccion_Proyecto/SGTU-construccion
```

## Ejecutar la aplicación

La clase principal de la interfaz es:

```text
sgt.proyecto.sgtuconstruccion.TurnoApplication
```

**Opción recomendada (CLI):**

```bash
cd Construccion_Proyecto/SGTU-construccion
./mvnw clean javafx:run
```

Abre la ventana **“Control de turnos”**. Verificado el 2026-12-01 con JDK 17; la evidencia está en [`docs/evidencias/arranque-javafx-2026-12-01.txt`](docs/evidencias/arranque-javafx-2026-12-01.txt).

**Alternativa por IDE:** abrir el proyecto y ejecutar `TurnoApplication` (o `Launcher`, que la inicia).

## Ejecutar las pruebas

**Linux/macOS**

```bash
./mvnw -B clean test
```

**Windows**

```bash
.\mvnw.cmd -B clean test
```

Resultado esperado: `BUILD SUCCESS` y **67 pruebas** sin fallos.

En CI se ejecuta `mvn -B test` con JDK 17 (Temurin) desde `.github/workflows/java-ci.yml`.

## Persistencia local

La aplicación crea el directorio `SGTU-construccion/data/` y guarda:

| Archivo | Contenido |
|---|---|
| `turnos_pendientes.csv` | Turnos en espera y en atención |
| `turnos_terminados.csv` | Turnos atendidos |
| `turnos_cancelados.csv` | Turnos cancelados |

No requiere base de datos, cuentas ni conexión a Internet. La carpeta se crea en la primera operación que guarda datos.

## Estructura

```text
SGTU-construccion/
├── pom.xml
├── mvnw · mvnw.cmd · .mvn/wrapper/
├── data/                                  # datos locales (generados)
└── src/
    ├── main/java/sgt/proyecto/sgtuconstruccion/
    │   ├── controlador/                   # TurnosController
    │   ├── modelo/                        # Turno, Ventanilla, EstadoTurno, ErrorRegistrado
    │   ├── persistencia/                  # contrato y repositorio CSV
    │   ├── servicios/                     # lógica de turnos, ventanillas, cancelación y errores
    │   └── TurnoApplication.java          # aplicación JavaFX principal
    ├── main/resources/sgt/proyecto/sgtuconstruccion/
    │   └── turnos-vista.fxml
    └── test/java/sgt/proyecto/sgtuconstruccion/   # 6 clases de prueba JUnit 5
```

## Documentación

- [`docs/ENTREGA_FINAL.md`](docs/ENTREGA_FINAL.md) — entrega final: matriz de cumplimiento RF/RN/RNF, pruebas, calidad y contribuciones.
- [`docs/requisitos_del_sistema.md`](docs/requisitos_del_sistema.md) — especificación de requisitos.
- [`docs/SETUP.md`](docs/SETUP.md) — guía de entorno de desarrollo.
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — flujo de contribución y convenciones.
- [`AGENTS.md`](AGENTS.md) — límites y responsabilidades de agentes de IA.

## Limitaciones conocidas

1. La autoasignación de turnos al registrarlos se aparta de RF-02 de la ERS.
2. La persistencia activa escribe tres CSV sin atomicidad global y silencia errores de lectura.
3. Todavía conviven las clases de la demo (`HelloApplication`, `HelloController` y `hello-view.fxml`) con la aplicación real.
4. Faltan pruebas de asignación múltiple explícita, límite de 200 turnos y fallo de persistencia.

El detalle y las oportunidades de mejora están en [`docs/ENTREGA_FINAL.md`](docs/ENTREGA_FINAL.md).
