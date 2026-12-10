SET NAMES utf8mb4;
USE futbol_pro_arena;

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
                                                         ('18452310-4', 'Matías Rojas Valdés', '981234501'),
                                                         ('19874221-K', 'Camila Soto Herrera', '974568920'),
                                                         ('17630915-2', 'Diego Paredes Muñoz', '962341189');

INSERT INTO reserva (codigo, rut_cliente, tipo_reserva, nombre_equipo, fecha_partido, hora_inicio, horario, numero_cancha, estado) VALUES
                                                                                                                                       ('RES-0001', '18452310-4', 'FUTBOLITO', 'Los Galácticos FC',     '2026-12-08', '16:00:00', 'DIURNO',   1, 'CONFIRMADA'),
                                                                                                                                       ('RES-0002', '18452310-4', 'FUTBOLITO', 'Deportivo Barrio Alto', '2026-12-10', '20:00:00', 'NOCTURNO', 2, 'PENDIENTE'),
                                                                                                                                       ('RES-0003', '18452310-4', 'FUTBOL11',  'Real Cordillera',       '2026-12-12', '19:00:00', 'NOCTURNO', 7, 'CONFIRMADA'),
                                                                                                                                       ('RES-0004', '19874221-K', 'FUTBOL11',  'Atlético Sur',          '2026-12-13', '11:00:00', 'DIURNO',   8, 'EN_CURSO'),
                                                                                                                                       ('RES-0005', '17630915-2', 'FUTBOLITO', 'Inter Maipo',           '2026-12-14', '21:00:00', 'NOCTURNO', 3, 'FINALIZADA');

INSERT INTO reserva_futbolito (codigo_reserva, duracion_minutos, cantidad_petos) VALUES
                                                                                     ('RES-0001', 60, 10),
                                                                                     ('RES-0002', 80, 14),
                                                                                     ('RES-0005', 60,  0);

INSERT INTO reserva_futbol11 (codigo_reserva, categoria, tipo_superficie, incluye_arbitro, cantidad_camarines) VALUES
                                                                                                                   ('RES-0003', 'ADULTA',  'PASTO_NATURAL',   TRUE,  2),
                                                                                                                   ('RES-0004', 'JUVENIL', 'PASTO_SINTETICO', FALSE, 1);