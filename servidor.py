import re, threading
import numpy as np
import serial, uvicorn
from fastapi import FastAPI
from sklearn.ensemble import IsolationForest

PUERTO = "COM5"


# ---------- Inteligencia artificial: Isolation Forest ----------
def entrenar():
    """Entrena con datos SIMULADOS: [temperatura en C, segundos con la puerta detectada]."""
    rng = np.random.default_rng(42)

    # Situaciones normales: temperatura ambiente y puerta cerrada o abierta poco tiempo
    n = 4500
    temp = rng.normal(26.5, 1.5, n)
    puerta = np.where(rng.random(n) < 0.8, 0, rng.uniform(0, 6, n))
    normales = np.column_stack([temp, puerta])

    # Situaciones raras: mucho calor, puerta abierta mucho tiempo, o las dos
    m = 500
    tipo = rng.integers(0, 3, m)
    temp = np.where(tipo != 1, rng.uniform(31, 50, m), rng.normal(26.5, 1.5, m))
    puerta = np.where(tipo != 0, rng.uniform(9, 60, m), 0)
    raras = np.column_stack([temp, puerta])

    datos = np.vstack([normales, raras])
    return IsolationForest(n_estimators=200, contamination=0.1, random_state=42).fit(datos)


print("Entrenando la IA...")
modelo = entrenar()
print("IA lista")


def es_anomalia(temp, segundos):
    temp = max(temp, 26.5)  # el frio no es un riesgo: solo importa si sube
    return bool(modelo.predict([[temp, segundos]])[0] == -1)


# ---------- Lectura del Arduino ----------
estado = {"temp": None, "dist": None, "puerta": False, "estufa": False, "ia": False}
seguidas = 0


def procesar(linea):
    global seguidas
    m = re.search(r"Temp: (\S+)\s+Dist: (\d+)", linea)
    if not m:
        return False
    temp = None if m[1] == "nan" else float(m[1])
    contando = re.search(r"Contando: (\d+)", linea)
    segundos = int(contando[1]) if contando else 0

    # La IA avisa solo si ve algo raro en 4 lecturas seguidas (evita falsas alarmas)
    rara = temp is not None and es_anomalia(temp, segundos)
    seguidas = seguidas + 1 if rara else 0

    estado["temp"] = temp
    estado["dist"] = int(m[2])
    estado["puerta"] = "AVISO: la puerta" in linea
    estado["estufa"] = "AVISO: temperatura" in linea
    estado["ia"] = seguidas >= 4
    return True


def leer():
    with serial.Serial(PUERTO, 9600, timeout=3) as s:
        while True:
            if procesar(s.readline().decode(errors="ignore")):
                print(estado)


app = FastAPI()


@app.get("/estado")
def ver_estado():
    return estado


if __name__ == "__main__":
    threading.Thread(target=leer, daemon=True).start()
    uvicorn.run(app, host="0.0.0.0", port=8000)
