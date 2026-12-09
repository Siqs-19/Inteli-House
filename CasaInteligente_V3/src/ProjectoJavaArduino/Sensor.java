package ProjectoJavaArduino;

public class Sensor {
    private String nombre;
    private String unidad;
    private double valor;

    public Sensor(String nombre) {
        this.nombre = nombre;
    }

    public void actualizar(String texto) {
        try {
            valor = Double.parseDouble(texto.trim());
        } catch (NumberFormatException error) {
            System.out.println("Dato inválido en sensor " + nombre + ": " + texto);
        }
    }

    public String getNombre() { return nombre; }
    public double getValor() { return valor; }

    public String getLectura() {
        String texto;
        String sensor = getNombre();
        if (valor == (int) valor) texto = String.valueOf((int) valor);
        else texto = String.valueOf(valor);
        if (sensor.equals("TEMP")){
            unidad = "°C";
        } else if (sensor.equals("DIST")){
            unidad = "cm";
        } else {
            unidad = "";
        }
        return nombre + ": " + texto + " " + unidad;
    }
}
