# Documentación Técnica

## Plataforma de Crowdlending P2P — Monolito Modular con DDD

---

## 1. Visión del Producto

Plataforma **Fintech Peer-to-Peer (P2P)** que conecta **Solicitantes (Borrowers)** que necesitan financiamiento con **Inversionistas (Investors)** que buscan rentabilidad, permitiendo que múltiples inversores financien parcialmente un préstamo hasta completar el monto solicitado.

### 🎯 Objetivo del Proyecto

Demostrar la construcción de un sistema financiero **robusto**, **consistente** y **escalable**, priorizando:

* Integridad del dinero
* Concurrencia controlada
* Separación estricta de dominios
* Diseño orientado a negocio (DDD)

### 🔍 Diferenciador Técnico

Este proyecto no es un CRUD ni un monolito desordenado.
Implementa una arquitectura de **Monolito Modular Sincrónico** basada en **Domain-Driven Design (DDD)**, logrando aislamiento lógico similar a microservicios, pero con menor complejidad operativa.

---

## 2. Arquitectura del Sistema

### 2.1 Estilo Arquitectónico

* **Patrón:** Monolito Modular Sincrónico
* **Principio:** *Separación Lógica, Unidad Física*
* **Despliegue:** Un solo proceso Java (`.jar`)
* **Comunicación entre módulos:** Síncrona, exclusivamente a través de **interfaces públicas (Facades / Application Services)**

### 📌 Regla de Oro

> Un módulo **nunca** accede directamente a las entidades, repositorios o tablas de otro módulo.
> La interacción se realiza únicamente a través de contratos bien definidos.

---

### 2.2 Stack Tecnológico

* **Backend:** Java 21, Spring Boot 3
* **Persistencia:** PostgreSQL
* **Diseño de BD:** Multi-schema (aislamiento lógico)
* **Migraciones:** Flyway
* **Arquitectura:** Domain-Driven Design (DDD)
* **Testing de arquitectura:** ArchUnit
* **Seguridad:** JWT
* **Frontend:** React + TypeScript (SPA)
* **Infraestructura:** Docker Compose (Backend + DB)

---

## 3. Bounded Contexts (Módulos del Dominio)

El sistema se divide en **tres dominios independientes**, cada uno con su propio modelo, reglas e invariantes.

---

### 📦 Módulo `Auth` — Identidad y Acceso

**Responsabilidad:** Autenticación y autorización.

* **Funcionalidades:**

    * Registro
    * Login
    * Emisión y validación de JWT
* **Entidades:** `User`, `Role`
* **Schema BD:** `auth_schema`
* **Límite del dominio:**

    * Los demás módulos solo conocen el `userId`
    * No acceden a tablas ni entidades de autenticación

---

### 📦 Módulo `Wallet` — Ledger Financiero (Core del Sistema)

**Responsabilidad:** Custodiar y mover el dinero.
Es el **corazón bancario** de la plataforma.

* **Funcionalidades:**

    * Recarga de saldo
    * Congelamiento de fondos (hold)
    * Transferencias internas
    * Retiro de fondos
* **Entidades principales:**

    * `Account` (saldo, versión)
    * `Transaction` (registro inmutable)
* **Schema BD:** `wallet_schema`

#### Patrones y reglas clave

* **Ledger inmutable:** Las transacciones nunca se modifican ni eliminan
* **Optimistic Locking:** Uso de `@Version` para evitar doble gasto
* **ACID:** Operaciones financieras atómicas
* **Único punto de verdad:** Ningún otro módulo puede modificar saldos

---

### 📦 Módulo `Lending` — Marketplace de Préstamos

**Responsabilidad:** Gestionar préstamos e inversiones.

* **Funcionalidades:**

    * Crear solicitudes de préstamo
    * Listar oportunidades de inversión
    * Invertir parcialmente en préstamos
    * Calcular progreso de fondeo
* **Entidades:**

    * `Loan`
    * `Investment`
* **Schema BD:** `lending_schema`
* **Límite del dominio:**

    * No toca dinero directamente
    * Solicita movimientos financieros a través de `WalletFacade`

---

## 4. Invariantes del Dominio (Reglas de Negocio Críticas)

Estas reglas **nunca pueden romperse**:

### Wallet

* Un `Account` nunca puede tener saldo negativo
* Una `Transaction` es inmutable
* El saldo es la suma de todas las transacciones válidas

### Lending

* Un `Loan` en estado `FULLY_FUNDED` no acepta nuevas inversiones
* El total invertido nunca supera el monto solicitado
* Una inversión solo se registra si los fondos fueron congelados exitosamente

---

## 5. Diseño de Base de Datos (Multi-Schema)

La base de datos `crowdlending_db` está dividida por esquemas:

| Esquema        | Tabla        | Descripción             |
| -------------- | ------------ | ----------------------- |
| auth_schema    | users        | Usuarios y roles        |
| wallet_schema  | accounts     | Saldo y versión         |
| wallet_schema  | transactions | Ledger de movimientos   |
| lending_schema | loans        | Solicitudes de préstamo |
| lending_schema | investments  | Inversiones por usuario |

📌 **No existen Foreign Keys entre esquemas.**
La integridad es **lógica**, gestionada por el dominio.

---

## 6. Flujos Críticos

### Caso A — Invertir en un Préstamo

1. Usuario envía inversión
2. Lending valida estado del préstamo
3. Lending llama a `walletFacade.freezeFunds(userId, amount)`
4. Wallet:

    * Valida saldo
    * Congela fondos
    * Registra transacción `INVESTMENT_HOLD`
5. Lending:

    * Registra inversión
    * Actualiza progreso
    * Cambia estado si llega al 100%

---

### Caso B — Desembolso del Préstamo

1. Lending detecta préstamo `FULLY_FUNDED`
2. Solicita transferencia al Wallet
3. Wallet:

    * Transfiere fondos al borrower
    * Registra transacciones de crédito

---

## 7. Manejo de Concurrencia y Errores

* **Optimistic Locking** en `Account` y `Loan`
* Retry controlado ante `OptimisticLockException`
* Prevención de race conditions en inversiones concurrentes
* Mensajes de error claros al frontend

---

## 8. Seguridad

* Autenticación basada en JWT
* Roles: `INVESTOR`, `BORROWER`
* Protección de endpoints financieros
* Validación de identidad en cada operación crítica

---

## 9. Fuera de Alcance (No-Goals)

Este proyecto **NO** incluye:

* Dinero real
* Pasarelas de pago reales
* KYC / Regulación financiera
* Intereses ni cronogramas de pago

---

## 10. Estructura de Carpetas (DDD)

```text
src/main/java/com/amner/crowdlending/
├── shared/
├── modules/
│   ├── auth/
│   │   ├── api/
│   │   ├── application/
│   │   ├── domain/
│   │   └── infrastructure/
│   ├── wallet/
│   │   ├── api/
│   │   ├── application/
│   │   ├── domain/
│   │   └── infrastructure/
│   └── lending/
│       ├── api/
│       ├── application/
│       ├── domain/
│       └── infrastructure/
└── CrowdlendingApplication.java
```

---

## 11. Roadmap Futuro

* Cálculo de intereses
* Cronograma de pagos
* Eventos asíncronos
* Auditoría avanzada
* Extracción del Wallet como microservicio

---

## 12. Plan de Trabajo

1. **Cimientos:** Infraestructura y arquitectura
2. **Wallet:** Dinero y concurrencia
3. **Lending:** Negocio
4. **Frontend:** Visualización

---
