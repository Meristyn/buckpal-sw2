# BuckPal SW2

- **Curso:** Ingeniería de Software II
- **Institución:** Universidad Católica San Pablo (UCSP)
- **Docente:** Edgar Sarmiento Calisaya
- **Fecha:** 29 de noviembre de 2026

---

## 1. Índice

1. [Índice](#1-índice)
2. [Equipo de Trabajo](#2-equipo-de-trabajo)
3. [Propósito del Proyecto](#3-propósito-del-proyecto)
4. [Funcionalidades](#4-funcionalidades)
5. [Modelo de Dominio](#5-modelo-de-dominio)
6. [Visión General de Arquitectura](#6-visión-general-de-arquitectura)
7. [Módulos y Servicios REST (OpenAPI/Swagger)](#7-módulos-y-servicios-rest-openapiswagger)
8. [Ejecución Local y con Docker](#8-ejecución-local-y-con-docker)
9. [Estrategia de Pruebas](#9-estrategia-de-pruebas)
10. [Pipeline CI/CD (Jenkins)](#10-pipeline-cicd-jenkins)
11. [Requisitos de Configuración en Jenkins](#11-requisitos-de-configuración-en-jenkins)
12. [GitFlow y Gestión de Cambios](#12-gitflow-y-gestión-de-cambios)
13. [Evidencias](#13-evidencias)
14. [Resultados y Análisis](#14-resultados-y-análisis)

---

## 2. Equipo de Trabajo

El conteo de commits se sacó de `development` (`HEAD` en `60d3a7d`) con `git shortlog -sne` y `git shortlog -sne --no-merges`, juntando los correos duplicados de cada integrante. En total hay 76 commits en la rama (54 sin contar merges).

| Apellidos y Nombres | Módulo(s) / Responsabilidad | Commits (total / sin merges) | Tareas / Issues |
|---|---|---|---|
| Calle Pinto, María Belén (`@Meristyn`) | Configuración base y CI en GitHub Actions; caso de uso de depósito (`DepositMoneyService`) y pruebas de dominio/persistencia (`ActivityWindow`, `updateActivities`); pruebas de equivalencia de montos (`EquivalenciaMontoTest`); pruebas de rendimiento para la API REST (`POST /accounts/send`); API REST, OpenAPI/Swagger y pruebas de API (`AccountApiTest`); Dockerización, pipeline completo CI/CD en Jenkins y documentación final | 30 / 23 | Issues #7, #8, #9, #23, #32, #44, #45, #47, #48; PRs #14, #15, #16, #28, #43, #46 |
| Chávez Quijahuaman, Jorge Ronaldo (`@jorge1208`) | Pruebas unitarias, de repositorio, controlador y sistema (`ActivityTest`, `SendMoneyCommandTest`, `ActivityRepositoryTest`, `SendMoneyControllerTest`, `SendMoneySystemTest`); pruebas funcionales de flujos/tabla de decisión (`FlujoTransferenciaTest`) y reporte xUnit; automatización del plan de rendimiento en JMeter; refactorización en `SendMoneyService` y `ActivityWindow`; ajustes de JDK y Quality Gate en `Jenkinsfile` | 16 / 10 | Issues #11, #12, #13, #25, #26, #33, #34, #35; PRs #18, #19, #20, #29, #41, #42 |
| Cuela Rodríguez, Alonzo Estéfano (`@Dnursaurio`) | Pruebas unitarias con Mockito (`AccountTest`, `AccountPersistenceAdapterTest`, `SendMoneyServiceTest`); configuración de Selenium WebDriver (`BaseSeleniumTest`) y pruebas de flujo básico (`FlujoBasicoTest`); pruebas de rendimiento de consulta de saldo (`POST /balance`, `load-test-balance.jmx`); refactorización de validaciones y manejo de errores en `AccountWebController` y endpoint de transferencia | 17 / 14 | Issues #4, #5, #6, #21, #22, #30, #39, #40; PR #17 |
| Santos Rodriguez, Gabriela Sofía (`@01GabrielaS`) | Pruebas unitarias (`MoneyTest`, `AccountMapperTest`, `GetAccountBalanceServiceTest`); pruebas funcionales de valores límite (`ValoresLimiteTest`) e interfaz web inicial (`index.html`); pruebas de rendimiento de transferencias web (`POST /transfer`); refactorización en persistencia (`NoOpAccountLock`, `ActivityRepository`); configuración inicial de SonarQube (`sonar-project.properties`) y `JenkinsFile` inicial | 13 / 7 | Issues #1, #2, #3, #24, #31, #37, #38; PR #27 |

---

## 3. Propósito del Proyecto

BuckPal SW2 parte del proyecto de ejemplo *BuckPal* (del libro *Get Your Hands Dirty on Clean Architecture*) y lo extiende para el curso de Ingeniería de Software II. Es una aplicación bancaria pequeña construida con Arquitectura Hexagonal y DDD sobre Spring Boot.

En esta versión la aplicación soporta transferencias entre cuentas (con control de saldo y un tope por operación fijado en `buckpal.transferThreshold: 10000`), consulta de saldos y depósitos directos mediante `DepositMoneyUseCase`. Se puede usar desde una interfaz web con Thymeleaf (`/`, `/balance`, `/transfer`) o a través de una API REST documentada con OpenAPI 3 y Swagger UI (`/accounts/send`, `/accounts/{id}/balance`, `/accounts/{id}/deposit`).

Alrededor del código armamos un pipeline en Jenkins que corre pruebas unitarias, de arquitectura, UI con Selenium, API, rendimiento y seguridad sobre un contenedor Docker antes de pasar la imagen a despliegue y reportar métricas en SonarQube.

### Stack Tecnológico

| Categoría | Tecnología / Herramienta | Versión / Detalle en el repositorio |
|---|---|---|
| Lenguaje y runtime | Java (OpenJDK / Eclipse Temurin) | Java 17 (`sourceCompatibility = 17`, `eclipse-temurin:17-jre`) |
| Framework web y DI | Spring Boot | `3.1.0` (`web`, `validation`, `data-jpa`, `thymeleaf`) |
| Persistencia y BD | Spring Data JPA + H2 | H2 embebida en memoria (`com.h2database:h2`) |
| Documentación API | Springdoc OpenAPI UI | `2.2.0` (`/swagger-ui.html`, `/v3/api-docs`) |
| Utilidades | Lombok | Gestionado por Spring Boot |
| Build y dependencias | Gradle Wrapper | Gradle `7.5` (`gradlew` / `gradlew.bat`) |
| Pruebas unitarias e integración | JUnit 5 + Mockito + AssertJ | `junit-jupiter-engine:5.9.3`, `mockito-junit-jupiter:5.3.1` |
| Pruebas de arquitectura | ArchUnit | `1.0.1` (`DependencyRuleTests`) |
| Cobertura de código | JaCoCo | Plugin Gradle `jacoco` (reportes XML y HTML) |
| Pruebas E2E de caja negra | Selenium + WebDriverManager | `selenium-java:4.52.0`, `webdrivermanager:5.9.2` (Chrome headless) |
| Pruebas de rendimiento | Apache JMeter | Plan `TestBuckpalWeb.jmx` (JMeter `5.6.3` local o `justb4/jmeter`) |
| Pruebas de seguridad (DAST) | OWASP ZAP | `ghcr.io/zaproxy/zaproxy:stable` (`zap-baseline.py`, `zap-api-scan.py`) |
| Análisis estático | SonarQube | Plugin Gradle `org.sonarqube:4.4.1.3373` + `sonar-project.properties` |
| Contenerización | Docker y Docker Compose | `Dockerfile` (usuario no-root `appuser`) + `docker-compose.yml` |
| Orquestación CI/CD | Jenkins | Pipeline declarativo en `Jenkinsfile` (13 etapas) |

---

## 4. Funcionalidades

### Casos de Uso Principales

La aplicación gira en torno a tres casos de uso de negocio y dos puntos de entrada:

- **Transferir dinero (`SendMoneyUseCase`):** recibe cuenta origen (`sourceAccountId`), cuenta destino (`targetAccountId`) y un monto entero positivo (`Money` con `@PositiveMoney`) desde la web (`POST /transfer`) o la API REST (`POST /accounts/send`). Valida que no supere el tope de `10000` (`buckpal.transferThreshold`), carga ambas cuentas (`LoadAccountPort`) con una ventana reciente de movimientos (`LocalDateTime.now().minusDays(10)`), bloquea las cuentas (`AccountLock`) y verifica en `Account` que haya saldo suficiente (`withdraw`). Registra el retiro en origen y el abono en destino, persiste ambos estados (`UpdateAccountStatePort`) y libera los bloqueos al terminar.
- **Consultar saldo (`GetAccountBalanceUseCase`):** carga el agregado `Account` con su saldo base histórico y la ventana reciente de movimientos para devolver el saldo neto actual.
- **Depositar dinero (`DepositMoneyUseCase`):** abona un monto positivo en la cuenta destino con una actividad cuyo origen es una cuenta externa (`AccountId(0L)`) y persiste el movimiento.

Un usuario en el navegador entra por Thymeleaf (`GET /`) para consultar saldos (`POST /balance`) o transferir (`POST /transfer`), con mensajes de confirmación o error en la misma vista. Un cliente HTTP puede consumir los tres casos de uso en JSON bajo `/accounts/*` y revisar el contrato interactivo en `/swagger-ui.html` y `/v3/api-docs`.

### Diagrama de Casos de Uso y Flujo

```mermaid
flowchart LR
    %% Actores
    Web([Usuario Web])
    API([Cliente API])

    subgraph Sistema [Sistema BuckPal]
        %% Casos de Uso Principales
        UC_Transfer(Transferir Dinero)
        UC_Balance(Consultar Saldo)
        UC_Deposit(Depositar Dinero)

        %% Sub-casos de uso (Lógica de negocio)
        INC_Validar(Validar monto > 0 y <= 10000)
        INC_Cargar(Cargar cuentas - 10 días)
        INC_Bloquear(Bloquear/Liberar cuentas)
        INC_Verificar(Verificar saldo suficiente)
        INC_Persistir(Registrar y Persistir)
        INC_Calcular(Calcular saldo neto)
        INC_Externo(Registrar origen externo 0L)
    end

    %% Relaciones Actores
    Web --> UC_Transfer
    Web --> UC_Balance
    
    API --> UC_Transfer
    API --> UC_Balance
    API --> UC_Deposit

    %% Relaciones Include (Lógica interna)
    UC_Transfer -. "<<include>>" .-> INC_Validar
    UC_Transfer -. "<<include>>" .-> INC_Cargar
    UC_Transfer -. "<<include>>" .-> INC_Bloquear
    UC_Transfer -. "<<include>>" .-> INC_Verificar
    UC_Transfer -. "<<include>>" .-> INC_Persistir

    UC_Balance -. "<<include>>" .-> INC_Cargar
    UC_Balance -. "<<include>>" .-> INC_Calcular

    UC_Deposit -. "<<include>>" .-> INC_Validar
    UC_Deposit -. "<<include>>" .-> INC_Externo
    UC_Deposit -. "<<include>>" .-> INC_Persistir
```

---

## 5. Modelo de Dominio

Las clases del dominio viven en `io.reflectoring.buckpal.application.domain.model` y no importan nada de Spring Web ni de JPA.

`Account` es la raíz del agregado. Guarda su identificador tipado (`Account.AccountId`, basado en `Long`), un saldo base histórico (`baselineBalance: Money`) y una ventana de movimientos recientes (`activityWindow: ActivityWindow`). Las reglas del negocio están directamente en sus métodos: `calculateBalance()` suma el saldo base y el resultado de la ventana; `withdraw(Money, AccountId)` valida que el monto sea positivo y que alcance el saldo (`mayWithdraw`); `deposit(Money, AccountId)` exige un monto positivo y agrega el movimiento.

Cada movimiento es un `Activity` inmutable con identificador `Activity.ActivityId`, cuenta propietaria (`ownerAccountId`), cuenta origen (`sourceAccountId`), cuenta destino (`targetAccountId`), marca temporal (`timestamp`) y monto (`money`). `ActivityWindow` agrupa esas actividades dentro de un rango de fechas (`getStartTimestamp()`, `getEndTimestamp()`) y calcula el saldo de la ventana en `calculateBalance(AccountId)` sumando depósitos (`targetAccountId == accountId`) y restando retiros (`sourceAccountId == accountId`) mediante `calculateBalanceFor(AccountId, boolean)`. Por último, `Money` es un value object sobre `BigInteger` con operaciones inmutables (`ZERO`, `of`, `add`, `subtract`, `plus`, `minus`, `negate`, `isPositive`, `isPositiveOrZero`, `isNegative`, `isGreaterThan`, `isGreaterThanOrEqualTo`).

### Origen externo (`AccountId(0L)`) en los depósitos

Cuando `DepositMoneyService` registra un depósito, usa `EXTERNAL_ACCOUNT_ID = new AccountId(0L)` como `sourceAccountId`, mientras la cuenta receptora queda como `ownerAccountId` y `targetAccountId`.

La razón está en cómo se calcula el saldo. Tanto `ActivityWindow.calculateBalance(accountId)` como la consulta JPQL `ActivityRepository.getBalanceUntil(...)` suman las actividades donde `targetAccountId == accountId` y restan aquellas donde `sourceAccountId == accountId`. Si un depósito tuviera la misma cuenta como origen y destino, el sistema lo sumaría como depósito y lo restaría como retiro al mismo tiempo (`+monto - monto = 0`). Al poner `AccountId(0L)` como origen externo, la actividad solo cuenta como entrada y el saldo sí sube.

### Diagrama de Clases del Dominio y Servicios

```mermaid
classDiagram
    namespace application_domain_model {
        class Account {
            -AccountId id
            -Money baselineBalance
            -ActivityWindow activityWindow
            +withId(AccountId, Money, ActivityWindow) Account
            +withoutId(Money, ActivityWindow) Account
            +calculateBalance() Money
            +withdraw(Money, AccountId) boolean
            +deposit(Money, AccountId) boolean
        }
        class AccountId {
            -Long value
        }
        class ActivityWindow {
            -List~Activity~ activities
            +getStartTimestamp() LocalDateTime
            +getEndTimestamp() LocalDateTime
            +calculateBalance(AccountId) Money
            +addActivity(Activity) void
        }
        class Activity {
            -ActivityId id
            -AccountId ownerAccountId
            -AccountId sourceAccountId
            -AccountId targetAccountId
            -LocalDateTime timestamp
            -Money money
        }
        class ActivityId {
            -Long value
        }
        class Money {
            +Money ZERO
            -BigInteger amount
            +of(long) Money
            +add(Money, Money) Money
            +negate() Money
            +isPositive() boolean
            +isPositiveOrZero() boolean
        }
    }

    namespace application_domain_service {
        class SendMoneyService {
            -LoadAccountPort loadAccountPort
            -AccountLock accountLock
            -UpdateAccountStatePort updateAccountStatePort
            -MoneyTransferProperties moneyTransferProperties
            +sendMoney(SendMoneyCommand) boolean
        }
        class DepositMoneyService {
            -AccountId EXTERNAL_ACCOUNT_ID
            -LoadAccountPort loadAccountPort
            -AccountLock accountLock
            -UpdateAccountStatePort updateAccountStatePort
            +depositMoney(DepositMoneyCommand) boolean
        }
        class GetAccountBalanceService {
            -LoadAccountPort loadAccountPort
            +getAccountBalance(GetAccountBalanceQuery) Money
        }
        class MoneyTransferProperties {
            -Money maximumTransferThreshold
        }
        class ThresholdExceededException {
        }
    }

    Account *-- AccountId : "identidad"
    Account *-- Money : "baselineBalance"
    Account *-- ActivityWindow : "contiene"
    ActivityWindow o-- Activity : "agrupa"
    Activity *-- ActivityId : "identidad"
    Activity --> Money : "monto"
    Activity --> AccountId : "owner/source/target"
    SendMoneyService ..> Account : "usa"
    SendMoneyService --> MoneyTransferProperties : "consulta limite"
    SendMoneyService ..> ThresholdExceededException : "lanza"
    DepositMoneyService ..> Account : "usa"
    GetAccountBalanceService ..> Account : "consulta"
```
---

## 6. Visión General de Arquitectura

El proyecto sigue Arquitectura Hexagonal (puertos y adaptadores) junto con DDD. El núcleo está en `application.domain.model` y `application.domain.service`, donde los servicios marcados con `@UseCase` (`SendMoneyService`, `DepositMoneyService`, `GetAccountBalanceService`) implementan los puertos de entrada definidos en `application.port.in` (`SendMoneyUseCase`, `DepositMoneyUseCase`, `GetAccountBalanceUseCase`, además de sus comandos, `PositiveMoney` y `PositiveMoneyValidator`). Para leer o guardar datos, esos servicios solo conocen las interfaces de `application.port.out`: `LoadAccountPort`, `UpdateAccountStatePort` y `AccountLock`.

Afuera quedan los adaptadores. Por el lado de entrada (`adapter.in.web`, marcados con `@WebAdapter`), los controladores REST y Thymeleaf (`SendMoneyController`, `AccountBalanceController`, `DepositMoneyController`, `AccountWebController` y `RestApiExceptionHandler`) traducen peticiones HTTP a comandos y consultas. Por el lado de salida (`adapter.out.persistence`, marcados con `@PersistenceAdapter`), `AccountPersistenceAdapter` conecta los puertos con Spring Data JPA y H2 apoyándose en `SpringDataAccountRepository`, `ActivityRepository`, `AccountJpaEntity`, `ActivityJpaEntity`, `AccountMapper` y `NoOpAccountLock`. En el paquete raíz `io.reflectoring.buckpal` viven `BuckPalApplication`, `BuckPalConfiguration`, `BuckPalConfigurationProperties` y `OpenApiConfiguration`, mientras `common` agrupa los estereotipos y el validador `Validation`.

### Regla de Dependencias (ArchUnit)

Todas las dependencias apuntan hacia adentro: los adaptadores dependen de los puertos, nunca al revés. No se queda solo en una convención del equipo; `./gradlew test` corre `DependencyRuleTests`, que usa ArchUnit y el DSL de `src/test/java/io/reflectoring/buckpal/archunit/` (`HexagonalArchitecture`, `ApplicationLayer`, `Adapters`, `ArchitectureElement`) para romper el build si alguien importa un adaptador desde el dominio o los puertos.

### Diagrama de Paquetes y Dirección de Dependencias

```mermaid
flowchart TD
    subgraph InAdapter["adapter.in.web"]
        WebCtrls["SendMoneyController / AccountBalanceController / DepositMoneyController / AccountWebController / RestApiExceptionHandler"]
    end

    subgraph Config["io.reflectoring.buckpal (raiz)"]
        AppCfg["BuckPalApplication / BuckPalConfiguration / OpenApiConfiguration"]
    end

    subgraph AppLayer["application"]
        subgraph InPorts["application.port.in"]
            PortsIn["SendMoneyUseCase / DepositMoneyUseCase / GetAccountBalanceUseCase / Commands"]
        end
        subgraph Services["application.domain.service"]
            DomainSvc["SendMoneyService / DepositMoneyService / GetAccountBalanceService"]
        end
        subgraph DomainModel["application.domain.model"]
            Model["Account / Activity / ActivityWindow / Money"]
        end
        subgraph OutPorts["application.port.out"]
            PortsOut["LoadAccountPort / UpdateAccountStatePort / AccountLock"]
        end
    end

    subgraph OutAdapter["adapter.out.persistence"]
        Persistence["AccountPersistenceAdapter / ActivityRepository / SpringDataAccountRepository / AccountMapper / NoOpAccountLock"]
    end

    subgraph Common["common"]
        Stereotypes["@WebAdapter / @UseCase / @PersistenceAdapter / Validation"]
    end

    WebCtrls --> PortsIn
    DomainSvc -. implementa .-> PortsIn
    DomainSvc --> Model
    DomainSvc --> PortsOut
    Persistence -. implementa .-> PortsOut
    Persistence --> Model
    AppCfg --> DomainSvc
    WebCtrls --> Stereotypes
    DomainSvc --> Stereotypes
    Persistence --> Stereotypes
```

---

## 7. Módulos y Servicios REST (OpenAPI/Swagger)

### Módulos del Sistema

| Paquete / Módulo | Propósito |
|---|---|
| `io.reflectoring.buckpal` | Arranque de Spring Boot (`BuckPalApplication`), enlace de propiedades (`BuckPalConfiguration`, `BuckPalConfigurationProperties`) y metadatos de OpenAPI (`OpenApiConfiguration`). |
| `io.reflectoring.buckpal.adapter.in.web` | Endpoints REST JSON (`/accounts/*`), manejo centralizado de errores (`RestApiExceptionHandler`) e interfaz web Thymeleaf (`AccountWebController` + `templates/index.html`). |
| `io.reflectoring.buckpal.application.port.in` | Interfaces de casos de uso, comandos (`SendMoneyCommand`, `DepositMoneyCommand`), consulta (`GetAccountBalanceQuery`) y validación `@PositiveMoney`. |
| `io.reflectoring.buckpal.application.domain.model` | Entidades y value objects del dominio (`Account`, `Activity`, `ActivityWindow`, `Money`). |
| `io.reflectoring.buckpal.application.domain.service` | Servicios transaccionales (`SendMoneyService`, `DepositMoneyService`, `GetAccountBalanceService`), `MoneyTransferProperties` y `ThresholdExceededException`. |
| `io.reflectoring.buckpal.application.port.out` | Interfaces de persistencia y bloqueo (`LoadAccountPort`, `UpdateAccountStatePort`, `AccountLock`). |
| `io.reflectoring.buckpal.adapter.out.persistence` | Adaptador Spring Data JPA sobre H2 (`AccountPersistenceAdapter`, `ActivityRepository`, `SpringDataAccountRepository`, entidades JPA, `AccountMapper` y `NoOpAccountLock` con patrón Null Object). |
| `io.reflectoring.buckpal.common` | Estereotipos de arquitectura hexagonal y clase auxiliar `Validation`. |

### Servicios REST

| Método | URL | Parámetros / Body | Códigos de estado |
|---|---|---|---|
| `POST` | `/accounts/send` | Body JSON `SendMoneyRequest`: `{"sourceAccountId": 1, "targetAccountId": 2, "amount": 500}` (campos obligatorios; `amount` entero positivo). | `200` (`true`), `400` (`{"error": "Invalid request parameters"}` por validación, tipo inválido o JSON mal formado), `404` (`{"error": ...}` si una cuenta no existe), `422` (`false` por saldo insuficiente, o `{"error": ...}` por `ThresholdExceededException`), `500` (error interno no controlado). |
| `GET` | `/accounts/{id}/balance` | Path param `id` (`Long`, obligatorio). | `200` (`AccountBalanceResponse`: `{"accountId": 1, "balance": 5000}`), `400` (`{"error": "Invalid request parameters"}` si `id` no es numérico), `404` (`{"error": ...}` si la cuenta no existe), `500` (error interno no controlado). |
| `POST` | `/accounts/{id}/deposit` | Path param `id` (`Long`, obligatorio) + Body JSON `DepositMoneyRequest`: `{"amount": 250}` (`amount` entero positivo). | `200` (`true`), `400` (`{"error": "Invalid request parameters"}` por `id` no numérico o `amount` nulo/no positivo), `404` (`{"error": ...}` si la cuenta destino no existe), `422` (`false` si la regla de negocio rechaza el depósito), `500` (error interno no controlado). |

`AccountWebController` lleva la anotación `@Hidden` para no aparecer en OpenAPI; sus rutas (`GET /`, `POST /balance`, `POST /transfer`) atienden solo la vista Thymeleaf, las pruebas de Selenium y los casos TC1/TC2 de JMeter.

### Documentación OpenAPI / Swagger

Configurada en `OpenApiConfiguration` (`BuckPal SW2 API`, versión `1.0.0`) con `springdoc-openapi-starter-webmvc-ui:2.2.0`:

- **Local con Gradle (puerto `8080`):** `http://localhost:8080/swagger-ui.html` y `http://localhost:8080/v3/api-docs`.
- **Docker Compose (puerto `8081` por defecto):** `http://localhost:8081/swagger-ui.html` y `http://localhost:8081/v3/api-docs`.
- **Instancia efímera de Jenkins (puerto `8082`):** `http://localhost:8082/v3/api-docs`, usado para comprobar que la app levantó y como entrada para OWASP ZAP API Scan.

### Perfil `demo` y Datos Iniciales

`src/main/resources/application-demo.yml` carga `src/main/resources/demo-data.sql` sobre H2 en memoria cuando se arranca con `SPRING_PROFILES_ACTIVE=demo`:

| Cuenta (`account.id`) | Actividad inicial (`activity.id`) | Origen -> Destino | Saldo inicial |
|---|---|---|---|
| `1` | `9001` | `3 -> 1` | `5000` |
| `2` | `9002` | `3 -> 2` | `1000` |
| `3` | `9003` | `1 -> 3` | `20000` |

En `src/main/resources/application.yml` el límite máximo por transferencia está fijado en `buckpal.transferThreshold: 10000`.

### Modelos y DTOs Clave

- `SendMoneyController.SendMoneyRequest(Long sourceAccountId, Long targetAccountId, Long amount)`
- `AccountBalanceController.AccountBalanceResponse(Long accountId, BigInteger balance)`
- `DepositMoneyController.DepositMoneyRequest(Long amount)`
- Comandos y consultas internos: `SendMoneyCommand`, `DepositMoneyCommand`, `GetAccountBalanceUseCase.GetAccountBalanceQuery`
- Errores REST (`RestApiExceptionHandler`): JSON `{"error": "<mensaje>"}`

---

## 8. Ejecución Local y con Docker

### Ejecución Local con Gradle (Java 17)

Compilar, correr pruebas base y generar `build/libs/buckpal.jar`:

```bash
./gradlew clean test jacocoTestReport bootJar
```

Arrancar la aplicación en el puerto `8080` con el perfil `demo`:

```bash
./gradlew bootRun --args="--spring.profiles.active=demo"
```

En Windows:

```bat
.\gradlew.bat bootRun --args="--spring.profiles.active=demo"
```

### Imagen Docker (no-root) y Docker Compose

El `Dockerfile` parte de `eclipse-temurin:17-jre`, crea el usuario de sistema `appuser` en el grupo `appgroup` para no ejecutar el proceso como root, copia `build/libs/buckpal.jar`, fija `SPRING_PROFILES_ACTIVE=demo` y expone el puerto `8080` del contenedor.

Empaquetar el JAR y construir la imagen:

```bash
./gradlew bootJar
docker build -t buckpal-sw2:latest .
```

Levantar la app en el puerto `8081` (valores por defecto de `docker-compose.yml`: `IMAGE_TAG=latest`, `APP_PORT=8081`, `SPRING_PROFILES_ACTIVE=demo`):

```bash
docker compose up -d
```

Desplegar una etiqueta concreta sin reconstruir la imagen (el mismo comando que corre Jenkins):

```bash
IMAGE_TAG=5 APP_PORT=8081 docker compose up -d --no-build --force-recreate
```

Detener el contenedor:

```bash
docker compose down
```

---

## 9. Estrategia de Pruebas

Las pruebas se dividen en tres tareas de Gradle más dos suites externas que corren contra el contenedor levantado:

| Nivel | Herramienta | Comando | Qué valida |
|---|---|---|---|
| Unitarias, Integración, Arquitectura y Sistema | JUnit 5, Mockito, AssertJ, Spring Boot Test, ArchUnit | `./gradlew test` | **42 casos** en 18 clases: dominio (`Money`, `Account`, `Activity`, `ActivityWindow`), comandos (`SendMoneyCommand`), servicios (`SendMoneyService`, `DepositMoneyService`, `GetAccountBalanceService`), persistencia (`AccountMapper`, `AccountPersistenceAdapter`, `ActivityRepository`), controladores (`SendMoneyController`, `AccountBalanceController`, `DepositMoneyController`), contexto Spring (`BuckPalApplicationTests`), sistema (`SendMoneySystemTest`) y reglas hexagonales (`DependencyRuleTests`). |
| Cobertura de código | JaCoCo | `./gradlew test jacocoTestReport` | Genera XML (`build/reports/jacoco/test/jacocoTestReport.xml`) y HTML (`build/reports/jacoco/test/html/`) juntando todos los archivos `build/jacoco/*.exec` (`test` y `blackboxTest`). |
| Funcionales E2E (Caja negra UI) | Selenium `4.52.0` + WebDriverManager + Chrome headless | `./gradlew blackboxTest` | **20 casos** en 5 clases (`BlackboxSmokeTest`: 1, `EquivalenciaMontoTest`: 5, `FlujoBasicoTest`: 5, `FlujoTransferenciaTest`: 3, `ValoresLimiteTest`: 6): interfaz web Thymeleaf, particiones de equivalencia, valores límite y flujos completos con `WebEnvironment.RANDOM_PORT`. |
| Pruebas de API REST | JUnit 5 + `java.net.http.HttpClient` + Jackson | `./gradlew apiTest -Dapi.baseUrl=http://localhost:8082` | **8 casos** en `AccountApiTest` (`API01`–`API08`): códigos HTTP (`200`, `400`, `404`, `422`), tiempo máximo de respuesta configurable (`api.maxResponseMs` / `API_MAX_RESPONSE_MS`, `2000 ms` por defecto), contrato OpenAPI `/v3/api-docs` y valores de negocio sin depender de saldos fijos (saldos antes y después en transferencias y depósitos, saldo insuficiente y límite de `10000` excedido). |
| Rendimiento / Carga | Apache JMeter (`TestBuckpalWeb.jmx`) | `jmeter -n -t TestBuckpalWeb.jmx -Jhost=localhost -Jport=8082 -l build/reports/jmeter/results.jtl -j build/reports/jmeter/jmeter.log -e -o build/reports/jmeter/dashboard` | **700 peticiones** en 3 grupos secuenciales configurables con `-Jhost` y `-Jport`: TC1 `POST /balance` (100 hilos, tope `1000 ms`), TC2 `POST /transfer` (300 hilos, `3000 ms`) y TC3 `POST /accounts/send` JSON (300 hilos, `3000 ms`), más dashboard HTML. Si no hay JMeter local, Jenkins usa `justb4/jmeter`. |
| Seguridad dinámica (DAST) | OWASP ZAP (`ghcr.io/zaproxy/zaproxy:stable`) | `zap-baseline.py -t http://host.docker.internal:8082 -r zap-baseline-report.html -I` y `zap-api-scan.py -t http://host.docker.internal:8082/v3/api-docs -f openapi -O http://host.docker.internal:8082 -r zap-api-report.html -I` | Escaneo pasivo sobre la interfaz web (`baseline`) y escaneo dinámico de la API importando OpenAPI (`api-scan`), con reportes HTML y bandera `-I` para que las advertencias no tumben el build. |

El conteo en código coincide con lo que reportó Jenkins: 20 casos en `blackboxTest` y 8 en `apiTest`. Con los 42 de `test`, el proyecto suma 70 pruebas JUnit 5 en 24 clases.

---

## 10. Pipeline CI/CD (Jenkins)

El `Jenkinsfile` usa un pipeline declarativo con soporte para Linux (`sh`) y Windows (`bat`) mediante `isUnix()`. Declara `jdk 'JDK17'`, conserva los últimos 10 builds (`buildDiscarder`), agrega marcas de tiempo (`timestamps`) y corta cualquier corrida que pase de 30 minutos.

### Triggers y Parámetros

El pipeline se dispara con `githubPush()` cuando llega un webhook de GitHub y mantiene `pollSCM('H/2 * * * *')` como respaldo para instalaciones locales de Jenkins sin exposición pública.

Desde la interfaz se pueden activar o saltar etapas con seis parámetros: `RUN_SELENIUM`, `RUN_API_TESTS`, `RUN_PERFORMANCE`, `RUN_SECURITY` y `RUN_DOCKER_DEPLOY` (todos `true` por defecto), más `JMETER_HOME` (vacío por defecto; si no se indica una ruta local válida, Jenkins recurre al contenedor `justb4/jmeter`).

### Diagrama de las 13 Etapas del Pipeline

```mermaid
flowchart TD
    S1["1. Checkout"] --> S2["2. Build"]
    S2 --> S3["3. Unit & Integration Tests"]
    S3 --> S4["4. E2E Selenium Tests"]
    S4 --> S5["5. SonarQube Analysis"]
    S5 --> S6["6. Quality Gate"]
    S6 --> S7["7. Package"]
    S7 --> S8["8. Docker Build"]
    S8 --> S9["9. Start Test Instance (8082)"]
    S9 --> S10["10. API Tests"]
    S10 --> S11["11. Performance (JMeter)"]
    S11 --> S12["12. Security (OWASP ZAP)"]
    S12 --> S13["13. Deploy (8081)"]
```

### Detalle por Etapa

1. **Checkout** (`Git SCM`): clona la rama con `checkout scm`. La opción `skipDefaultCheckout(true)` evita que Jenkins clone dos veces.
2. **Build** (`Gradle`): corre `clean compileJava compileTestJava` con JDK 17.
3. **Unit & Integration Tests** (`Gradle`, `JUnit 5`, `JaCoCo`): ejecuta `test jacocoTestReport` (42 pruebas) y deja los XML en `build/test-results/test/` junto con el reporte en `build/reports/jacoco/test/jacocoTestReport.xml`.
4. **E2E Selenium Tests** (`Gradle`, `Selenium`): corre si `RUN_SELENIUM` está activo. Ejecuta `blackboxTest jacocoTestReport` (20 pruebas con Chrome headless), guarda los XML en `build/test-results/blackboxTest/` y suma su cobertura al reporte de JaCoCo.
5. **SonarQube Analysis** (`org.sonarqube`, `withSonarQubeEnv('SonarQube')`): sube código, clases compiladas y el XML de JaCoCo a SonarQube. En Windows usa una ruta local a JDK 21 para el scanner. Está envuelta en `catchError` para marcar la etapa `UNSTABLE` sin frenar todo el pipeline si SonarQube no responde.
6. **Quality Gate** (`waitForQualityGate`): espera hasta 2 minutos el estado del Quality Gate con `abortPipeline: false` y `catchError(..., catchInterruptions: true)`.
7. **Package** (`Gradle`): genera el ejecutable `build/libs/buckpal.jar` con `bootJar`.
8. **Docker Build** (`Docker`): construye y etiqueta la imagen como `buckpal-sw2:${BUILD_NUMBER}` y `buckpal-sw2:latest`.
9. **Start Test Instance** (`Docker`, `curl`): corre si alguna de las tres etapas siguientes (`RUN_API_TESTS`, `RUN_PERFORMANCE`, `RUN_SECURITY`) está habilitada. Levanta el contenedor efímero `buckpal-test-${BUILD_NUMBER}` en el puerto `8082` con `SPRING_PROFILES_ACTIVE=demo` y hace polling sobre `/v3/api-docs` hasta recibir HTTP 200 (máximo 90 s). En `post.always` este contenedor se elimina siempre con `docker rm -f`.
10. **API Tests** (`Gradle`): si `RUN_API_TESTS` es `true`, corre `apiTest -Dapi.baseUrl=http://localhost:8082` (8 casos en `AccountApiTest`) y escribe los resultados en `build/test-results/apiTest/`.
11. **Performance (JMeter)** (`JMeter` local o `justb4/jmeter`): si `RUN_PERFORMANCE` es `true`, ejecuta `TestBuckpalWeb.jmx` contra el puerto `8082`, guarda `results.jtl`, `jmeter.log` y el dashboard HTML en `build/reports/jmeter/dashboard`, y lo publica con `publishHTML` (*JMeter Performance Report*).
12. **Security (OWASP ZAP)** (`ghcr.io/zaproxy/zaproxy:stable`): si `RUN_SECURITY` es `true`, corre `zap-baseline.py` y `zap-api-scan.py` (con `-I`) contra `http://host.docker.internal:8082`. Solo marca `UNSTABLE` si ZAP devuelve error crítico (`exit == 1`) o fallo de ejecución (`> 2`). Publica `zap-baseline-report.html` y `zap-api-report.html` con `publishHTML` (*OWASP ZAP Security Report*).
13. **Deploy** (`Docker Compose`): corre cuando `RUN_DOCKER_DEPLOY` es `true` y, en jobs Multibranch, únicamente en `development` o `main` (`!env.BRANCH_NAME || env.BRANCH_NAME == 'development' || env.BRANCH_NAME == 'main'`). Ejecuta `IMAGE_TAG=${BUILD_NUMBER} APP_PORT=8081 docker compose up -d --no-build --force-recreate` para reutilizar la imagen probada y dejar la app arriba en el puerto `8081`.

### Acciones Post-Ejecución, Issues Automáticos y Slack

Al terminar cualquier build, `post.always` borra el contenedor efímero del puerto `8082`, recoge los XML de JUnit (`**/build/test-results/**/*.xml`), publica JaCoCo con `recordCoverage` y archiva `build/libs/*.jar`, `build/reports/jmeter/**` y `build/reports/zap/**`.

Si el build termina en `FAILURE` o `UNSTABLE`, `notifyGitHubIssue` usa `curl` y la credencial `github-token` para consultar los issues abiertos en `Meristyn/buckpal-sw2` con la etiqueta `Correcciones` (parseados con `readJSON`). Cuando ya hay un issue abierto titulado `[CI] Fallo en pipeline: ${JOB_NAME}`, añade un comentario con el nuevo fallo en vez de abrir otro. Si no existe, crea uno nuevo con la etiqueta `Correcciones` e incluye job, número de build, estado, rama, etapa afectada (`LAST_STAGE`) y enlace a la build. Durante las pruebas del pipeline, Jenkins abrió automáticamente el **Issue #47** en una corrida fallida; luego se cerró al resolver el problema.

Para Slack, `notifySlack` busca la credencial opcional `slack-webhook` y envía el estado (`SUCCESS`, `UNSTABLE` o `FAILURE`). Si no está configurada, como ocurrió en la corrida validada, solo deja un aviso en consola y sigue adelante.

> Nota: Pipeline Overview muestra 15 nodos: las 13 etapas definidas en el Jenkinsfile más 'Declarative: Tool Install' y 'Declarative: Post Actions', que Jenkins genera automáticamente a partir de los bloques tools y post.

---

## 11. Requisitos de Configuración en Jenkins

| Categoría | Elemento requerido | Detalle de configuración |
|---|---|---|
| Plugins | Pipeline Graph View, SonarQube Scanner, Coverage, HTML Publisher, Pipeline Utility Steps, GitHub | Más los plugins base de Pipeline, Git, JUnit y Timestamper. `Pipeline Utility Steps` aporta `readJSON` para la gestión de issues en GitHub. |
| Credenciales | `github-token` (Secret text) | Personal Access Token de GitHub con permiso para leer y crear issues en `Meristyn/buckpal-sw2`. |
| Credenciales | Token de SonarQube (Secret text) | Vinculado al servidor `SonarQube` en *Manage Jenkins -> System -> SonarQube servers* con la inyección de variables de entorno activada. |
| Credenciales (opcional) | `slack-webhook` (Secret text) | URL de Incoming Webhook de Slack; si no existe, el pipeline no falla. |
| Herramientas | `JDK17` | Registrado en *Manage Jenkins -> Tools -> JDK* con el nombre exacto `JDK17`. En Windows, la etapa de SonarQube referencia además un JDK 21 local. |
| Agente | Docker y Docker Compose | Requeridos para `Docker Build`, `Start Test Instance`, `OWASP ZAP`, `justb4/jmeter` y `Deploy`. El usuario de Jenkins necesita acceso al daemon de Docker. |
| Agente | Chrome / Chromium | Solo necesario cuando `RUN_SELENIUM=true`. |
| Agente | Apache JMeter local o `justb4/jmeter` | Si `jmeter` está en `PATH` o se pasa `JMETER_HOME`, corre local; si no, usa la imagen `justb4/jmeter`. |
| Integración SCM | Webhook de GitHub | Apuntar a `<JENKINS_URL>/github-webhook/` para `githubPush()`. En red local sin URL pública, `pollSCM('H/2 * * * *')` cubre el disparo. Para el Quality Gate sin espera por timeout, se puede añadir el webhook de SonarQube a `<JENKINS_URL>/sonarqube-webhook/`. |

---

## 12. GitFlow y Gestión de Cambios

### Estrategia de Ramas

Trabajamos con GitFlow sobre `main` y `development` como ramas principales, y ramas de soporte `feature/*`, `bugfix/*` y `docs/*`. Todo entra a `development` por Pull Request una vez que pasan las pruebas, y desde ahí se integra a `main` para sacar el release.

```mermaid
gitGraph
    commit id: "init"
    branch development
    checkout development
    commit id: "base-tests-y-dominio"
    branch feature/cicd-completion
    checkout feature/cicd-completion
    commit id: "openapi-docker-apitest-ci"
    commit id: "0a573db fix #45"
    checkout development
    merge feature/cicd-completion id: "60d3a7d PR #46"
    branch docs/readme-final
    checkout docs/readme-final
    commit id: "docs readme #44"
    checkout development
    merge docs/readme-final id: "merge docs"
    checkout main
    merge development id: "release v1.0.0"
```

### Tablero, Etiquetas y Trazabilidad

El seguimiento del trabajo se lleva en [Project Buckpalsw](https://github.com/users/Meristyn/projects/2/views/1) y [Project Buckpalsw2](https://github.com/users/Meristyn/projects/3/views/1), con las columnas `TO-DO`, `CURRENT`, `ITERATION`, `IN PROGRESS`, `FIX VALIDATION` y `DONE`.

Los issues se clasifican con tres etiquetas: `Nuevos Requisitos` para funcionalidades nuevas, `Mejoras` para refactorizaciones y ajustes técnicos, y `Correcciones` para bugs (incluidos los que abre Jenkins). Cada cambio sigue el recorrido `Issue -> Commit (closes/fixes #N) -> Pull Request -> Merge a development/main -> Release`. El release `v1.0.0` (`https://github.com/Meristyn/buckpal-sw2/releases/tag/v1.0.0`) se publica tras el merge a `main`.

### Caso Real de Detección y Corrección (TDD + CI)

Cuando agregamos la suite `apiTest`, el caso `API07` de `AccountApiTest` expuso un bug real: `POST /accounts/{id}/deposit` respondía `200 true`, pero el saldo de la cuenta quedaba intacto. Abrimos el **Issue #45** y rastreamos el problema hasta `DepositMoneyService`, que pasaba el mismo `accountId` como origen y destino de la actividad, así que `ActivityWindow.calculateBalance` sumaba y restaba el mismo monto.

El arreglo entró en el commit `0a573db` (`0a573db1ed05cec68fd73c423d0327c6d9218e07`), con el mensaje `fix(domain): usar cuenta origen externa en DepositMoneyService para incrementar saldo neto (closes #45)`. En ese mismo commit se añadió el test unitario TDD `depositIncreasesCalculatedBalanceByDepositedAmount` en `DepositMoneyServiceTest` (falla antes del cambio y pasa después), la corrección en `DepositMoneyService` con `EXTERNAL_ACCOUNT_ID = new AccountId(0L)`, y la aserción restaurada en `AccountApiTest` para comprobar que `saldo después = saldo antes + monto`. Todo pasó a `development` en el **PR #46** (`60d3a7d`) con el pipeline en verde.

---

## 13. Evidencias

### Pipeline Overview en Jenkins

![Pipeline Overview de Jenkins con todas las etapas en verde](docs/img/pipeline_overview.png)
*Pipeline Overview del build #5 en `development` con todas las etapas en verde.*

### Cobertura JaCoCo en Jenkins

![Cobertura JaCoCo en Jenkins](docs/img/coverage.png)
*Reporte de cobertura JaCoCo publicado por el plugin Coverage en Jenkins.*

### Dashboard y Quality Gate en SonarQube

![Dashboard y Quality Gate de SonarQube](docs/img/sonarqube.png)
*Dashboard de SonarQube con Quality Gate en OK, 0 bugs, 0 vulnerabilidades y calificaciones A.*

### Reporte de Rendimiento (Apache JMeter)

![Dashboard HTML de JMeter](docs/img/jmeter.png)
*Dashboard HTML de JMeter para `TestBuckpalWeb.jmx` (700 muestras, 0 % de error).*

### Reportes de Seguridad (OWASP ZAP)

![Reporte OWASP ZAP Baseline Scan](docs/img/zap_baseline_report.png)
*Reporte de OWASP ZAP Baseline Scan contra la interfaz web en la instancia efímera.*

![Reporte OWASP ZAP API Scan](docs/img/zap_api_report.png)
*Reporte de OWASP ZAP API Scan a partir de `/v3/api-docs`.*

### Despliegue de la Aplicación (Puerto 8081)

![Aplicación desplegada en el puerto 8081](docs/img/despliegue.png)
*Aplicación BuckPal corriendo en el puerto `8081` mediante Docker Compose.*

### Documentación Interactiva (Swagger UI)

![Swagger UI de BuckPal SW2](docs/img/swagger.png)
*Swagger UI con los endpoints REST generados por Springdoc OpenAPI.*

### Creación Automática de Issue desde Jenkins

![Issue creado automáticamente por Jenkins](docs/img/issue.png)
*Issue abierto automáticamente por Jenkins con `notifyGitHubIssue` y etiqueta `Correcciones`.*

### Disparo Automático del Build por SCM / Push

![Build #6 disparado automáticamente por cambio en SCM](docs/img/scm_build.png)
*Build #6 en Jenkins iniciado automáticamente por detección de cambios en SCM (`pollSCM`) tras el merge a `development`.*

---

## 14. Resultados y Análisis

Estos resultados corresponden al **build #5** en `development` sobre el commit `60d3a7d` (merge del **PR #46**), ejecutado en un agente Linux. Las 13 etapas completaron en **3 min 3 s**.
Asimismo, se comprobó la compatibilidad/ejecución del pipeline en entorno Windows (validando el flujo bat y la ejecución de pruebas/etapas correspondientes).

### Calidad Estática (SonarQube)

| Métrica | Resultado |
|---|---|
| Quality Gate | **OK** |
| Bugs | `0` (Calificación A) |
| Vulnerabilidades | `0` (Calificación A) |
| Code Smells | `22` (Calificación A) |
| Duplicación | `0,0 %` |
| Cobertura reportada por SonarQube | `68,0 %` |

SonarQube marca `68,0 %` mientras JaCoCo marca `92,04 %` en líneas porque usan fórmulas distintas. Sonar junta líneas y ramas en un solo cociente: `(312 + 87) / (339 + 248) = 399 / 587 ≈ 68,0 %`.

### Cobertura de Código (JaCoCo / Plugin Coverage)

| Dimensión | Cobertura | Cubierto / Total |
|---|---|---|
| Líneas | `92,04 %` | `312 / 339` |
| Métodos | `83,43 %` | `146 / 175` |
| Instrucciones | `67,15 %` | `1607 / 2393` |
| Ramas | `35,08 %` | `87 / 248` |

La cobertura de líneas (`92,04 %`) y métodos (`83,43 %`) es buena, pero la de ramas (`35,08 %`) sigue baja. Quedan varios caminos de error y bifurcaciones sin pruebas específicas; subir ese porcentaje es la deuda de testing más clara del repositorio.

### Pruebas de API (`apiTest`)

Los 8 casos de `AccountApiTest` pasaron en verde, confirmando códigos HTTP, tiempos por debajo de `2000 ms`, el contrato de `/v3/api-docs` y los saldos resultantes en transferencias y depósitos.

### Pruebas de Rendimiento (Apache JMeter / `TestBuckpalWeb.jmx`)

En total se enviaron `700` muestras con `0 %` de error, tiempo promedio de `5,74 ms`, máximo de `196 ms`, throughput de `23,65 req/s` y APDEX `1,000`.

| Transacción | Muestras | Tiempo promedio |
|---|---|---|
| `TC1 - POST /balance` | `100` | `9,16 ms` |
| `TC2 - POST /transfer` | `300` | `6,10 ms` |
| `TC3 - POST /accounts/send` | `300` | `4,25 ms` |

### Análisis de Seguridad Dinámica (OWASP ZAP)

| Escaneo | Resultado (`FAIL / WARN / PASS`) | URLs analizadas (log) | Hallazgos de advertencia (`WARN`) |
|---|---|---|---|
| ZAP Baseline | `0 FAIL` / `8 WARN` / `60 PASS` | `5` | Falta cabecera anti-clickjacking, `X-Content-Type-Options`, `Content-Security-Policy (CSP)`, `Permissions-Policy`, `Cross-Origin-Embedder-Policy`, contenido cacheable, falta de tokens anti-CSRF y atributo HTML controlable por el usuario. |
| ZAP API Scan | `0 FAIL` / `3 WARN` / `118 PASS` | `41` (`8` importadas desde OpenAPI) | `Content-Type` inesperado, `X-Content-Type-Options` ausente y `Cross-Origin-Resource-Policy` ausente. |

Los reportes HTML agrupan endpoints distintos (4 en baseline y 27 en API scan), mientras que el log cuenta todas las URLs rastreadas durante la corrida (5 y 41). Ambos escaneos corren con `-I` para no tumbar el build por advertencias y apuntan siempre a la instancia efímera en `8082`, nunca al despliegue de `8081`. Las cabeceras de seguridad HTTP y los tokens anti-CSRF quedaron registrados como mejora pendiente en el **Issue #48** (etiqueta `Mejoras`).

### Limitaciones Conocidas

No se configuró la credencial `slack-webhook`, así que las notificaciones de Slack quedaron desactivadas durante el build #5.

### Comprobación en entorno Windows
Además de la ejecución principal en agente Linux (build #5), también se comprobó el pipeline en un entorno Windows para validar la rama `bat` del `Jenkinsfile` (incluyendo la configuración del scanner con ruta local a JDK 21) y la ejecución de las etapas/pruebas correspondientes sin errores bloqueantes.
![Pipeline de Jenkins en Windows](docs/img/jenkinsPipeline-Wind.png)
