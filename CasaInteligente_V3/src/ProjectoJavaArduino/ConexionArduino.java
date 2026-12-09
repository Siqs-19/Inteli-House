package ProjectoJavaArduino;

import com.fazecast.jSerialComm.SerialPort;
import java.util.Scanner;
import java.io.PrintWriter;


public class ConexionArduino {
    private SerialPort puerto;
    private Scanner entrada;
    private PrintWriter salida;

    public ConexionArduino() {
        puerto = null;
        entrada = null;
        salida = null;
    }

    public boolean conectar(String nombrePuerto) {
        try {
            puerto = SerialPort.getCommPort(nombrePuerto);
            puerto.setComPortParameters(9600, 8, 1, SerialPort.NO_PARITY);
            puerto.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 1500, 0);

            if (!puerto.openPort()) return false;

            entrada = new Scanner(puerto.getInputStream());
            salida = new PrintWriter(puerto.getOutputStream(), true);
            Thread.sleep(2000);
            return true;
        } catch (Exception error) {
            System.out.println("No fue posible conectar: " + error.getMessage());
            return false;
        }
    }

    public void enviar(String mensaje) {
        if (!estaConectado() || salida == null) return;
        try {
            salida.println(mensaje);
        } catch (Exception error) {
            System.out.println("No fue posible enviar: " + error.getMessage());
        }
    }

    public String leerLinea() {
        if (!estaConectado() || entrada == null) return "";
        try {
            if (entrada.hasNextLine()) return entrada.nextLine();
        } catch (Exception error) {
            System.out.println("No fue posible leer: " + error.getMessage());
        }
        return "";
    }

    public String enviarYEsperar(String mensaje) {
        enviar(mensaje);
        return leerLinea();
    }

    public boolean estaConectado() {
        return puerto != null && puerto.isOpen();
    }

    public void cerrar() {
        if (puerto != null && puerto.isOpen()) puerto.closePort();
    }
}
