import re
import math

def calculate_cuota(capital, plazo, tea=43.92):
    tem = math.pow(1 + (tea / 100.0), 1.0 / 12.0) - 1
    cuota = capital * (tem * math.pow(1 + tem, plazo)) / (math.pow(1 + tem, plazo) - 1)
    return round(cuota, 2)

with open('30 CASOS.md', 'r', encoding='utf-8') as f:
    text = f.read()

cases = []
current_case = {}
lines = text.split('\n')
for line in lines:
    if line.startswith('### Caso '):
        if current_case:
            cases.append(current_case)
        current_case = {'numero': line.replace('### Caso ', '').strip(), 'estado': 'enviado'}
    elif '* **Solicitante:**' in line:
        m = re.search(r'\*\*(?:Solicitante|Cliente):\*\* (.*?) \(Doc: (\d+), Tel: (\d+)\)', line)
        if m:
            full_name = m.group(1).strip()
            parts = full_name.split(' ')
            current_case['nombres'] = parts[0]
            current_case['apellidos'] = ' '.join(parts[1:])
            current_case['dni'] = m.group(2)
            current_case['telefono'] = m.group(3)
    elif '* **Solicitud:**' in line:
        m = re.search(r'S/ ([\d,.]+)\s*\|\s*(\d+) meses', line)
        if m:
            current_case['monto_solicitado'] = float(m.group(1).replace(',', '').rstrip('.'))
            current_case['plazo'] = int(m.group(2))
    elif '* **Evaluación:**' in line:
        current_case['evaluacion'] = line
    elif '* **Decisión:**' in line:
        if 'APROBADO' in line:
            current_case['estado'] = 'aprobado'
            m = re.search(r'Monto: S/ ([\d,.]+)', line)
            if m:
                current_case['monto_aprobado'] = float(m.group(1).replace(',', '').rstrip('.'))
        elif 'RECHAZADO' in line:
            current_case['estado'] = 'rechazado'
            current_case['monto_aprobado'] = 0.0
        elif 'CONDICIONADO' in line:
            current_case['estado'] = 'aprobado'
            m = re.search(r'Monto: S/ ([\d,.]+)', line)
            if m:
                current_case['monto_aprobado'] = float(m.group(1).replace(',', '').rstrip('.'))
if current_case:
    cases.append(current_case)

sql = """-- =====================================================================================
-- INSERCIÓN DIRECTA DE LOS 30 CASOS COMPLETOS (CRÉDITO EMPRESARIAL)
-- =====================================================================================
-- Al ejecutar este script en Supabase, los 30 clientes tendrán sus solicitudes 
-- ya registradas, evaluadas, aprobadas/rechazadas y con los préstamos generados.
-- NOTA: Requiere que ya hayas creado los usuarios y resuelto el ERROR 403 (columnas faltantes).

DO $$
DECLARE
    v_user_id UUID;
    v_asesor_id INT;
    v_solicitud_id INT;
BEGIN
    SELECT id INTO v_asesor_id FROM public.asesores_negocio LIMIT 1;
    IF v_asesor_id IS NULL THEN
        v_asesor_id := 1;
    END IF;

    -- Limpiamos primero por si acaso
    DELETE FROM public.notificaciones_cliente WHERE user_id IN (SELECT id FROM auth.users WHERE email LIKE '%@andino.com');
    DELETE FROM public.prestamos WHERE user_id IN (SELECT id FROM auth.users WHERE email LIKE '%@andino.com');
    DELETE FROM public.solicitudes_credito WHERE cliente_email LIKE '%@andino.com';

"""

for c in cases:
    dni = c.get('dni')
    nombres = c.get('nombres')
    apellidos = c.get('apellidos')
    telefono = c.get('telefono')
    monto_sol = c.get('monto_solicitado', 0)
    plazo = c.get('plazo', 12)
    estado = c.get('estado', 'pendiente')
    monto_apr = c.get('monto_aprobado', monto_sol)
    
    sql += f"    -- ================== CASO {c.get('numero')} ({nombres} {apellidos}) ==================\n"
    sql += f"    SELECT id INTO v_user_id FROM auth.users WHERE email = '{dni}@andino.com' LIMIT 1;\n"
    sql += f"    IF v_user_id IS NOT NULL THEN\n"
    sql += f"        INSERT INTO public.solicitudes_credito (cliente_dni, cliente_nombres, cliente_apellidos, cliente_telefono, cliente_email, cliente_user_id, monto_solicitado, plazo_meses, estado, monto_aprobado, asesor_campo_id) VALUES ('{dni}', '{nombres}', '{apellidos}', '{telefono}', '{dni}@andino.com', v_user_id, {monto_sol}, {plazo}, '{estado}', {monto_apr}, v_asesor_id) RETURNING id INTO v_solicitud_id;\n"
    
    if estado == 'aprobado':
        cuota = calculate_cuota(monto_apr, plazo)
        sql += f"        INSERT INTO public.prestamos (user_id, tipo, numero_enmascarado, capital_total, capital_pendiente, cuotas_total, cuota_numero, capital_cuota, intereses_cuota, seguros_cuota, fecha_limite) VALUES (v_user_id, 'Crédito Empresarial', 'PRE-****-{dni[-4:]}', {monto_apr}, {monto_apr}, {plazo}, 1, {round(cuota*0.7, 2)}, {round(cuota*0.3, 2)}, 0, CURRENT_DATE + interval '1 month');\n"
        sql += f"        INSERT INTO public.notificaciones_cliente (user_id, tipo, titulo, mensaje, monto, solicitud_id) VALUES (v_user_id, 'credito_aprobado', '¡Crédito aprobado!', 'Tu crédito ha sido desembolsado exitosamente.', {monto_apr}, v_solicitud_id);\n"
    elif estado == 'rechazado':
        sql += f"        INSERT INTO public.notificaciones_cliente (user_id, tipo, titulo, mensaje, monto, solicitud_id) VALUES (v_user_id, 'credito_rechazado', 'Crédito no aprobado', 'Lo sentimos, tu solicitud no pudo ser aprobada en esta ocasión.', 0, v_solicitud_id);\n"
        
    sql += f"    END IF;\n\n"

sql += "END;\n$$;\n"

with open('C:\\\\Users\\\\Usuario\\\\.gemini\\\\antigravity\\\\brain\\\\bc6491f9-7e45-4266-91ab-bd00af9707f7\\\\magia_30_casos.sql', 'w', encoding='utf-8') as f:
    f.write(sql)
print('Done!')
