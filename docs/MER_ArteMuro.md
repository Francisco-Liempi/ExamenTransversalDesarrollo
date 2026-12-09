# Modelo Entidad-Relación (MER) Normalizado · ArteMuro

## 1. Decisiones de diseño y normalización

El esquema relacional sigue la tercera forma normal (**3FN**) y utiliza la estrategia de **herencia por tabla de subtipo (Class Table Inheritance)** para representar la jerarquía `OrdenDecoracion` $\rightarrow$ (`Pintura`, `Vinilo`) sin columnas nulas ni pérdida de información:

1. **`clientes`**: almacena las entidades relacionadas (`ENT-XXXX`) de forma única. Su relación con `ordenes_decoracion` es **1:N** (`clientes.id` $\rightarrow$ `ordenes_decoracion.cliente_id`).
2. **`ordenes_decoracion`**: almacena los atributos comunes de toda solicitud (`codigo`, `tipo`, `descripcion`, `cantidad_sectores`, `estado`, `cliente_id`), garantizando unicidad global del código `MUR-XXXX` entre ambos subtipos y restricción de rango `1..100` para `cantidad_sectores`.
3. **`ordenes_pintura`**: almacena exclusivamente los atributos propios de `Pintura` (`metros_cuadrados` entre `1..500` y `superficie` en `{'lisa', 'rugosa'}`), compartiendo clave primaria con `ordenes_decoracion.id` (`PK + FK` con `ON DELETE CASCADE`).
4. **`ordenes_vinilo`**: almacena exclusivamente los atributos propios de `Vinilo` (`material` en `{'papel', 'PVC'}` y `acabado` en `{'mate', 'brillante'}`), compartiendo clave primaria con `ordenes_decoracion.id` (`PK + FK` con `ON DELETE CASCADE`).

---

## 2. Diagrama Entidad-Relación

```mermaid
erDiagram
    CLIENTES {
        INT id PK
        VARCHAR(10) codigo UK
        VARCHAR(120) nombre
        VARCHAR(120) correo
    }

    ORDENES_DECORACION {
        INT id PK
        VARCHAR(10) codigo UK
        ENUM tipo
        VARCHAR(255) descripcion
        INT cantidad_sectores
        ENUM estado
        INT cliente_id FK
    }

    ORDENES_PINTURA {
        INT orden_id PK, FK
        INT metros_cuadrados
        ENUM superficie
    }

    ORDENES_VINILO {
        INT orden_id PK, FK
        ENUM material
        ENUM acabado
    }

    CLIENTES ||--o{ ORDENES_DECORACION : "solicita (1:N)"
    ORDENES_DECORACION ||--o| ORDENES_PINTURA : "es de tipo Pintura"
    ORDENES_DECORACION ||--o| ORDENES_VINILO : "es de tipo Vinilo"
```

---

## 3. Reglas de integridad implementadas

| Tabla | Restricción | Detalle |
| :--- | :--- | :--- |
| `clientes` | `PK (id)` / `UK (codigo)` | Código único `ENT-[0-9]{4}` |
| `ordenes_decoracion` | `PK (id)` / `UK (codigo)` | Código único `MUR-[0-9]{4}` entre todos los tipos |
| `ordenes_decoracion` | `FK (cliente_id)` | Referencia obligatoria a `clientes(id)`, `ON UPDATE CASCADE`, `ON DELETE RESTRICT` |
| `ordenes_decoracion` | `CHECK` | `cantidad_sectores BETWEEN 1 AND 100` |
| `ordenes_pintura` | `PK/FK (orden_id)` | Referencia 1:0..1 a `ordenes_decoracion(id)`, `ON DELETE CASCADE` |
| `ordenes_pintura` | `CHECK` | `metros_cuadrados BETWEEN 1 AND 500` |
| `ordenes_vinilo` | `PK/FK (orden_id)` | Referencia 1:0..1 a `ordenes_decoracion(id)`, `ON DELETE CASCADE` |
