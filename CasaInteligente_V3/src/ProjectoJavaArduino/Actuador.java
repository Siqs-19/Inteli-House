package ProjectoJavaArduino;

import javax.swing.Timer;

public class Actuador {
    private String nombre;    
    private String tipo;
    private boolean encendido;
    private String color; 
    private ConexionArduino conexion;

    public Actuador(String nombre, String tipo, ConexionArduino conexion) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.conexion = conexion;
        this.encendido = false;
        this.color = "APAGADO";
    }

    public String cambiar(boolean nuevoEstado) {
        if (tipo.equals("RGB")) {
            return cambiarColor(nuevoEstado ? "VERDE" : "APAGADO");
        }
        String respuesta = conexion.enviarYEsperar("ACT;" + nombre + ";" + (nuevoEstado ? 1 : 0));
        encendido = nuevoEstado;
        return respuesta;
    }

    public String cambiarColor(String nuevoColor) {
        String respuesta = conexion.enviarYEsperar("ACT;" + nombre + ";" + nuevoColor);
        color = nuevoColor;
        encendido = !nuevoColor.equals("APAGADO");
        return respuesta;
    }

    public void encender() { cambiar(true); }
    public void apagar() { cambiar(false); }

    public void setEstado(boolean nuevoEstado) {
        encendido = nuevoEstado;
        color = nuevoEstado ? "VERDE" : "APAGADO";
    }

    public void encenderPor(int milisegundos) {
        encender();
        Timer temporizador = new Timer(milisegundos, e -> apagar());
        temporizador.setRepeats(false);
        temporizador.start();
    }

    public String getEstadoTexto() {
        if (tipo.equals("RGB")) return color;
        if (tipo.equals("BUZZER")) return encendido ? "SONANDO" : "SILENCIO";
        if (tipo.equals("SERVO")) return encendido ? "ABIERTO" : "CERRADO";
        if (tipo.equals("MOTOR")) return encendido ? "GIRANDO" : "DETENIDO";
        return encendido ? "ENCENDIDO" : "APAGADO";   // LED, LCD u otro
    }

    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public String getColor() { return color; }
    public boolean isEncendido() { return encendido; }
}
