# Inteli-House
Sistema de monitoreo y control del hogar desarrollado en **Java Swing** y conectado por comunicación serial a un **Arduino/ESP32**.

> **Programación Orientada a Objetos · Semestre 2026-3 · Grupo 005-9**
> Universidad Distrital Francisco José de Caldas · Ingeniería de Sistemas

| | |
|---|---|
| **Versión del documento** | V5 (29/11/2026) |
| **Integrantes** | Daniel Felipe Medina Rueda · Sara Ines Quiñonez Suarez · Eilen Sharek Restrepo Cruz |
| **Carpeta del grupo (Drive)** | [Medina_Quiñonez_Restrepo](https://drive.google.com/file/d/1aq5AT2ivw72OAMy9iNgZmwZVB6tmPNZB/view?usp=sharing) <!-- Pega aquí el enlace público de Drive --> |
| **Póster** | Póster Casa Inteligente.pdf (ver carpeta del grupo) |

---

## 📋 Tabla de contenido

1. [Resumen](#-resumen)
2. [Problema y objetivos](#-problema-y-objetivos)
3. [Alcance y limitaciones](#-alcance-y-limitaciones)
4. [Arquitectura](#-arquitectura)
5. [Diseño orientado a objetos](#-diseño-orientado-a-objetos)
6. [Componentes de hardware](#-componentes-de-hardware)
7. [Reglas automáticas](#-reglas-automáticas)
8. [Protocolo serial](#-protocolo-serial-java--arduino)
9. [Requisitos y verificación](#-requisitos-y-verificación)
10. [Pruebas y resultados](#-pruebas-y-resultados)
11. [Instalación y ejecución](#-instalación-y-ejecución)
12. [Estructura del proyecto](#-estructura-del-proyecto)
13. [Dificultades y decisiones](#-dificultades-y-decisiones)
14. [Conclusiones](#-conclusiones)
15. [Referencias](#-referencias)

---

## 📝 Resumen

En muchas viviendas las luces, la ventilación y las alarmas se manejan a mano, y peligros como fugas de gas, fuego o inundaciones se detectan tarde. Este proyecto construye una **Casa Inteligente** controlada desde una aplicación de escritorio en Java Swing, conectada por puerto serial a un Arduino/ESP32.

El Arduino lee **7 sensores** (temperatura, movimiento, gas, luz, flama, nivel de agua y distancia) y envía los datos a Java. El programa los procesa con las clases `ComandosCasa`, `Sensor` y `Actuador`, y envía órdenes a **10 actuadores** (luces, servomotores, ventilador, buzzer, LCD y LED RGB). El acceso se protege con un **teclado numérico en pantalla y un PIN de 3 intentos**.

| 7 sensores | 10 actuadores | 6 reglas automáticas | PIN de 3 intentos |
|:---:|:---:|:---:|:---:|

---

## 🎯 Problema y objetivos

**Problema:** los dispositivos de una casa funcionan de forma independiente y manual, lo que genera consumo innecesario de energía, poca capacidad de reacción ante emergencias (gas, fuego, inundación) y ninguna forma de ver el estado de la casa en un solo lugar. Afecta sobre todo a quienes pasan tiempo fuera, a niños y a adultos mayores.

**Objetivo general:** desarrollar un sistema de casa inteligente en Java Swing, comunicado con un Arduino/ESP32, que monitoree variables del hogar y controle actuadores y el acceso a la vivienda.

**Objetivos específicos**

1. Diseñar el diagrama de clases aplicando asociación, herencia y manejo de errores.
2. Integrar siete sensores y diez actuadores al Arduino/ESP32 y comunicarlos con Java por puerto serial.
3. Implementar una interfaz Swing que muestre las lecturas en tiempo real y permita controlar los actuadores.
4. Incorporar un control de acceso con clave y comprobarlo mediante pruebas documentadas.

---

## 📐 Alcance y limitaciones

**Incluye:** 7 sensores, 10 actuadores y control de acceso por teclado numérico en pantalla, sobre protoboard con Arduino/ESP32, manejados desde una aplicación Java Swing en un solo computador. Reacciona de forma automática y también de forma manual desde la interfaz.

**Limitaciones**

- No incluye control por internet o celular, uso en una vivienda real ni base de datos de históricos.
- Depende de que el Arduino esté conectado por cable USB.
- El puerto serial (`COM10`) y el PIN están definidos en el código.
- No hay reconexión automática: si se desconecta el cable hay que reiniciar el programa.

---

## 🧩 Arquitectura

```
┌─────────┐  PIN y botones   ┌──────────────────────────────┐   LEER / ACT / MSG    ┌──────────────┐   ┌──────────────┐
│ Usuario │ ───────────────► │ Aplicación Java Swing        │ ────────────────────► │ Arduino /    │◄──│ 7 sensores   │
│         │ ◄─────────────── │  · VentanaPIN                │   USB serial 9600     │ ESP32        │──►│ 10 actuadores│
└─────────┘  estado/alertas  │  · VentanaCasa (cada 2 s)    │ ◄──────────────────── │              │   └──────────────┘
                             │  · ComandosCasa (6 reglas)   │   SENSORES;TEMP=...   └──────────────┘
                             └──────────────────────────────┘
```

---

## 🧱 Diseño orientado a objetos

Paquete: `ProjectoJavaArduino`

| Clase | Responsabilidad | Relaciones |
|---|---|---|
| `Test` | Clase de arranque (`main`): conecta con el Arduino por `COM10`, crea `ComandosCasa` y abre `VentanaPIN`. Si no conecta, avisa y sigue sin Arduino. | Crea `ConexionArduino`, `ComandosCasa` y `VentanaPIN` |
| `ComandosCasa` | Núcleo: crea 7 `Sensor` y 10 `Actuador`, lee sensores, aplica las 6 reglas, genera alertas y maneja el acceso. | Tiene listas de `Sensor` y `Actuador`; usa `ConexionArduino` |
| `Sensor` | Guarda nombre, unidad y valor; `actualizar()` convierte el texto recibido a número y controla datos inválidos. | Está en la lista de `ComandosCasa` |
| `Actuador` | Representa LED, servo, motor, buzzer, LCD o RGB; guarda su estado y envía la orden al Arduino. `encenderPor()` lo apaga tras un tiempo. | Usa `ConexionArduino` |
| `ConexionArduino` | Abre el puerto serial (jSerialComm), envía órdenes y lee respuestas, con `try/catch`. | La usan `ComandosCasa` y `Actuador` |
| `VentanaPIN` | Teclado numérico en pantalla, PIN y 3 intentos; al tercer fallo se bloquea. | Hereda de `JFrame`; abre `VentanaCasa` |
| `VentanaCasa` | Panel con los 10 actuadores, los 7 sensores, alertas y casilla *Modo automático*; se actualiza cada 2 s con un `Timer`. | Hereda de `JFrame` |

### Conceptos de POO aplicados

| Concepto | Dónde | Por qué |
|---|---|---|
| **Asociación** | `ComandosCasa` tiene `ArrayList<Sensor>`, `ArrayList<Actuador>` y un `ConexionArduino`; `Actuador` también usa `ConexionArduino`. | Agrupar y controlar todo desde un solo lugar y aislar la comunicación serial. |
| **Herencia** | `VentanaPIN` y `VentanaCasa` extienden `javax.swing.JFrame`. | Reutilizar lo que ya trae una ventana Swing. |
| **Manejo de errores** | `ConexionArduino` (conectar, enviar, leerLinea), `Sensor.actualizar`, `VentanaPIN` (`NumberFormatException`) y `Test`. | Si se desconecta el cable, no abre el puerto o llega un dato dañado, el programa muestra un mensaje y no se cierra. |

---

## 🔌 Componentes de hardware

### Sensores (7)

| Componente | Pin Arduino | Función |
|---|:---:|---|
| DHT11 (temperatura) | D2 | Al superar 35 °C enciende el ventilador |
| PIR HC-SR501 (movimiento) | D3 | Enciende el LED de la sala |
| Módulo de flama | D4 | Alarma: buzzer, LED rojo, ventilador y alerta en LCD |
| HC-SR04 (distancia) | D5 (trig) / D6 (echo) | < 5 cm abre el garaje; > 15 cm lo cierra |
| MQ-2 (gas) | A0 | Lectura > 400: alarma |
| LDR (luz) | A1 | Lectura < 25: enciende los 4 LED |
| Nivel de agua | A2 | Posible inundación: LED azul, alerta y abre el garaje |

### Actuadores (10)

| Componente | Cantidad | Pin / conexión | Función |
|---|:---:|---|---|
| LED de zonas (sala, cocina, habitación, baño) | 4 | Registro de desplazamiento (D11, D12, D13) | Iluminación automática y manual |
| Servo SG90 (puerta y garaje) | 2 | D7 (puerta) / D8 (garaje) | Puerta: 5 s con PIN correcto. Garaje: objeto cerca o agua |
| Ventilador 5 V | 1 | D10 | > 35 °C y alarmas de gas/fuego |
| Buzzer | 1 | D9 | 0,5 s con PIN correcto, 2 s con acceso denegado, continuo en alarma |
| LCD 16x2 con I2C (`0x27`) | 1 | SDA / SCL | Mensajes de acceso, alertas y "Todo normal" |
| LED de estado RGB | 1 | Registro de desplazamiento | Verde: acceso OK · Rojo: gas/fuego · Azul: agua |

> **Nota:** se usó un registro de desplazamiento y una LCD con módulo I2C para resolver la falta de pines del Arduino.

---

## ⚙️ Reglas automáticas

| # | Regla |
|:-:|---|
| 1 | **Movimiento** → enciende el LED de la sala; lo apaga cuando deja de detectar. |
| 2 | **Temperatura > 35 °C** → enciende el ventilador; lo apaga al bajar. |
| 3 | **Distancia < 5 cm** → abre el garaje; **> 15 cm** → lo cierra. |
| 4 | **Agua detectada** → abre el garaje, LED azul y alerta en LCD y en Java. |
| 5 | **Poca luz (< 25)** → enciende los 4 LED (luz nocturna). |
| 6 | **Fuego o gas (> 400)** → buzzer, LED rojo, ventilador y alerta en LCD. |

Las reglas solo se aplican cuando la casilla **Modo automático** está activada. El control manual está siempre disponible desde la ventana.

---

## 📡 Protocolo serial (Java ↔ Arduino)

Comunicación por USB a **9600 baudios**, 8 bits de datos, 1 bit de parada, sin paridad. Mensajes de texto terminados en salto de línea.

| Comando (Java → Arduino) | Descripción | Respuesta |
|---|---|---|
| `LEER` | Pide las lecturas de los 7 sensores | `SENSORES;TEMP=..;MOV=..;GAS=..;LUZ=..;FLAMA=..;AGUA=..;DIST=..` |
| `ACT;<nombre>;<valor>` | Enciende/apaga o mueve un actuador (`1`/`0`, o `ROJO`/`VERDE`/`AZUL`/`APAGADO` para el RGB) | `OK;<nombre>;<valor>` o `ERROR;...` |
| `MSG;<línea1>;<línea2>` | Muestra dos líneas en la LCD | `OK;MSG` |

Nombres de actuadores: `SALA`, `COCINA`, `HABITACION`, `BANO`, `PUERTA`, `GARAJE`, `VENTILADOR`, `BUZZER`, `LCD`, `ESTADO` (y `TODOS` para apagar todo).

---

## ✅ Requisitos y verificación

| # | Requisito | Verificación | Estado |
|:-:|---|---|:-:|
| 1 | El PIR enciende el LED de la sala y lo apaga al dejar de detectar | Mover la mano frente al PIR | Integrado |
| 2 | Con clave correcta el servo de la puerta se abre y se cierra a los 5 s | Ingresar clave correcta/incorrecta | Integrado |
| 3 | Tras 3 PIN erróneos: buzzer 2 s, LCD "acceso denegado" y teclado bloqueado | Escribir tres PIN erróneos | Integrado |
| 4 | Ventilador encendido con DHT11 > 35 °C | Calentar el sensor | Integrado |
| 5 | Buzzer y alerta en LCD con gas sobre el umbral (MQ-2) | Encendedor sin llama cerca del MQ-2 | Integrado |
| 6 | LED rojo y buzzer cuando el sensor de flama detecta fuego | Llama controlada | Integrado |
| 7 | LED de las 4 zonas encendidos con poca luz (LDR) | Tapar el LDR | Integrado |
| 8 | Garaje abierto y alerta en Java con agua detectada | Mojar el sensor | Integrado |
| 9 | Garaje abre a < 5 cm y cierra a > 15 cm (HC-SR04) | Acercar/alejar un objeto | Integrado |
| 10 | Control manual de los LED de las 4 zonas desde Java | Presionar los botones | Integrado |
| 11 | LCD 16x2 muestra los mensajes de estado | Provocar cada situación | Integrado |
| 12 | Java muestra los 7 sensores y 10 actuadores, actualizados cada 2 s | Abrir la app y provocar cambios | Integrado |
| 13 | Si se desconecta el cable, Java muestra "Arduino: Desconectado" sin cerrarse | Desconectar el USB | Integrado |

---

## 🧪 Pruebas y resultados

Pruebas documentadas con video el 03/12/2026 (ver carpeta del grupo).

| Prueba | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|:-:|
| Alerta de agua | LED azul, alerta en LCD y Java, garaje abierto; al secar vuelve a "Todo normal" | Cumplido | ✅ Aprobada |
| Tres intentos fallidos | Buzzer 2 s, LCD "Acceso denegado", teclado bloqueado | Cumplido | ✅ Aprobada |
| Servo del garaje | Abre con objeto a < 5 cm; cierra al alejarlo | Cumplido | ✅ Aprobada |
| Alerta de gas | Con lectura > 400: buzzer, LED rojo, ventilador y alerta en LCD | Cumplido | ✅ Aprobada |

---

## 🚀 Instalación y ejecución

### Requisitos

- **JDK 8 o superior** y un IDE (el proyecto se diseñó en **NetBeans**, ya que las ventanas usan archivos `.form`).
- Librería [**jSerialComm**](https://github.com/Fazecast/jSerialComm) añadida al classpath del proyecto Java.
- **Arduino IDE** con las librerías: `Wire`, `LiquidCrystal_I2C`, `Servo` y `DHT`.
- Placa Arduino/ESP32 conectada por USB.

### Pasos

1. **Armar el circuito** según la tabla de componentes y pines.
2. **Cargar el sketch** `CasaInteligente_Simple.ino` en la placa.
3. **Cerrar el Monitor Serie** del Arduino IDE (si queda abierto ocupa el puerto).
4. **Verificar el puerto** asignado a la placa y, si no es `COM10`, cambiar la constante en `Test.java`:
   ```java
   private static final String PUERTO = "COM10";
   ```
5. **Compilar y ejecutar** `Test.java`.
6. **Ingresar el PIN** en la ventana de acceso (definido en `VentanaPIN.java`; 3 intentos antes del bloqueo).

> Si no se logra conectar, el programa avisa y continúa **sin Arduino** (las lecturas no se actualizarán).

---

## 📁 Estructura del proyecto

```
ProjectoJavaArduino/
├── Test.java                    # main: conexión, ComandosCasa y VentanaPIN
├── ComandosCasa.java            # lógica de la casa y 6 reglas automáticas
├── Sensor.java                  # valor y lectura de un sensor
├── Actuador.java                # estado y órdenes a un actuador
├── ConexionArduino.java         # comunicación serial (jSerialComm)
├── VentanaPIN.java / .form      # teclado numérico y control de intentos
├── VentanaCasa.java / .form     # panel de control (Timer de 2 s)
├── IMG/                         # iconos de la interfaz
└── CasaInteligente_Simple.ino   # sketch del Arduino
```

---

## 🧗 Dificultades y decisiones

| Dificultad | Qué se hizo | Resultado | Pendiente |
|---|---|---|---|
| Lograr que Java y Arduino se entendieran | Se adaptó el taller de Arduino y Java del profesor: mensajes de texto por serial | Comunicación estable a 9600 baudios | No hay reconexión automática |
| Agregar sensores y componentes sin conflictos | Se amplió el montaje del taller a 7 sensores y 10 actuadores, probando que no interfirieran | Todo funciona junto | — |
| Falta de pines en el Arduino | Se eligió una LCD con módulo I2C (2 pines de datos) y un registro de desplazamiento | Todo quedó conectado | — |

---

## 🏁 Conclusiones

- El diseño orientado a objetos (`ComandosCasa`, `Sensor`, `Actuador`, `ConexionArduino`) separó las responsabilidades, y las ventanas aprovecharon la herencia de `JFrame`.
- Se integraron los 7 sensores y los 10 actuadores y se comunicaron con Java por serial; las pruebas de agua, gas y garaje confirmaron que las reglas responden a las lecturas.
- La aplicación Swing reúne lecturas, alertas y control manual en una sola ventana, con actualización cada 2 segundos.
- El PIN de 3 intentos protege el ingreso, comprobado en la prueba de bloqueo.
- Con componentes económicos se demuestra que una casa inteligente básica es posible con pocos recursos, y que conectar muchos componentes a un mismo Arduino exige planear los pines.

---

## 📚 Referencias

- Fazecast. (s. f.). *jSerialComm* [Biblioteca]. GitHub. https://github.com/Fazecast/jSerialComm
- Arduino. (s. f.). *Arduino language reference*. https://www.arduino.cc/reference/en/

---

<p align="center">Programación Orientada a Objetos · Semestre 2026-3 · Bogotá · Proyecto final: Java Swing + Arduino</p>
