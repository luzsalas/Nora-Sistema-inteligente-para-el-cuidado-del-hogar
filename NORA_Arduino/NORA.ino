#include <DHT.h>

const int PIN_DHT = 2, TRIG = 9, ECHO = 10;
const float TEMP_LIMITE = 35.0;        // °C: "estufa encendida"
const long DIST_CERRADA = 10;          // cm: puerta cerrada
const unsigned long ESPERA = 30000;    // 30 segundos

DHT dht(PIN_DHT, DHT11);
unsigned long abiertaDesde = 0;
bool abierta = false;

void setup() {
  Serial.begin(9600);
  pinMode(TRIG, OUTPUT);
  pinMode(ECHO, INPUT);
  dht.begin();
}

long medirDistancia() {
  digitalWrite(TRIG, LOW);  delayMicroseconds(2);
  digitalWrite(TRIG, HIGH); delayMicroseconds(10);
  digitalWrite(TRIG, LOW);
  long t = pulseIn(ECHO, HIGH, 30000);
  return t == 0 ? 400 : t / 58;
}

void loop() {
  float temp = dht.readTemperature();
  long dist = medirDistancia();

  if (dist > DIST_CERRADA) {
    if (!abierta) { abierta = true; abiertaDesde = millis(); }
  } else {
    abierta = false;
  }

  bool avisoPuerta = abierta && millis() - abiertaDesde >= ESPERA;
  bool avisoEstufa = !isnan(temp) && temp >= TEMP_LIMITE;

  Serial.print("Temp: ");        Serial.print(temp);
  Serial.print("  Dist: ");      Serial.print(dist);
  if (avisoPuerta) Serial.print("  AVISO: puerta abierta");
  if (avisoEstufa) Serial.print("  AVISO: temperatura alta");
  Serial.println();

  delay(2000);
}