# Modelo Entidad-Relación (MER) - GymFlow

## 1. Diagrama

```mermaid
erDiagram
    MEMBRESIAS ||--o{ SOCIOS : "es contratada por"
    SOCIOS ||--o{ PAGOS : "realiza"
    SOCIOS ||--o{ ASISTENCIAS : "registra"

    MEMBRESIAS {
        INT id_membresia PK
        VARCHAR tipo "MENSUAL | ANUAL"
        VARCHAR nombre
        DECIMAL precio_base
        VARCHAR descripcion
    }

    SOCIOS {
        INT id_socio PK
        VARCHAR rut UK
        VARCHAR nombres
        VARCHAR apellidos
        VARCHAR email
        VARCHAR telefono
        DATE fecha_nacimiento
        INT id_membresia FK
        DATE fecha_inicio
        VARCHAR estado "ACTIVO | INACTIVO | SUSPENDIDO"
    }

    ENTRENADORES {
        INT id_entrenador PK
        VARCHAR rut UK
        VARCHAR nombres
        VARCHAR apellidos
        VARCHAR especialidad
        VARCHAR email
        VARCHAR telefono
    }

    PAGOS {
        INT id_pago PK
        INT id_socio FK
        DECIMAL monto
        DATE fecha_pago
        VARCHAR metodo_pago "EFECTIVO | TARJETA | TRANSFERENCIA"
        VARCHAR estado "PAGADO | PENDIENTE | ANULADO"
    }

    ASISTENCIAS {
        INT id_asistencia PK
        INT id_socio FK
        DATE fecha
        TIME hora_entrada
    }
```

> `ENTRENADORES` es una entidad independiente: no participa en las relaciones de socios, pagos o asistencias. Se incluye en el modelo porque el gimnasio administra su equipo profesional.

## 2. Cardinalidades

| Relación | Cardinalidad | Regla de negocio |
|---|---|---|
| `MEMBRESIAS` → `SOCIOS` | 1 : N | Una membresía puede ser contratada por muchos socios; cada socio tiene un plan vigente. |
| `SOCIOS` → `PAGOS` | 1 : N | Un socio puede realizar muchos pagos; cada pago pertenece a un solo socio. |
| `SOCIOS` → `ASISTENCIAS` | 1 : N | Un socio puede registrar muchas asistencias; cada asistencia pertenece a un solo socio. |

## 3. Claves y restricciones

- `socios.rut` y `entrenadores.rut`: `UNIQUE`, además de validación de dígito verificador en Java.
- `socios.id_membresia`: `FOREIGN KEY` con `ON DELETE RESTRICT` (no se puede borrar un plan con socios asociados).
- `pagos.id_socio` y `asistencias.id_socio`: `FOREIGN KEY` con `ON DELETE CASCADE` (al eliminar un socio se eliminan sus movimientos).
- `CHECK` en `tipo`, `estado`, `metodo_pago` y montos positivos.
- Índices en apellidos, fechas de pago, estado de pago y fecha de asistencia.

## 4. Normalización (3FN)

### Primera Forma Normal (1FN)
Todos los atributos son atómicos: no hay listas ni grupos repetidos. Los datos de contacto, nombre y fechas se almacenan en columnas individuales.

### Segunda Forma Normal (2FN)
Todas las tablas usan una clave primaria simple (`id_*`). Cada atributo no clave depende completamente de esa clave. No existen claves compuestas con dependencias parciales.

### Tercera Forma Normal (3FN)
No hay dependencias transitivas:

- Los datos del plan (`tipo`, `nombre`, `precio_base`, `descripcion`) viven solo en `membresias`; `socios` únicamente guarda `id_membresia`.
- La **duración** no se almacena: se deriva del tipo de membresía en Java (`MembresiaMensual` = 30 días, `MembresiaAnual` = 365 días).
- La **fecha de vencimiento** no se almacena: se calcula como `fecha_inicio + duracionDias`.
- La **edad** no se almacena: se deriva de `fecha_nacimiento`.
- El **precio final** y el **precio mensual equivalente** no se almacenan: se calculan por polimorfismo.
- `pagos.monto` sí se almacena porque es el monto histórico efectivamente transado, no una copia del precio del plan (el precio puede cambiar con el tiempo).

## 5. Diccionario de datos

### `membresias`
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| `id_membresia` | INT | PK, AUTO_INCREMENT | Identificador del plan |
| `tipo` | VARCHAR(10) | NOT NULL, CHECK | `MENSUAL` o `ANUAL` |
| `nombre` | VARCHAR(80) | NOT NULL | Nombre comercial del plan |
| `precio_base` | DECIMAL(10,2) | NOT NULL, CHECK > 0 | Valor mensual base |
| `descripcion` | VARCHAR(255) | NULL | Descripción del plan |

### `socios`
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| `id_socio` | INT | PK, AUTO_INCREMENT | Identificador del socio |
| `rut` | VARCHAR(12) | NOT NULL, UNIQUE | RUT normalizado sin puntos |
| `nombres` | VARCHAR(60) | NOT NULL | Nombres |
| `apellidos` | VARCHAR(60) | NOT NULL | Apellidos |
| `email` | VARCHAR(100) | NULL | Correo electrónico |
| `telefono` | VARCHAR(20) | NULL | Teléfono de contacto |
| `fecha_nacimiento` | DATE | NULL | Fecha de nacimiento |
| `id_membresia` | INT | NOT NULL, FK | Plan contratado |
| `fecha_inicio` | DATE | NOT NULL | Inicio del plan |
| `estado` | VARCHAR(15) | NOT NULL, CHECK | `ACTIVO`, `INACTIVO`, `SUSPENDIDO` |

### `entrenadores`
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| `id_entrenador` | INT | PK, AUTO_INCREMENT | Identificador |
| `rut` | VARCHAR(12) | NOT NULL, UNIQUE | RUT normalizado |
| `nombres` | VARCHAR(60) | NOT NULL | Nombres |
| `apellidos` | VARCHAR(60) | NOT NULL | Apellidos |
| `especialidad` | VARCHAR(80) | NULL | Especialidad deportiva |
| `email` | VARCHAR(100) | NULL | Correo |
| `telefono` | VARCHAR(20) | NULL | Teléfono |

### `pagos`
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| `id_pago` | INT | PK, AUTO_INCREMENT | Identificador |
| `id_socio` | INT | NOT NULL, FK | Socio que paga |
| `monto` | DECIMAL(10,2) | NOT NULL, CHECK > 0 | Monto transado |
| `fecha_pago` | DATE | NOT NULL | Fecha del pago |
| `metodo_pago` | VARCHAR(15) | NOT NULL, CHECK | `EFECTIVO`, `TARJETA`, `TRANSFERENCIA` |
| `estado` | VARCHAR(15) | NOT NULL, CHECK | `PAGADO`, `PENDIENTE`, `ANULADO` |

### `asistencias`
| Columna | Tipo | Restricción | Descripción |
|---|---|---|---|
| `id_asistencia` | INT | PK, AUTO_INCREMENT | Identificador |
| `id_socio` | INT | NOT NULL, FK | Socio que asiste |
| `fecha` | DATE | NOT NULL | Fecha de ingreso |
| `hora_entrada` | TIME | NOT NULL | Hora de ingreso |

## 6. Script SQL

El script completo está en [`database/gimnasio_db.sql`](../database/gimnasio_db.sql) e incluye:

- `DROP DATABASE IF EXISTS` y `CREATE DATABASE`.
- Creación de tablas en orden de dependencias.
- Claves primarias, foráneas, `UNIQUE`, `CHECK` e índices.
- Datos de prueba con fechas relativas (`CURDATE()`), de modo que los reportes siempre tienen información vigente.
