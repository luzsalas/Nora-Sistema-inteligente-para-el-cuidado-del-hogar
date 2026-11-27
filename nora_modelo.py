"""NORA: Isolation Forest entrenado y evaluado con datos SIMULADOS (mismo modelo que servidor.py)."""
import numpy as np
from sklearn.ensemble import IsolationForest
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score, confusion_matrix

# Entrenamiento: [temperatura en C, segundos con la puerta detectada]
rng = np.random.default_rng(42)
n, m = 4500, 500
temp = rng.normal(26.5, 1.5, n)
puerta = np.where(rng.random(n) < 0.8, 0, rng.uniform(0, 6, n))
normales = np.column_stack([temp, puerta])
tipo = rng.integers(0, 3, m)
temp = np.where(tipo != 1, rng.uniform(31, 50, m), rng.normal(26.5, 1.5, m))
puerta = np.where(tipo != 0, rng.uniform(9, 60, m), 0)
raras = np.column_stack([temp, puerta])
modelo = IsolationForest(n_estimators=200, contamination=0.1, random_state=42)
modelo.fit(np.vstack([normales, raras]))

# Prueba: 1,500 registros nuevos (otra semilla)
r = np.random.default_rng(7)
n, m = 1350, 150
a = np.c_[r.normal(26.5, 1.5, n), np.where(r.random(n) < .8, 0, r.uniform(0, 6, n))]
k = r.integers(0, 3, m)
b = np.c_[np.where(k != 1, r.uniform(31, 50, m), r.normal(26.5, 1.5, m)),
          np.where(k != 0, r.uniform(9, 60, m), 0)]
X = np.vstack([a, b])
X[:, 0] = np.maximum(X[:, 0], 26.5)  # el frio no es un riesgo
y = np.r_[np.zeros(n), np.ones(m)].astype(int)   # 0 = normal, 1 = anomalia
pred = (modelo.predict(X) == -1).astype(int)

print("exactitud: %.3f" % accuracy_score(y, pred))
print("precision: %.3f" % precision_score(y, pred))
print("recall:    %.3f" % recall_score(y, pred))
print("f1:        %.3f" % f1_score(y, pred))
print("matriz [[VN FP][FN VP]]:", confusion_matrix(y, pred).tolist())
