package ProjectoJavaArduino;

import javax.swing.JOptionPane;

/**
 * Clase de arranque del programa (contiene el main).
 * Crea la conexión con el Arduino, arma la Casa con sus sensores y actuadores
 * y abre la primera ventana (PanelPIN dentro de una Ventana).
 */
public class Test {
    private static final String PUERTO = "COM10";

    public static void main(String[] args) {
        ConexionArduino conexion = new ConexionArduino();
        if (!conexion.conectar(PUERTO)) {
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar al puerto " + PUERTO + ".\n"
                + "Revise el cable y cierre el Monitor Serie.\n"
                + "El programa seguirá sin Arduino.");
        }

        ComandosCasa casa = new ComandosCasa(conexion);

        java.awt.EventQueue.invokeLater(() -> new VentanaPIN(casa).setVisible(true));
    }
}
