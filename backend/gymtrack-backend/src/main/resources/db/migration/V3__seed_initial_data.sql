INSERT INTO exercises (id, user_id, name, muscle_group, description, media_key)
VALUES ('11111111-1111-4111-8111-111111111101', NULL, 'Press de banca con barra', 'Pecho', 'Ejercicio compuesto de empuje horizontal en banco plano.', 'bench_press_barbell'),
       ('11111111-1111-4111-8111-111111111102', NULL, 'Press inclinado con mancuernas', 'Pecho', 'Trabajo de pectoral superior en banco inclinado.', 'incline_db_press'),
       ('11111111-1111-4111-8111-111111111103', NULL, 'Dominadas pronas', 'Espalda', 'Tracción vertical con peso corporal para dorsal ancho.', 'pull_ups'),
       ('11111111-1111-4111-8111-111111111104', NULL, 'Remo con barra', 'Espalda', 'Tracción horizontal para densidad de espalda.', 'barbell_row'),
       ('11111111-1111-4111-8111-111111111105', NULL, 'Sentadilla trasera con barra', 'Piernas', 'Básico de tren inferior con énfasis en cuádriceps.', 'back_squat'),
       ('11111111-1111-4111-8111-111111111106', NULL, 'Peso muerto rumano', 'Femoral', 'Bisagra de cadera enfocada en isquiotibiales y glúteo.', 'romanian_deadlift'),
       ('11111111-1111-4111-8111-111111111107', NULL, 'Press militar de pie', 'Hombros', 'Empuje vertical con barra para deltoides anterior y lateral.', 'overhead_press'),
       ('11111111-1111-4111-8111-111111111108', NULL, 'Elevaciones laterales con mancuernas', 'Hombros', 'Aislamiento para cabeza lateral del deltoides.', 'lateral_raises'),
       ('11111111-1111-4111-8111-111111111109', NULL, 'Curl de bíceps con barra', 'Bíceps', 'Flexión de codo para desarrollo de bíceps.', 'barbell_curl'),
       ('11111111-1111-4111-8111-111111111110', NULL, 'Extensión de tríceps en polea', 'Tríceps', 'Extensión de codo en cable para tríceps.', 'tricep_pushdown')
ON CONFLICT (id) DO NOTHING;