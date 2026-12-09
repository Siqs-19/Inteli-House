package ProjectoJavaArduino;

import java.util.ArrayList;


public class ComandosCasa {
    
    private static final double TEMPERATURA_MAXIMA = 35;    
    private static final double GAS_MAXIMO = 400;           
    private static final double DISTANCIA_GARAJE = 5;      
    private static final double AGUA_MAXIMO = 500; 
    private static final double LUZ_MINIMA = 200;

    private ConexionArduino conexion;   
    private ArrayList<Sensor> sensores;
    private ArrayList<Actuador> actuadores;
    private boolean alarmaActiva;
    private boolean luzNocturna;  
    private boolean aguaActiva;   
    private boolean garajePorObjeto; 
    private boolean garajePorAgua;      
    private boolean garajeAutomatico;

    private Actuador sala;
    private Actuador cocina;
    private Actuador habitacion;
    private Actuador bano;
    private Actuador puerta;
    private Actuador garaje;
    private Actuador ventilador;
    private Actuador buzzer;
    private Actuador lcd;
    private Actuador estado;

    public ComandosCasa(ConexionArduino conexion) {
        this.conexion = conexion;
        sensores = new ArrayList<>();
        actuadores = new ArrayList<>();
        alarmaActiva = false;
        luzNocturna = false;
        aguaActiva = false;

        sensores.add(new Sensor("TEMP"));
        sensores.add(new Sensor("MOV"));
        sensores.add(new Sensor("GAS"));
        sensores.add(new Sensor("LUZ"));
        sensores.add(new Sensor("FLAMA"));
        sensores.add(new Sensor("AGUA"));
        sensores.add(new Sensor("DIST"));

        sala = new Actuador("SALA", "LED", conexion);
        cocina = new Actuador("COCINA", "LED", conexion);
        habitacion = new Actuador("HABITACION", "LED", conexion);
        bano = new Actuador("BANO", "LED", conexion);
        puerta = new Actuador("PUERTA", "SERVO", conexion);
        garaje = new Actuador("GARAJE", "SERVO", conexion);
        ventilador = new Actuador("VENTILADOR", "MOTOR", conexion);
        buzzer = new Actuador("BUZZER", "BUZZER", conexion);
        lcd = new Actuador("LCD", "LCD", conexion);
        estado = new Actuador("ESTADO", "RGB", conexion);   // LED RGB: rojo, verde o azul

        actuadores.add(sala);
        actuadores.add(cocina);
        actuadores.add(habitacion);
        actuadores.add(bano);
        actuadores.add(puerta);
        actuadores.add(garaje);
        actuadores.add(ventilador);
        actuadores.add(buzzer);
        actuadores.add(lcd);
        actuadores.add(estado);
    }

    public void accesoCorrecto() {
        buzzer.encenderPor(500);
        estado.encender();
        puerta.encenderPor(5000);
        lcd.encender();
        mostrarEnLcd("Bienvenido", "Puerta abierta");
    }

    public void accesoDenegado() {
        buzzer.encenderPor(2000);
        mostrarEnLcd("Acceso", "denegado");
    }

    public void mostrarEnLcd(String linea1, String linea2) {
        conexion.enviarYEsperar("MSG;" + linea1 + ";" + linea2);
    }

    public void leerSensores() {
        String respuesta = conexion.enviarYEsperar("LEER");
        procesarSensores(respuesta);
    }

    public void procesarSensores(String mensaje) {
        if (!mensaje.startsWith("SENSORES;")) return;
        String[] partes = mensaje.split(";");
        for (String parte : partes) {
            String[] claveValor = parte.split("=");
            if (claveValor.length != 2) continue;
            for (Sensor sensor : sensores) {
                if (sensor.getNombre().equals(claveValor[0])) {
                    sensor.actualizar(claveValor[1]);
                }
            }
        }
    }

    public String resumenSensores() {
        String texto = "";
        for (Sensor sensor : sensores) {
            texto += sensor.getLectura() + "\n";
        }
        return texto;
    }

    private double valorDe(String nombreSensor) {
        for (Sensor sensor : sensores) {
            if (sensor.getNombre().equals(nombreSensor)) return sensor.getValor();
        }
        return 0;
    }

    public void aplicarReglas() {
        boolean hayMovimiento = valorDe("MOV") == 1;
        if (hayMovimiento && !sala.isEncendido()) sala.encender();
        else if (!hayMovimiento && sala.isEncendido() && !luzNocturna) sala.apagar();

        boolean hayCalor = valorDe("TEMP") > TEMPERATURA_MAXIMA;
        if (hayCalor && !ventilador.isEncendido()) ventilador.encender();
        else if (!hayCalor && ventilador.isEncendido()) ventilador.apagar();

        double distancia = valorDe("DIST");
        
        if (distancia > 0 && distancia < DISTANCIA_GARAJE) {
            garajePorObjeto = true;                       // se acercó: pide abrir
        } else if (distancia == 0 || distancia > 15) {
            garajePorObjeto = false;                      // se alejó: ya no lo pide
        }                                                 // en medio de los dos valores se mantiene
        boolean hayAgua = valorDe("AGUA") < AGUA_MAXIMO;
        garajePorAgua = hayAgua;

        boolean encenderGaraje = garajePorObjeto || garajePorAgua;
        if (encenderGaraje && !garaje.isEncendido()) {
            garaje.encender();
            garajeAutomatico = true;
        } else if (!encenderGaraje && garaje.isEncendido() && garajeAutomatico) {
            garaje.apagar();                              // solo cierra si lo abrió una regla
            garajeAutomatico = false;
        }
        if (!garaje.isEncendido()) garajeAutomatico = false;
        
        
        
        double luz = valorDe("LUZ");
        boolean pocaLuz = luz > 0 && luz < LUZ_MINIMA;
        if (pocaLuz && !luzNocturna) {
            sala.encender();
            cocina.encender();
            bano.encender();
            habitacion.encender();
            luzNocturna = true;
        } else if (!pocaLuz && luzNocturna) {
            sala.apagar();
            cocina.apagar();
            bano.apagar();
            habitacion.apagar();
            luzNocturna = false;
        }
        
        
        
    
        boolean hayFuego = valorDe("FLAMA") == 0;
        boolean hayGas = valorDe("GAS") > GAS_MAXIMO;
        boolean hayAlarma = hayFuego || hayGas;
        if (hayAlarma && !alarmaActiva) {
            buzzer.encender();
            estado.cambiarColor("ROJO");
            ventilador.encender();
            mostrarEnLcd("ALERTA!", hayFuego ? "Fuego detectado" : "Gas detectado");
        } else if (!hayAlarma && alarmaActiva) {
            buzzer.apagar();
            estado.apagar();
            ventilador.apagar();
            mostrarEnLcd("Casa Inteligente", "Todo normal");
        }
        alarmaActiva = hayAlarma;
        
        if (hayAgua && !aguaActiva) {
            aguaActiva = true;
            if (!hayAlarma) {
                estado.cambiarColor("AZUL");
                mostrarEnLcd("ALERTA!", "Agua detectada");
            }
        } else if (!hayAgua && aguaActiva) {
            aguaActiva = false;
            if (!hayAlarma) {
                estado.apagar();
                mostrarEnLcd("Casa Inteligente", "Todo normal");
            }
        }
    }

    public boolean hayFuego() { return valorDe("FLAMA") == 0; }
    public boolean hayGas() { return valorDe("GAS") > GAS_MAXIMO; }
    public boolean hayAgua() { return valorDe("AGUA") < AGUA_MAXIMO; }

    public double getValor(String nombreSensor) { return valorDe(nombreSensor); }

    public String getAlerta() {
        if (!conexion.estaConectado()) {
            return "ERROR: Arduino desconectado";
        }
        String texto = "";
        if (hayFuego()) texto += "FUEGO detectado. ";
        if (hayGas()) texto += "GAS detectado. ";
        if (hayAgua()) texto += "AGUA detectada (posible inundación). ";
        if (texto.equals("")) return "Sin alertas";
        return "ALERTA: " + texto.trim();
    }

    public Actuador getActuador(String nombre) {
        for (Actuador actuador : actuadores) {
            if (actuador.getNombre().equals(nombre)) return actuador;
        }
        return null;
    }

    public ArrayList<Sensor> getSensores() { return sensores; }
    public ArrayList<Actuador> getActuadores() { return actuadores; }
    public ConexionArduino getConexion() { return conexion; }
}
