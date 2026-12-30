#!/usr/bin/env python3
# Uso: python3 scripts/generar-datos-demo.py src/main/resources/data-sample.sql
"""Genera data-sample.sql: datos de demostración del Colegio Horizonte (ficticio)."""
import random, datetime as dt
random.seed(2026)
HASH = '$2a$10$EGeacvRGVeG2hy5P6knVOOwsIDz0iMGSoh8gSbQ7.w5H3MFFLZ2Bi'
Y = 2026
out = []
def w(s=''): out.append(s)
def q(v):
    if v is None: return 'NULL'
    if isinstance(v, bool): return 'true' if v else 'false'
    if isinstance(v, (int, float)): return f'{v:.2f}' if isinstance(v, float) else str(v)
    if isinstance(v, Raw): return v.s
    s = str(v)
    assert ';' not in s, s
    return "'" + s.replace("'", "''") + "'"
class Raw:
    def __init__(self, s): self.s = s
def ins(table, cols, rows):
    if not rows: return
    w(f"INSERT INTO {table} ({', '.join(cols)}) VALUES")
    w(',\n'.join('(' + ', '.join(q(v) for v in r) + ')' for r in rows) + ';')
    w()

w('-- =============================================================')
w('-- DATOS DE DEMOSTRACIÓN — Colegio Horizonte (colegio ficticio)')
w('-- Todas las personas, documentos y teléfonos son inventados.')
w('-- Contraseña de todos los usuarios: hesed2025')
w('-- Hash BCrypt (cost 10) de "hesed2025"')
w('-- Generado por scripts/generar-datos-demo.py: edita el script, no este archivo.')
w('-- =============================================================')
w()
w('-- ─── LIMPIAR (respeta FKs) ───────────────────────────────────')
for t in ['comprobantes','notificaciones','comunicados','eventos_calendario','anios_lectivos','mensajes','conversaciones','pagos',
          'horarios','asistencias','calificaciones','tareas','mensualidades','matriculas']:
    w(f'TRUNCATE TABLE {t:<18} RESTART IDENTITY CASCADE;')
w('TRUNCATE TABLE padre_estudiante;')
w('TRUNCATE TABLE curso_profesores;')
for t in ['cursos','estudiantes','padres','profesores','usuarios']:
    w(f'TRUNCATE TABLE {t:<18} RESTART IDENTITY CASCADE;')
w()

# ─── PERSONAS ───────────────────────────────────────────────────────
usuarios = []  # id, email, nombre, apellido, materno, rol
def usuario(email, nombre, ap, am, rol):
    uid = len(usuarios) + 1
    usuarios.append((uid, email, nombre, ap, am, rol))
    return uid

director = usuario('director@horizonte.demo', 'María', 'García', 'Lozano', 'DIRECTOR')

PROFES = [  # email, nombre, ap, am, especialidad (para mensajes)
    ('c.rodriguez@horizonte.demo', 'Carlos', 'Rodríguez', 'Vega'),
    ('a.torres@horizonte.demo', 'Ana', 'Torres', 'Ríos'),
    ('j.mendez@horizonte.demo', 'Juan', 'Méndez', 'Palomino'),
    ('r.salazar@horizonte.demo', 'Rosa', 'Salazar', 'Quispe'),
    ('l.huaman@horizonte.demo', 'Luis', 'Huamán', 'Cárdenas'),
    ('p.flores@horizonte.demo', 'Patricia', 'Flores', 'Medina'),
    ('m.chavez@horizonte.demo', 'Martín', 'Chávez', 'Rojas'),
    ('k.ramos@horizonte.demo', 'Karen', 'Ramos', 'Silva'),
]
profes = []  # (profesor_id, usuario_id, nombre)
for i, (e, n, a, m) in enumerate(PROFES, 1):
    profes.append((i, usuario(e, n, a, m, 'PROFESOR'), f'{n} {a}'))
P = {p[2].split()[0]: p[0] for p in profes}  # nombre -> profesor_id

# Familias: padre/madre (usuario PADRE) e hijos (nivel, grado, seccion, nombre, materno, nacimiento)
FAMILIAS = [
    ('r.perez', 'Roberto', 'Pérez', 'Huanca', 'Av. Los Álamos 234', [
        ('sofia.perez', 'Sofía', 'Vargas', 'PRIMARIA', 1, 'A', '2019-03-15'),
        ('diego.perez', 'Diego', 'Vargas', 'PRIMARIA', 3, 'A', '2017-07-22')]),
    ('l.vargas', 'Lucía', 'Vargas', 'Mamani', 'Jr. Las Rosas 456', [
        ('valentina.v', 'Valentina', 'López', 'SECUNDARIA', 1, 'A', '2013-11-05', 'López'),
        ('camila.v', 'Camila', 'López', 'INICIAL', 5, 'U', '2021-01-30', 'López')]),
    ('m.castro', 'Miguel', 'Castro', 'Quispe', 'Calle Progreso 789', [
        ('mateo.castro', 'Mateo', 'Flores', 'SECUNDARIA', 2, 'B', '2012-09-18'),
        ('isabella.c', 'Isabella', 'Flores', 'PRIMARIA', 5, 'A', '2015-04-12')]),
    ('g.rojas', 'Gabriela', 'Rojas', 'Paredes', 'Av. Universitaria 1520', [
        ('thiago.r', 'Thiago', 'Paredes', 'PRIMARIA', 2, 'A', '2018-06-03')]),
    ('j.quispe', 'Jorge', 'Quispe', 'Mendoza', 'Jr. Los Cedros 118', [
        ('luciana.q', 'Luciana', 'Salas', 'PRIMARIA', 4, 'B', '2016-02-27'),
        ('adrian.q', 'Adrián', 'Salas', 'SECUNDARIA', 3, 'A', '2011-10-09')]),
    ('c.mendoza', 'Carmen', 'Mendoza', 'Ccori', 'Av. Tupac Amaru 3401', [
        ('gael.m', 'Gael', 'Ccori', 'INICIAL', 4, 'U', '2022-05-14')]),
    ('f.torres', 'Fernando', 'Torres', 'Lazo', 'Calle Las Gardenias 77', [
        ('emma.t', 'Emma', 'Lazo', 'PRIMARIA', 6, 'A', '2014-08-21'),
        ('santiago.t', 'Santiago', 'Lazo', 'SECUNDARIA', 5, 'A', '2009-12-02')]),
    ('a.ramirez', 'Andrea', 'Ramírez', 'Soto', 'Jr. Huallaga 905', [
        ('mia.r', 'Mía', 'Soto', 'PRIMARIA', 1, 'B', '2019-09-10')]),
    ('o.campos', 'Óscar', 'Campos', 'Villena', 'Av. Naranjal 640', [
        ('nicolas.c', 'Nicolás', 'Villena', 'SECUNDARIA', 4, 'B', '2010-03-30'),
        ('renata.c', 'Renata', 'Villena', 'PRIMARIA', 3, 'B', '2017-01-19')]),
    ('s.navarro', 'Silvia', 'Navarro', 'Pinto', 'Calle Los Jazmines 212', [
        ('benjamin.n', 'Benjamín', 'Pinto', 'INICIAL', 3, 'U', '2023-02-08')]),
    ('h.aguilar', 'Hugo', 'Aguilar', 'Rivas', 'Av. Central 1188', [
        ('antonella.a', 'Antonella', 'Rivas', 'SECUNDARIA', 2, 'A', '2012-07-25'),
        ('joaquin.a', 'Joaquín', 'Rivas', 'PRIMARIA', 2, 'B', '2018-11-13')]),
    ('v.delgado', 'Verónica', 'Delgado', 'Ruiz', 'Jr. San Martín 330', [
        ('martina.d', 'Martina', 'Ruiz', 'PRIMARIA', 4, 'A', '2016-05-06')]),
]
# Alumnos que se muestran en la demo: Sofía con buenas notas, Diego algo más bajo
NIVEL_FIJO = {'sofia.perez': 16.8, 'diego.perez': 14.6}
padres, estudiantes, hijos_de = [], [], []
for fi, fam in enumerate(FAMILIAS, 1):
    pe, pn, pa, pm, direc, hijos = fam
    pu = usuario(f'{pe}@horizonte.demo', pn, pa, pm, 'PADRE')
    padres.append((fi, pu, f'4321{fi:04d}', f'987-222-{fi:03d}', pn, pa, pm, direc))
    for h in hijos:
        he, hn, hm, nivel, grado, sec, nac = h[:7]
        hu = usuario(f'{he}@horizonte.demo', hn, pa, hm, 'ESTUDIANTE')
        eid = len(estudiantes) + 1
        estudiantes.append(dict(id=eid, uid=hu, dni=f'7510{eid:04d}', nac=nac, grado=grado, sec=sec, nivel=nivel,
                                dir=direc, nombre=f'{hn} {pa}', familia=fi,
                                nivel_base=NIVEL_FIJO.get(he, random.uniform(11.5, 18.2))))
        hijos_de.append((fi, eid))

w('-- =============================================================')
w('-- USUARIOS  (password: hesed2025)')
w('-- =============================================================')
ins('usuarios', ['id','email','password','nombre','apellido','apellido_materno','rol','created_at'],
    [(u[0], u[1], HASH, u[2], u[3], u[4], u[5], Raw("'2026-02-01 08:00:00'")) for u in usuarios])
ins('profesores', ['id','usuario_id','telefono','activo'], [(p[0], p[1], f'987-111-{p[0]:03d}', True) for p in profes])
ins('padres', ['id','usuario_id','dni','telefono','activo'], [(p[0], p[1], p[2], p[3], True) for p in padres])
w('-- nivel: INICIAL (grado = edad: 3, 4 o 5 años) | PRIMARIA (1 a 6) | SECUNDARIA (1 a 5)')
ins('estudiantes', ['id','usuario_id','dni','fecha_nacimiento','grado','seccion','nivel','direccion'],
    [(e['id'], e['uid'], e['dni'], e['nac'], e['grado'], e['sec'], e['nivel'], e['dir']) for e in estudiantes])

# ─── CURSOS ─────────────────────────────────────────────────────────
CURSOS = [  # nombre, desc, nivel, grados, profesor
    ('Comunicación', 'Lenguaje oral, cuentos y primeros trazos', 'INICIAL', '3,4,5', 'Rosa'),
    ('Matemática', 'Número, forma, tamaño y espacio', 'INICIAL', '3,4,5', 'Rosa'),
    ('Personal Social', 'Convivencia, emociones y hábitos', 'INICIAL', '3,4,5', 'Karen'),
    ('Psicomotricidad', 'Movimiento, equilibrio y juego', 'INICIAL', '3,4,5', 'Martín'),
    ('Comunicación', 'Comprensión lectora y producción de textos', 'PRIMARIA', '1,2,3,4,5,6', 'Ana'),
    ('Matemática', 'Números, operaciones, geometría y problemas', 'PRIMARIA', '1,2,3,4,5,6', 'Carlos'),
    ('Ciencia y Tecnología', 'Seres vivos, materia, energía y experimentos', 'PRIMARIA', '1,2,3,4,5,6', 'Carlos'),
    ('Personal Social', 'Historia, geografía y ciudadanía', 'PRIMARIA', '1,2,3,4,5,6', 'Carlos'),
    ('Inglés', 'Vocabulario, conversación y lectura', 'PRIMARIA', '1,2,3,4,5,6', 'Patricia'),
    ('Educación Física', 'Deportes, juegos y vida saludable', 'PRIMARIA', '1,2,3,4,5,6', 'Martín'),
    ('Comunicación', 'Literatura, argumentación y redacción', 'SECUNDARIA', '1,2,3,4,5', 'Ana'),
    ('Matemática', 'Álgebra, geometría, estadística y funciones', 'SECUNDARIA', '1,2,3,4,5', 'Carlos'),
    ('Ciencia y Tecnología', 'Biología, química y física', 'SECUNDARIA', '1,2,3,4,5', 'Juan'),
    ('Ciencias Sociales', 'Historia del Perú y del mundo, economía', 'SECUNDARIA', '1,2,3,4,5', 'Luis'),
    ('Inglés', 'Comprensión y expresión en inglés', 'SECUNDARIA', '1,2,3,4,5', 'Patricia'),
    ('Educación Física', 'Deporte, salud y trabajo en equipo', 'SECUNDARIA', '1,2,3,4,5', 'Martín'),
    ('Desarrollo Personal y Ciudadanía', 'Identidad, convivencia y participación', 'SECUNDARIA', '1,2,3,4,5', 'Luis'),
]
cursos = [dict(id=i, nombre=c[0], desc=c[1], nivel=c[2], grados=c[3], prof=P[c[4]]) for i, c in enumerate(CURSOS, 1)]
w('-- =============================================================')
w('-- CURSOS Y DOCENTES')
w('-- =============================================================')
ins('cursos', ['id','nombre','descripcion','nivel','grados','seccion','activo','anio'],
    [(c['id'], c['nombre'], c['desc'], c['nivel'], c['grados'], None, True, Y) for c in cursos])
ins('curso_profesores', ['curso_id','profesor_id'], [(c['id'], c['prof']) for c in cursos])
ins('padre_estudiante', ['padre_id','estudiante_id'], hijos_de)
def cursos_de(e): return [c for c in cursos if c['nivel'] == e['nivel']]

# ─── AÑOS LECTIVOS ──────────────────────────────────────────────────
ins('anios_lectivos', ['anio','fecha_inicio','fecha_fin','estado','descripcion'], [
    (2026, '2026-03-09', '2026-12-18', 'ACTIVO', 'Año escolar 2026'),
    (2027, '2027-03-08', '2027-12-17', 'PLANIFICACION', 'Año escolar 2027: matrícula abierta desde enero')])

# ─── MATRÍCULAS Y PENSIONES ─────────────────────────────────────────
PENSION = {'INICIAL': 150.0, 'PRIMARIA': 180.0, 'SECUNDARIA': 200.0}
MESES = ['MARZO','ABRIL','MAYO','JUNIO','JULIO','AGOSTO','SEPTIEMBRE','OCTUBRE','NOVIEMBRE','DICIEMBRE']
# Situación por familia: al día, debe desde algún mes, o pagó diciembre y espera validación
DEUDA_DESDE = {2: 'NOVIEMBRE', 3: 'SEPTIEMBRE', 9: 'DICIEMBRE', 11: 'OCTUBRE'}
EN_REVISION = {1: ['diego.perez'], 5: None, 12: None}
matriculas, mensualidades, pagos = [], [], []
for e in estudiantes:
    dia = random.choice([10, 15, 20])
    mat_pagada = e['familia'] not in (11,)
    matriculas.append((e['id'], e['id'], Y, e['grado'], e['nivel'], 'ACTIVA', 'PAGADO' if mat_pagada else 'PENDIENTE',
                       200.0, PENSION[e['nivel']], dia, f'2026-02-{random.randint(2, 27):02d} {random.randint(8, 12):02d}:{random.choice(["00","15","30","45"])}:00'))
    if not mat_pagada:
        pagos.append((e['id'], 200.0, f'Matrícula {Y}', None, 'PENDIENTE', None))
    if mat_pagada:
        pagos.append((e['id'], 200.0, f'Matrícula {Y}', matriculas[-1][-1], 'PAGADO', random.choice(['Transferencia','Yape','Efectivo'])))
    desde = DEUDA_DESDE.get(e['familia'])
    for mi, mes in enumerate(MESES):
        mesnum = mi + 3
        venc = dt.date(Y, mesnum, dia)
        debe = desde is not None and mi >= MESES.index(desde)
        revision = mes == 'DICIEMBRE' and e['familia'] in EN_REVISION
        if mes == 'DICIEMBRE' and e['familia'] == 1 and e['dni'] != estudiantes[1]['dni']:
            # Sofía: diciembre aún por pagar, vence el 8 de enero
            mensualidades.append((e['id'], mes, Y, PENSION[e['nivel']], 'PENDIENTE', '2027-01-08', None, None, None))
            pagos.append((e['id'], PENSION[e['nivel']], f'Pensión Diciembre {Y}', None, 'PENDIENTE', None))
            continue
        if revision:
            fp = venc - dt.timedelta(days=random.randint(1, 4))
            mensualidades.append((e['id'], mes, Y, PENSION[e['nivel']], 'EN_REVISION', str(venc), None,
                                  f'OP-{random.randint(100000, 999999)}', None))
        elif debe:
            mensualidades.append((e['id'], mes, Y, PENSION[e['nivel']], 'PENDIENTE', str(venc), None, None, None))
            pagos.append((e['id'], PENSION[e['nivel']], f'Pensión {mes.capitalize()} {Y}', None,
                          'VENCIDO' if venc < dt.date(Y, 12, 15) else 'PENDIENTE', None))
        else:
            fp = venc - dt.timedelta(days=random.randint(0, 6))
            ts = f'{fp} {random.randint(8, 19):02d}:{random.choice(["05","20","40"])}:00'
            mensualidades.append((e['id'], mes, Y, PENSION[e['nivel']], 'PAGADO', str(venc), ts, None, None))
            pagos.append((e['id'], PENSION[e['nivel']], f'Pensión {mes.capitalize()} {Y}', ts, 'PAGADO',
                          random.choice(['Transferencia','Yape','Yape','Efectivo','Plin'])))
w('-- =============================================================')
w('-- MATRÍCULAS Y PENSIONES 2026 (marzo a diciembre)')
w('-- =============================================================')
ins('matriculas', ['id','estudiante_id','anio','grado','nivel','estado','estado_pago','monto_matricula','monto_mensualidad','dia_pago','fecha_creacion'], matriculas)
ins('mensualidades', ['matricula_id','mes','anio','monto','estado_pago','fecha_vencimiento','fecha_pago','nro_transaccion','comprobante_url'], mensualidades)
ins('pagos', ['estudiante_id','monto','concepto','fecha_pago','estado','metodo_pago'], pagos)

# ─── HORARIOS ───────────────────────────────────────────────────────
SALON = {'INICIAL': 'Aula Inicial', 'PRIMARIA': 'Aula 10', 'SECUNDARIA': 'Aula 20'}
horarios = []
for nivel in ['INICIAL','PRIMARIA','SECUNDARIA']:
    cs = [c for c in cursos if c['nivel'] == nivel]
    franjas = [('08:00','08:45'),('08:45','09:30'),('09:45','10:30'),('10:30','11:15'),('11:30','12:15'),('12:15','13:00')]
    k = 0
    for c in cs:
        for rep in range(2 if nivel != 'INICIAL' else 3):
            dia = (k % 5) + 1
            fr = franjas[(k // 5) % len(franjas)]
            k += 1
            salon = 'Lab. de Ciencias' if 'Ciencia' in c['nombre'] else ('Patio' if 'Física' in c['nombre'] or 'Psicomotr' in c['nombre'] else SALON[nivel] + str(c['id'] % 3 + 1))
            horarios.append((c['id'], dia, fr[0], fr[1], salon))
w('-- HORARIOS (dia: 1=Lun ... 5=Vie)')
ins('horarios', ['curso_id','dia','hora_inicio','hora_fin','salon'], horarios)

# ─── TAREAS, NOTAS Y ASISTENCIA ─────────────────────────────────────
BIMESTRES = [('2026-03-16','2026-05-08'),('2026-05-25','2026-07-17'),('2026-08-10','2026-10-09'),('2026-10-19','2026-12-11')]
TEMAS = {
    'Comunicación': ['Lectura del cuento y preguntas', 'Redacción de un texto descriptivo', 'Exposición oral', 'Ficha de comprensión lectora'],
    'Matemática': ['Ejercicios de operaciones combinadas', 'Problemas de fracciones', 'Geometría: áreas y perímetros', 'Estadística con gráficos'],
    'Ciencia y Tecnología': ['Maqueta del sistema solar', 'Informe del experimento', 'Ficha sobre los seres vivos', 'Proyecto de reciclaje'],
    'Personal Social': ['Línea de tiempo', 'Mapa del Perú', 'Álbum de mi familia', 'Afiche sobre convivencia'],
    'Inglés': ['Vocabulary practice', 'My daily routine', 'Reading comprehension', 'Short dialogue'],
    'Educación Física': ['Circuito de habilidades', 'Ficha de hábitos saludables', 'Juego en equipo', 'Prueba de resistencia'],
    'Ciencias Sociales': ['Ensayo sobre la independencia', 'Mapa conceptual de economía', 'Análisis de fuentes', 'Debate en clase'],
    'Desarrollo Personal y Ciudadanía': ['Proyecto de vida', 'Caso de convivencia', 'Derechos y deberes', 'Campaña escolar'],
    'Psicomotricidad': ['Circuito de equilibrio', 'Juego con pelotas', 'Baile grupal', 'Trazos en el patio'],
}
tareas = []
for c in cursos:
    temas = TEMAS.get(c['nombre'], ['Trabajo práctico'] * 4)
    for b, (ini, fin) in enumerate(BIMESTRES):
        d = dt.date.fromisoformat(fin) - dt.timedelta(days=random.randint(7, 20))
        tareas.append(dict(id=len(tareas) + 1, curso=c['id'], titulo=temas[b], fecha=d, b=b))
ins('tareas', ['id','curso_id','titulo','descripcion','fecha_entrega'],
    [(t['id'], t['curso'], t['titulo'], f'Entrega del {t["b"] + 1}.° bimestre. Revisa las indicaciones en clase.', f'{t["fecha"]} 23:59:00') for t in tareas])
OBS_BIEN = ['Excelente trabajo', 'Muy buen avance', 'Participa con entusiasmo', 'Trabajo ordenado y completo']
OBS_MAL = ['Debe reforzar en casa', 'Revisar procedimientos', 'Entregó incompleto', 'Necesita practicar más']
notas = []
def nota(base):
    return max(5, min(20, round(random.gauss(base, 1.8))))
for e in estudiantes:
    for c in cursos_de(e):
        base = e['nivel_base'] + random.uniform(-1.5, 1.5)
        for b, (ini, fin) in enumerate(BIMESTRES):
            base += random.uniform(-0.6, 0.9)
            t = next(t for t in tareas if t['curso'] == c['id'] and t['b'] == b)
            ex = nota(base); ta = nota(base + 0.5); pa = nota(base + 1)
            ini_d = dt.date.fromisoformat(ini)
            obs = (random.choice(OBS_BIEN) if ex >= 17 else random.choice(OBS_MAL) if ex <= 11 else None)
            notas.append((e['id'], c['id'], None, c['prof'], float(ex), 'EXAMEN', f'{dt.date.fromisoformat(fin) - dt.timedelta(days=3)} 09:00:00', obs))
            notas.append((e['id'], c['id'], t['id'], c['prof'], float(ta), 'TAREA', f'{t["fecha"] + dt.timedelta(days=2)} 10:00:00', None))
            notas.append((e['id'], c['id'], None, c['prof'], float(pa), 'PARTICIPACION', f'{ini_d + dt.timedelta(days=25)} 11:00:00', None))
w('-- =============================================================')
w('-- CALIFICACIONES (cuatro bimestres, escala de 0 a 20)')
w('-- =============================================================')
ins('calificaciones', ['estudiante_id','curso_id','tarea_id','profesor_id','valor','tipo','fecha','observaciones'], notas)

asis = []
inicio = dt.date(2026, 11, 2)
for e in estudiantes:
    falta_prob = 0.02 if e['nivel_base'] > 15 else 0.07
    for c in cursos_de(e):
        dias = sorted({h[1] for h in horarios if h[0] == c['id']})
        d = inicio
        while d <= dt.date(2026, 12, 18):
            if d.isoweekday() in dias:
                presente = random.random() > falta_prob
                obs = None if presente else random.choice(['Justificado por salud', 'Sin justificación', 'Justificado: cita médica'])
                asis.append((e['id'], c['id'], str(d), presente, obs))
            d += dt.timedelta(days=1)
w('-- ASISTENCIA (noviembre y diciembre)')
ins('asistencias', ['estudiante_id','curso_id','fecha','presente','observaciones'], asis)

# ─── COMUNICADOS, CALENDARIO Y NOTIFICACIONES ───────────────────────
w('-- =============================================================')
w('-- COMUNICADOS (con fechas relativas a hoy, para que se vean recientes)')
w('-- =============================================================')
ins('comunicados', ['titulo','contenido','tipo','audiencia','autor_id','autor_nombre','fecha_publicacion','activo','nivel','grado','seccion'], [
    ('Matrícula 2027 abierta', 'Desde el 5 de enero las familias pueden matricular a sus hijos para el año 2027. Quienes ya estudian con nosotros mantienen su usuario: solo se actualiza el grado. La matrícula se paga en secretaría o por transferencia.', 'CIRCULAR', 'PADRES', director, 'María García', Raw("NOW() - INTERVAL '1 day'"), True, None, None, None),
    ('Clausura del año escolar 2026', 'Gracias a todas las familias por acompañarnos este año. Las libretas del IV bimestre ya están disponibles en la intranet.', 'COMUNICADO', 'TODOS', director, 'María García', Raw("NOW() - INTERVAL '10 days'"), True, None, None, None),
    ('Recordatorio de pensión de diciembre', 'La pensión de diciembre vence según la fecha de cada matrícula. Pueden revisar su estado de cuenta en Pagos.', 'AVISO', 'PADRES', director, 'María García', Raw("NOW() - INTERVAL '6 days'"), True, None, None, None),
    ('Vacaciones útiles de verano', 'Talleres de enero y febrero: fútbol, natación, robótica e inglés. Inscripciones en secretaría hasta el 9 de enero.', 'COMUNICADO', 'TODOS', director, 'María García', Raw("NOW() - INTERVAL '3 days'"), True, None, None, None),
    ('Lista de útiles de 5.° de Secundaria', 'Ya está disponible la lista de útiles y libros para el año 2027. Promoción: reunión de padres el 15 de enero.', 'AVISO', 'PADRES', director, 'María García', Raw("NOW() - INTERVAL '2 days'"), True, 'SECUNDARIA', 5, None),
    ('Reunión de padres de Inicial', 'Los esperamos el sábado 10 de enero a las 10:00 en el patio para presentar a las maestras del 2027.', 'AVISO', 'PADRES', director, 'María García', Raw("NOW() - INTERVAL '4 days'"), True, 'INICIAL', None, None),
    ('Entrega de registros de notas', 'Docentes: el registro del IV bimestre debe estar completo en la intranet. La exportación para el SIAGIE se hará desde Reportes.', 'CIRCULAR', 'PROFESORES', director, 'María García', Raw("NOW() - INTERVAL '12 days'"), True, None, None, None),
    ('Feria de ciencias: ganadores', 'Felicitamos a los equipos de 5.° de Primaria y 2.° de Secundaria por sus proyectos de reciclaje y energía solar.', 'COMUNICADO', 'ESTUDIANTES', director, 'María García', Raw("NOW() - INTERVAL '20 days'"), True, None, None, None),
])
ins('eventos_calendario', ['titulo','descripcion','fecha_inicio','fecha_fin','color'], [
    ('Inicio de matrícula 2027', 'Matrícula y rematrícula en secretaría y en la intranet', '2027-01-05 08:00:00', '2027-02-27 17:00:00', '#047857'),
    ('Reunión de padres de Inicial', 'Presentación de maestras del 2027', '2027-01-10 10:00:00', '2027-01-10 12:00:00', '#0f766e'),
    ('Reunión de padres de 5.° de Secundaria', 'Viaje de promoción y lista de útiles', '2027-01-15 18:00:00', '2027-01-15 19:30:00', '#0f766e'),
    ('Vacaciones útiles', 'Talleres de verano', '2027-01-12 09:00:00', '2027-02-20 13:00:00', '#b45309'),
    ('Inicio de clases 2027', 'Primer día de clases', '2027-03-08 08:00:00', '2027-03-08 13:00:00', '#047857'),
    ('Clausura del año escolar 2026', 'Ceremonia en el patio central', '2026-12-18 09:00:00', '2026-12-18 12:00:00', '#047857'),
    ('Entrega de libretas IV bimestre', 'Las familias pueden verlas en la intranet', '2026-12-21 08:00:00', '2026-12-21 13:00:00', '#4b5563'),
    ('Feria de ciencias', 'Proyectos de Primaria y Secundaria', '2026-12-04 09:00:00', '2026-12-04 13:00:00', '#b45309'),
])
NOTIF = []
def n_(email, tipo, msg, horas, leida=False):
    uid = next(u[0] for u in usuarios if u[1] == email)
    NOTIF.append((uid, tipo, msg, leida, Raw(f"NOW() - INTERVAL '{horas} hours'"), None))
n_('director@horizonte.demo', 'PAGO', '3 familias enviaron comprobante de la pensión de diciembre y esperan validación', 3)
n_('director@horizonte.demo', 'AVISO', 'Hay pensiones cobradas sin boleta: revísalas en Boletas y facturas', 20)
n_('director@horizonte.demo', 'MATRICULA', 'Nueva solicitud de matrícula 2027 para 1.° de Primaria', 30, True)
n_('r.perez@horizonte.demo', 'PENSION', 'Recordatorio de pensión: la pensión de diciembre de Sofía vence el 8 de enero', 5)
n_('r.perez@horizonte.demo', 'AVISO', 'Nuevo aviso del colegio: Matrícula 2027 abierta', 24)
n_('r.perez@horizonte.demo', 'CALIFICACION', 'Nueva calificación registrada para Diego en Matemática', 70, True)
n_('sofia.perez@horizonte.demo', 'CALIFICACION', 'Ya están tus notas del IV bimestre', 48)
n_('sofia.perez@horizonte.demo', 'AVISO', 'Nuevo aviso del colegio: Vacaciones útiles de verano', 72, True)
n_('c.rodriguez@horizonte.demo', 'AVISO', 'Nuevo comunicado: Entrega de registros de notas', 50)
n_('c.rodriguez@horizonte.demo', 'MENSAJE', 'Lucía Vargas te envió un mensaje', 6)
ins('notificaciones', ['usuario_id','tipo','mensaje','leida','timestamp','datos'], NOTIF)

# ─── MENSAJES ───────────────────────────────────────────────────────
def uid(email): return next(u[0] for u in usuarios if u[1] == email)
CONV = [
    ('r.perez', 'a.torres', [('p', 'Buenos días, profesora Ana. ¿Cómo terminó Sofía en Comunicación?'), ('d', 'Hola Roberto, Sofía cerró el año muy bien. Lee con fluidez y redacta con orden. Para el verano le recomiendo seguir leyendo cuentos cortos.'), ('p', 'Qué buena noticia. Muchas gracias, profesora.')]),
    ('r.perez', 'c.rodriguez', [('p', 'Profesor Carlos, Diego dice que le cuestan las fracciones. ¿Qué podemos hacer en casa?'), ('d', 'Hola Roberto. Diego mejoró en el último bimestre. Le dejé fichas de práctica en Tareas para el verano, unos 15 minutos diarios bastan.'), ('p', 'Perfecto, las haremos juntos.')]),
    ('l.vargas', 'c.rodriguez', [('p', 'Profesor, Valentina tuvo dificultades en el último examen de Matemática.'), ('d', 'Hola Lucía. Sí, necesita reforzar ecuaciones. En enero hay talleres de nivelación gratuitos para los alumnos del colegio.'), ('p', 'Gracias, la inscribiré.')]),
    ('m.castro', 'j.mendez', [('p', 'Profesor Méndez, ¿cómo le fue a Isabella en la feria de ciencias?'), ('d', 'Hola Miguel, su equipo ganó el primer puesto de Primaria con el proyecto de reciclaje. Felicitaciones.')]),
    ('j.quispe', 'p.flores', [('p', 'Miss Patricia, ¿Adrián puede llevar inglés en verano?'), ('d', 'Claro, Jorge. El taller de inglés empieza el 12 de enero, los martes y jueves.')]),
]
convs, msgs = [], []
for ci, (pe, de, lineas) in enumerate(CONV, 1):
    pu, du = uid(pe + '@horizonte.demo'), uid(de + '@horizonte.demo')
    base_h = 24 * (ci + 1)
    convs.append((ci, pu, du, Raw(f"NOW() - INTERVAL '{base_h} hours'")))
    for li, (quien, texto) in enumerate(lineas):
        ultimo = li == len(lineas) - 1
        msgs.append((ci, pu if quien == 'p' else du, texto, Raw(f"NOW() - INTERVAL '{base_h - li * 2} hours'"), not ultimo))
w('-- CONVERSACIONES ENTRE FAMILIAS Y DOCENTES')
ins('conversaciones', ['id','participante1_id','participante2_id','creado_en'], convs)
ins('mensajes', ['conversacion_id','emisor_id','contenido','enviado_en','leido'], msgs)

# ─── COMPROBANTES SIMULADOS ─────────────────────────────────────────
# Boletas de las matrículas y de las pensiones pagadas hasta noviembre. Diciembre queda "por emitir".
AVISO = 'Comprobante de prueba: no se envió a SUNAT y no tiene valor tributario.'
comp = []
eventos = []
for i, m in enumerate(matriculas):
    if m[6] == 'PAGADO':
        eventos.append((m[10], 'MATRICULA', m[0], estudiantes[i], 200.0, f'Matrícula {Y}'))
mens_ids = {}
for idx, me in enumerate(mensualidades, 1):
    if me[4] == 'PAGADO' and me[1] != 'DICIEMBRE':
        e = estudiantes[me[0] - 1]
        eventos.append((me[6], 'PENSION', idx, e, me[3], f'Pensión de {me[1].capitalize()} {Y}'))
eventos.sort(key=lambda x: x[0])
nb = nf = 0
for ts, origen, oid, e, monto, concepto in eventos:
    pa = padres[e['familia'] - 1]
    factura = e['familia'] == 7 and origen == 'PENSION'  # el papá de Emma y Santiago pide factura de su empresa
    if factura:
        nf += 1; serie, num = 'F001', nf
        cliente = ('6', '20601234567', 'INVERSIONES TORRES LAZO S.A.C.', 'Calle Las Gardenias 77, Lima')
    else:
        nb += 1; serie, num = 'B001', nb
        cliente = ('1', pa[2], f'{pa[4]} {pa[5]} {pa[6]}'.upper(), pa[7])
    fecha = ts[:10]
    comp.append(('FACTURA' if factura else 'BOLETA', serie, num, fecha, origen, oid, e['id'], e['nombre'], cliente[0], cliente[1], cliente[2], cliente[3],
                 f'{pa[0] and next(u[1] for u in usuarios if u[0] == pa[1])}', f'{concepto} - {e["nombre"]}', float(monto), 'EXONERADO', 0.0,
                 'SIMULADO', 'SIMULADO', AVISO, None, 'director@horizonte.demo', f'{fecha} 17:00:00'))
# Una boleta anulada por error en el DNI, y su reemplazo correcto
k = next(i for i, c in enumerate(comp) if c[0] == 'BOLETA' and c[4] == 'PENSION' and c[3] >= '2026-11-01')
orig = comp[k]
nb += 1
anulada = list(orig); anulada[9] = '43219999'; anulada[17] = 'ANULADO'; anulada[20] = 'DNI del cliente equivocado'
comp[k] = tuple(anulada)
corr = list(orig); corr[1] = 'B001'; corr[2] = nb
comp.append(tuple(corr))
w('-- =============================================================')
w('-- BOLETAS Y FACTURAS (simuladas: no se enviaron a SUNAT)')
w('-- =============================================================')
ins('comprobantes', ['tipo','serie','numero','fecha_emision','origen_tipo','origen_id','estudiante_id','estudiante_nombre',
    'cliente_tipo_documento','cliente_numero_documento','cliente_nombre','cliente_direccion','cliente_email','descripcion','total',
    'afectacion_igv','igv','estado','proveedor','mensaje_sunat','motivo_anulacion','creado_por','creado_en'], comp)

w('-- ─── RESETEAR SECUENCIAS ─────────────────────────────────────')
for t in ['usuarios','profesores','padres','estudiantes','cursos','matriculas','mensualidades','horarios','tareas','calificaciones',
          'asistencias','pagos','conversaciones','mensajes','comunicados','eventos_calendario','anios_lectivos','notificaciones','comprobantes']:
    w(f"SELECT setval('{t}_id_seq', (SELECT COALESCE(MAX(id), 1) FROM {t}));")

import sys
open(sys.argv[1], 'w').write('\n'.join(out) + '\n')
print(len(usuarios), 'usuarios', len(estudiantes), 'alumnos', len(notas), 'notas', len(asis), 'asistencias', len(comp), 'comprobantes', len(mensualidades), 'pensiones')
