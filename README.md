# Futbol Pro Arena — Sistema de Gestión de Reservas de Canchas

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX 21** y **MySQL 8.4 (Docker)** para administrar clientes y reservas de canchas de **Futbolito** y **Fútbol 11**, aplicando Programación Orientada a Objetos, arquitectura MVC, patrón DAO/Repository y base de datos relacional normalizada en 3FN.

* **Repositorio GitHub:** `https://github.com/20fvlipe/FutbolProArena.git`

## Reglas de Negocio
* **Futbolito:** duración seleccionable de **60 min** (`$25.000`) u **80 min** (`$32.000`), superficie fija de **pasto sintético**, recargo nocturno desde 18:00 (`+$5.000`) y arriendo de petos de 0 a 14 (`$500` c/u).
* **Fútbol 11:** 4 categorías (**Infantil** 25+25m `$45.000`, **Juvenil** 30+30m `$50.000`, **Senior** 35+35m `$55.000`, **Adulta** 45+45m `$65.000`), superficie seleccionable (**Pasto sintético** `$0` / **Pasto natural** `+$10.000`), recargo nocturno (`+$12.000`), árbitro (`+$20.000`) y camarines de 0 a 2 (`$8.000` c/u).
* **Reglas transversales:** `10%` de descuento automático desde **3 reservas** por cliente, tolerancia de atraso de **10 minutos** sin extensión del término, control de solapamiento por cancha/fecha/bloque y flujo de estados `PENDIENTE → CONFIRMADA → EN_CURSO → FINALIZADA`.

## Ejecución
1. Levantar MySQL en Docker: `docker compose up -d`
2. Cargar esquema y datos (`sql/01_crear_futbolproarena.sql` y `sql/02_poblar_futbolproarena.sql`) en `futbol_pro_arena` (`127.0.0.1:3307`, usuario `futbol_app`, clave `FutbolProArena2026`).
3. Ejecutar desde IntelliJ con Maven (`javafx:run`) o ejecutando `cl.duoc.futbolproarena.App`.