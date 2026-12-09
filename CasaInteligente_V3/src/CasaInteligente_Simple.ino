#include <Wire.h>
#include <LiquidCrystal_I2C.h>
#include <Servo.h>
#include <DHT.h>

DHT dht(2, DHT11);
LiquidCrystal_I2C lcd(0x27, 16, 2);
Servo servoPuerta;
Servo servoGaraje;

byte salidasSR = 0;

void setup() {
  Serial.begin(9600);

  pinMode(3, INPUT);
  pinMode(4, INPUT);
  pinMode(5, OUTPUT);
  pinMode(6, INPUT);
  pinMode(9, OUTPUT);
  pinMode(10, OUTPUT);
  pinMode(11, OUTPUT);
  pinMode(12, OUTPUT);
  pinMode(13, OUTPUT);

  servoPuerta.attach(7);
  servoGaraje.attach(8);

  dht.begin();
  lcd.init();
  lcd.backlight();

  apagarTodos();
  escribirLcd("Casa Inteligente", "Esperando Java..");
}

void loop() {
  if (Serial.available()) {
    String linea = Serial.readStringUntil('\n');
    linea.trim();
    procesarLinea(linea);
  }
}

void ponerBit(int bit, bool encendido) {
  if (encendido) bitClear(salidasSR, bit);
  else bitSet(salidasSR, bit);
}

void enviarSR() {
  digitalWrite(13, LOW);
  shiftOut(11, 12, MSBFIRST, salidasSR);
  digitalWrite(13, HIGH);
}

void colorEstado(bool rojo, bool verde, bool azul) {
  ponerBit(4, rojo);
  ponerBit(5, verde);
  ponerBit(6, azul);
  enviarSR();
}

void procesarLinea(String linea) {
  if (linea == "LEER") {
    enviarSensores();
  }
  else if (linea.startsWith("ACT;")) {
    procesarActuador(linea);
  }
  else if (linea.startsWith("MSG;")) {
    procesarMensaje(linea);
  }
  else if (linea.length() > 0) {
    Serial.println("ERROR;COMANDO");
  }
}

void enviarSensores() {
  float temperatura = dht.readTemperature();
  if (isnan(temperatura)) temperatura = -1;

  int movimiento = digitalRead(3);
  int gas = analogRead(A0);
  int agua = analogRead(A2);
  int luz = 1023 - analogRead(A1);
  int flama = digitalRead(4) == HIGH ? 1 : 0;
  long distancia = medirDistancia();

  Serial.print("SENSORES;TEMP=");
  Serial.print(temperatura, 1);
  Serial.print(";MOV=");
  Serial.print(movimiento);
  Serial.print(";GAS=");
  Serial.print(gas);
  Serial.print(";LUZ=");
  Serial.print(luz);
  Serial.print(";FLAMA=");
  Serial.print(flama);
  Serial.print(";AGUA=");
  Serial.print(agua);
  Serial.print(";DIST=");
  Serial.println(distancia);
}

long medirDistancia() {
  digitalWrite(5, LOW);
  delayMicroseconds(2);
  digitalWrite(5, HIGH);
  delayMicroseconds(10);
  digitalWrite(5, LOW);

  long duracion = pulseIn(6, HIGH, 30000);
  if (duracion == 0) return 0;
  return duracion * 0.034 / 2;
}

void procesarActuador(String linea) {
  int p1 = linea.indexOf(';');
  int p2 = linea.indexOf(';', p1 + 1);

  if (p2 == -1) {
    Serial.println("ERROR;FORMATO");
    return;
  }

  String nombre = linea.substring(p1 + 1, p2);
  String valorTexto = linea.substring(p2 + 1);
  valorTexto.trim();

  if (nombre == "TODOS") {
    apagarTodos();
    Serial.println("OK;TODOS;0");
    return;
  }

  if (aplicarActuador(nombre, valorTexto)) {
    Serial.println("OK;" + nombre + ";" + valorTexto);
  }
  else {
    Serial.println("ERROR;NOMBRE");
  }
}

bool aplicarActuador(String nombre, String valorTexto) {
  int valor = valorTexto.toInt();
  bool encendido = valor == 1;

  if (nombre == "SALA") {
    ponerBit(0, encendido);
    enviarSR();
  }
  else if (nombre == "COCINA") {
    ponerBit(1, encendido);
    enviarSR();
  }
  else if (nombre == "HABITACION") {
    ponerBit(2, encendido);
    enviarSR();
  }
  else if (nombre == "BANO") {
    ponerBit(3, encendido);
    enviarSR();
  }
  else if (nombre == "BUZZER") {
    digitalWrite(9, encendido);
  }
  else if (nombre == "VENTILADOR") {
    digitalWrite(10, encendido);
  }
  else if (nombre == "PUERTA") {
    servoPuerta.write(encendido ? 90 : 0);
  }
  else if (nombre == "GARAJE") {
    servoGaraje.write(encendido ? 90 : 0);
  }
  else if (nombre == "ESTADO") {
    if (valorTexto == "ROJO") colorEstado(true, false, false);
    else if (valorTexto == "VERDE" || valorTexto == "1") colorEstado(false, true, false);
    else if (valorTexto == "AZUL") colorEstado(false, false, true);
    else colorEstado(false, false, false);
  }
  else if (nombre == "LCD") {
    if (valor == 1) {
      lcd.backlight();
      escribirLcd("Casa Inteligente", "Pantalla activa");
    }
    else {
      lcd.clear();
      lcd.noBacklight();
    }
  }
  else {
    return false;
  }

  return true;
}

void apagarTodos() {
  salidasSR = 255;
  colorEstado(false, false, false);
  digitalWrite(9, LOW);
  digitalWrite(10, LOW);
  servoPuerta.write(0);
  servoGaraje.write(0);
}

void procesarMensaje(String linea) {
  int p1 = linea.indexOf(';');
  int p2 = linea.indexOf(';', p1 + 1);

  String l1 = p2 == -1 ? linea.substring(p1 + 1) : linea.substring(p1 + 1, p2);
  String l2 = p2 == -1 ? "" : linea.substring(p2 + 1);

  lcd.backlight();
  escribirLcd(l1, l2);
  Serial.println("OK;MSG");
}

void escribirLcd(String linea1, String linea2) {
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print(linea1.substring(0, 16));
  lcd.setCursor(0, 1);
  lcd.print(linea2.substring(0, 16));
}
