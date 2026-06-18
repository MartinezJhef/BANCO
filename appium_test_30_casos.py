import os
import re
import time
import base64
from appium import webdriver as appium_webdriver
from appium.options.android import UiAutomator2Options
from appium.webdriver.common.appiumby import AppiumBy

from selenium import webdriver as selenium_webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.chrome.options import Options as ChromeOptions
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC

# ==============================================================================
# CONFIGURACIÓN
# ==============================================================================
# Rutas relativas y absolutas
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
CASES_FILE = os.path.join(BASE_DIR, "30 CASOS.md")
VIDEO_DIR = os.path.join(BASE_DIR, "30 CASOS VIDEOS")

# Configuraciones de Apps Móviles (Flutter)
APP_CLIENTES_PACKAGE = "com.example.appbanco_s8"
APP_CLIENTES_ACTIVITY = ".ui.screens.SplashActivity"
APP_VENTAS_PACKAGE = "com.example.appbanco_s8.fuerzaventas"
APP_VENTAS_ACTIVITY = ".ui.screens.SplashActivity"

# Configuración Web (Comité / Núcleo)
URL_WEB_COMITE = "http://localhost:8000" # TODO: Cambiar por la URL real de tu Web
USUARIO_WEB = "admin_comite"
CLAVE_WEB = "admin123"

# Crear carpeta de videos si no existe
if not os.path.exists(VIDEO_DIR):
    os.makedirs(VIDEO_DIR)

# ==============================================================================
# PARSER DEL ARCHIVO MARKDOWN
# ==============================================================================
def parsear_casos(filepath):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()

    casos = []
    pattern_caso = re.compile(r'### Caso (\d+)\n\*\s\*\*Solicitante:\*\*\s(.*?)\s\(Doc:\s(\d+),\sTel:\s(\d+)\)\n\*\s\*\*Negocio:\*\*\s(.*?)\s\((.*?),\s(\d+)\smeses\)\.\sIngresos:\sS/\s([\d,.]+)\s\|\sGastos:\sS/\s([\d,.]+)\n\*\s\*\*Solicitud:\*\*\sS/\s([\d,.]+)\s\|\s(\d+)\smeses\s\|\sTEA\s(.*?)\s\|\sGarantía:\s(.*?)\s\|\sDestino:\s(.*?)\.\s\(Cuota.*?\n\*\s\*\*Asignación:\*\*\s(.*?)\.\sVisita:\s(.*?)\s\(lat\s(.*?),\slng\s(.*?)\)\.\n\*\s\*\*Evaluación:\*\*\sPre-evaluación\s(.*?)\.\sBuró\s(.*?)\.\n\*\s\*\*Decisión:\*\*\s\*\*(.*?)\*\*', re.DOTALL)

    matches = pattern_caso.findall(content)
    for m in matches:
        caso = {
            "id": m[0],
            "cliente_nombre": m[1],
            "documento": m[2],
            "monto_solicitado": m[9].replace(',', ''),
            "plazo_meses": m[10],
            "destino": m[13],
            "latitud": m[16],
            "longitud": m[17],
            "buro_info": m[19],
            "decision": m[20]
        }
        casos.append(caso)
    return casos

# ==============================================================================
# HELPERS
# ==============================================================================
def wait_and_click_mobile(driver, by, value, timeout=10):
    element = WebDriverWait(driver, timeout).until(EC.element_to_be_clickable((by, value)))
    element.click()

def wait_and_send_keys_mobile(driver, by, value, text, timeout=10):
    element = WebDriverWait(driver, timeout).until(EC.presence_of_element_located((by, value)))
    element.clear()
    element.send_keys(text)

def wait_and_click_web(driver, by, value, timeout=10):
    element = WebDriverWait(driver, timeout).until(EC.element_to_be_clickable((by, value)))
    element.click()

def wait_and_send_keys_web(driver, by, value, text, timeout=10):
    element = WebDriverWait(driver, timeout).until(EC.presence_of_element_located((by, value)))
    element.clear()
    element.send_keys(text)

# ==============================================================================
# FLUJOS
# ==============================================================================
def handle_permissions(driver):
    try:
        wait_and_click_mobile(driver, AppiumBy.XPATH, "//*[@text='Aceptar']", timeout=3)
    except:
        pass
    try:
        wait_and_click_mobile(driver, AppiumBy.XPATH, "//*[contains(@text, 'uso de la app') or contains(@text, 'Allow') or contains(@text, 'Permitir')]", timeout=2)
    except:
        pass

def flujo_app_clientes(driver, caso):
    """Fase 1: App Móvil Clientes (Solicitud)"""
    print(f"[{caso['id']}] (1/3) App Clientes: Ingresando solicitud...")
    handle_permissions(driver)
    
    # Llenar tarjeta y documento
    edit_texts = WebDriverWait(driver, 10).until(EC.presence_of_all_elements_located((AppiumBy.CLASS_NAME, "android.widget.EditText")))
    if len(edit_texts) >= 2:
        edit_texts[0].click()
        edit_texts[0].clear()
        edit_texts[0].send_keys("1111222233334444")
        try: driver.hide_keyboard()
        except: pass
        
        edit_texts[1].click()
        edit_texts[1].clear()
        edit_texts[1].send_keys(caso['documento'])
        try: driver.hide_keyboard()
        except: pass
        
    wait_and_click_mobile(driver, AppiumBy.XPATH, "//*[contains(@text, 'Continuar')]")

    # Pantalla préstamos -> click en el FAB
    time.sleep(3)
    wait_and_click_mobile(driver, AppiumBy.CLASS_NAME, "android.widget.Button")
    time.sleep(2)
    
    # Llenar formulario de solicitud
    fields = WebDriverWait(driver, 10).until(EC.presence_of_all_elements_located((AppiumBy.CLASS_NAME, "android.widget.EditText")))
    if len(fields) >= 8:
        fields[3].click()
        fields[3].clear()
        fields[3].send_keys(caso['monto_solicitado'])
        try: driver.hide_keyboard()
        except: pass
        fields[4].click()
        fields[4].clear()
        fields[4].send_keys(caso['plazo_meses'])
        try: driver.hide_keyboard()
        except: pass
        fields[5].click()
        fields[5].clear()
        fields[5].send_keys(caso['destino'])
        try: driver.hide_keyboard()
        except: pass
        fields[6].click()
        fields[6].clear()
        fields[6].send_keys("5000")
        try: driver.hide_keyboard()
        except: pass
        fields[7].click()
        fields[7].clear()
        fields[7].send_keys("1000")
        try: driver.hide_keyboard()
        except: pass

    wait_and_click_mobile(driver, AppiumBy.XPATH, "//*[contains(@text, 'Enviar Solicitud') or contains(@text, 'Enviar')]")
    time.sleep(2)

def flujo_app_ventas(driver, caso):
    """Fase 3: App Móvil Asesor (Evaluación en campo)"""
    print(f"[{caso['id']}] (2/3) App Fuerza Ventas: Evaluando en campo...")
    handle_permissions(driver)
    
    try:
        edit_texts = WebDriverWait(driver, 10).until(EC.presence_of_all_elements_located((AppiumBy.CLASS_NAME, "android.widget.EditText")))
        if len(edit_texts) >= 2:
            edit_texts[0].click()
            edit_texts[0].clear()
            edit_texts[0].send_keys("ASESOR01")
            try: driver.hide_keyboard()
            except: pass
            
            edit_texts[1].click()
            edit_texts[1].clear()
            edit_texts[1].send_keys("123456")
            try: driver.hide_keyboard()
            except: pass

        wait_and_click_mobile(driver, AppiumBy.XPATH, "//*[contains(@text, 'Continuar')]")
        time.sleep(3)
        
        # Iniciar ficha del cliente
        wait_and_click_mobile(driver, AppiumBy.XPATH, "//*[contains(@text, 'Iniciar ficha')]")
        time.sleep(3)
        
        # Llenamos cualquier campo de texto (Observaciones, Monto Propuesto) con valores genéricos
        edit_texts_ficha = driver.find_elements(AppiumBy.CLASS_NAME, "android.widget.EditText")
        for field in edit_texts_ficha:
            try:
                field.click()
                field.clear()
                field.send_keys("Todo conforme")
                driver.hide_keyboard()
            except: pass

        try:
            driver.swipe(500, 1500, 500, 500)
            driver.swipe(500, 1500, 500, 500)
        except: pass

        try:
            wait_and_click_mobile(driver, AppiumBy.XPATH, "//*[contains(@text, 'Enviar al comit') or contains(@text, 'Confirmar')]", timeout=5)
        except: pass
            
    except Exception as e:
        print(f"Error en flujo_app_ventas: {e}")

    time.sleep(2)
    return True

def flujo_web_comite(driver, caso):
    """Fase 3: Aplicativo Web (Comité y Núcleo / Desembolso)"""
    print(f"[{caso['id']}] (3/3) App Web (Comité): Decidiendo y desembolsando...")
    
    driver.get(URL_WEB_COMITE)
    
    # 1. Login Web (Según App.jsx)
    wait_and_send_keys_web(driver, By.XPATH, "//input[@type='email']", USUARIO_WEB)
    wait_and_send_keys_web(driver, By.XPATH, "//input[@type='password']", CLAVE_WEB)
    wait_and_click_web(driver, By.XPATH, "//button[@type='submit']")
    
    # 2. Navegar a Solicitudes
    wait_and_click_web(driver, By.XPATH, "//div[contains(@class, 'nav-item') and contains(., 'Solicitudes')]")
    time.sleep(1) # Esperar a que cargue la tabla
    
    # 3. Registrar Decisión
    if caso['decision'] == 'APROBADO':
        # Click en el botón Aprobar de la fila del cliente
        wait_and_click_web(driver, By.XPATH, f"//tr[td[contains(., '{caso['documento']}')]]//button[contains(@class, 'sol-action-btn--approve')]")
        # Ingresar monto y confirmar en modal
        wait_and_send_keys_web(driver, By.XPATH, "//input[@type='number']", caso['monto_solicitado'])
        wait_and_click_web(driver, By.XPATH, "//button[contains(@class, 'btn-modal--approve')]")
        
    elif caso['decision'] == 'CONDICIONADO':
        wait_and_click_web(driver, By.XPATH, f"//tr[td[contains(., '{caso['documento']}')]]//button[contains(@class, 'sol-action-btn--approve')]")
        # Aprobamos un monto menor arbitrario por el momento
        wait_and_send_keys_web(driver, By.XPATH, "//input[@type='number']", str(int(float(caso['monto_solicitado']) * 0.8))) 
        wait_and_click_web(driver, By.XPATH, "//button[contains(@class, 'btn-modal--approve')]")
        
    elif caso['decision'] == 'RECHAZADO':
        wait_and_click_web(driver, By.XPATH, f"//tr[td[contains(., '{caso['documento']}')]]//button[contains(@class, 'sol-action-btn--reject')]")
        wait_and_send_keys_web(driver, By.XPATH, "//textarea[contains(@class, 'sol-textarea')]", "Rechazado por evaluación crediticia")
        wait_and_click_web(driver, By.XPATH, "//button[contains(@class, 'btn-modal--reject')]")

    time.sleep(2)

# ==============================================================================
# MOTOR PRINCIPAL
# ==============================================================================
def ejecutar_casos():
    casos = parsear_casos(CASES_FILE)
    print(f"Se encontraron {len(casos)} casos en el archivo.")

    # 1. Preparar Appium (Driver Mobile)
    options_mobile = UiAutomator2Options()
    options_mobile.platform_name = "Android"
    options_mobile.automation_name = "UiAutomator2"
    options_mobile.no_reset = True
    driver_mobile = appium_webdriver.Remote("http://127.0.0.1:4723", options=options_mobile)

    # 2. Preparar Selenium (Driver Web)
    options_web = selenium_webdriver.EdgeOptions()
    # options_web.add_argument("--headless") # Descomentar si no quieres ver el navegador abriéndose
    driver_web = selenium_webdriver.Edge(options=options_web)

    for caso in casos:
        print(f"\n{'='*50}\nIniciando Caso {caso['id']}: {caso['cliente_nombre']}\n{'='*50}")
        
        # Iniciar grabación de video de la PANTALLA DEL CELULAR para ESTE CASO
        try:
            pass #driver_mobile.start_recording_screen(timeLimit=60*5)
        except Exception as e:
            print(f"Advertencia: No se pudo iniciar la grabación de video: {e}")
        
        try:
            # === FASE 1: APP CLIENTES (Móvil) ===
            driver_mobile.execute_script("mobile: startActivity", {"component": f"{APP_CLIENTES_PACKAGE}/{APP_CLIENTES_ACTIVITY}"})
            flujo_app_clientes(driver_mobile, caso)
            
            # === FASE 2: CORE (Backend) ===
            flujo_core_backend(caso)
            
            # === FASE 3: APP FUERZA VENTAS (Móvil) ===
            flujo_app_ventas(driver_mobile, caso)
            
            # === FASE 4: WEB COMITÉ (Web) ===
            flujo_web_comite(driver_web, caso)
            
            print(f"✅ Caso {caso['id']} completado con éxito.")
        except Exception as e:
            print(f"X Error en el Caso {caso['id']}: {e}")
            import traceback
            traceback.print_exc()
            
        print("-" * 50)
        try:
            pass # stop
            os.makedirs("30 CASOS VIDEOS", exist_ok=True)
            video_path = os.path.join("30 CASOS VIDEOS", f"Caso_{caso['id']}_{caso['cliente_nombre'].replace(' ', '_')}.mp4")
            with open(video_path, "wb") as vd:
                vd.write(base64.b64decode(raw_video))
            print(f"📹 Video guardado: {video_path}")
        except Exception as e:
            print(f"Advertencia: No se pudo detener o guardar el video: {e}")
            
        # Reiniciar apps para el siguiente caso
        driver_mobile.terminate_app(APP_CLIENTES_PACKAGE)
        driver_mobile.terminate_app(APP_VENTAS_PACKAGE)
        
    print("\n✅ Todos los casos han sido procesados. Revisa la carpeta '30 CASOS VIDEOS'.")
    driver_mobile.quit()
    driver_web.quit()

if __name__ == "__main__":
    ejecutar_casos()
