# NORA – Hogar seguro con inteligencia artificial

Prototipo académico de asistente de seguridad en el hogar para personas adultas mayores. Vigila la puerta principal y la temperatura de la estufa, y avisa al celular.

## Cómo funciona

HC-SR04 (puerta) y DHT11 (estufa) → Arduino UNO → USB → servidor Python (FastAPI) → Wi-Fi → app Android

- **Reglas:** alerta de puerta tras 15 s de detección continua (distancia ajustada a la maqueta) y alerta de temperatura desde 30 °C.
- **IA:** Isolation Forest (aprendizaje no supervisado) avisa de actividad inusual.
- **App:** notificaciones, vibración, registro de alertas, contactos y SMS.

## Resultados (datos simulados)

| Exactitud | Precisión | Recall | F1 |
|---|---|---|---|
| 99.1 % | 98.6 % | 92.0 % | 95.2 % |

## Cómo ejecutarlo

1. Cargar el programa de Arduino en la placa y cerrar el Arduino IDE.
2. Instalar las librerías: `py -m pip install fastapi uvicorn pyserial numpy scikit-learn`
3. En `servidor.py`, ajustar `PUERTO` (por ejemplo, `COM5`) y ejecutar `py servidor.py`.
4. En `MonitorService.java`, poner la IP de la computadora en `DIRECCION`.
5. Abrir el proyecto en Android Studio y ejecutarlo en un celular conectado a la misma red Wi-Fi.

Para reproducir las métricas: `py nora_modelo.py`

## Limitaciones

El modelo se entrenó y evaluó con datos simulados. Es un prototipo y no sustituye detectores certificados, servicios de emergencia ni supervisión humana.

## Equipo

Luz, Eduardo y Mía

Universidad Autónoma de Sinaloa, Facultad de Informática Mazatlán
Fundamentos de Inteligencia Artificial · Docente: Dra. Alma Yadira Quiñonez Carrillo
