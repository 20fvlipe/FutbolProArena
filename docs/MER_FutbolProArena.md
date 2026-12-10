# Modelo Entidad-Relación (MER) — Futbol Pro Arena

```mermaid
erDiagram
    CLIENTE ||--o{ RESERVA : "realiza (1:N, ON DELETE CASCADE)"
    RESERVA ||--o| RESERVA_FUTBOLITO : "especializa (1:0..1)"
    RESERVA ||--o| RESERVA_FUTBOL11 : "especializa (1:0..1)"

    CLIENTE {
        varchar(10) rut PK
        varchar(60) nombre_completo
        char(9) telefono
    }

    RESERVA {
        varchar(8) codigo PK
        varchar(10) rut_cliente FK
        enum tipo_reserva
        varchar(40) nombre_equipo
        date fecha_partido
        time hora_inicio
        enum horario
        int numero_cancha
        enum estado
    }

    RESERVA_FUTBOLITO {
        varchar(8) codigo_reserva PK, FK
        int duracion_minutos
        int cantidad_petos
    }

    RESERVA_FUTBOL11 {
        varchar(8) codigo_reserva PK, FK
        enum categoria
        enum tipo_superficie
        boolean incluye_arbitro
        int cantidad_camarines
    }
```

## Normalización Aplicada (1FN, 2FN y 3FN)

* **1FN:** Todos los atributos son atómicos y cada tabla posee clave primaria definida.
* **2FN:** Todos los atributos no clave dependen íntegramente de la clave primaria de su tabla.
* **3FN:** Sin dependencias transitivas ni columnas redundantes o nulas:
    * Los datos del cliente viven únicamente en `CLIENTE`, enlazados por `rut_cliente` en `RESERVA`.
    * La especialización `1:0..1` separa atributos exclusivos de `RESERVA_FUTBOLITO` y `RESERVA_FUTBOL11`.
    * En `RESERVA_FUTBOLITO` no se guarda `tipo_superficie` porque todas sus canchas son de pasto sintético por regla de negocio; en `RESERVA_FUTBOL11` sí se guarda porque se elige entre sintético y natural.
    * En `RESERVA_FUTBOL11` no se guarda duración porque depende funcionalmente de `categoria`.
    * Hora de término, tolerancia de 10 minutos, subtotal, descuento frecuente (10% desde 3 reservas) y total se calculan polimórficamente en Java.