package ec.edu.unl.gimnasio.modelo;

public class Plan {

    private String nombre;
    private TipoPlan tipo;
    private double precioMensual;

    public Plan(String nombre, TipoPlan tipo, double precioMensual) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del plan es obligatorio.");
        }
        this.nombre = nombre.trim();
        this.tipo = tipo;
        setPrecioMensual(precioMensual);
    }

    public double getPrecioMensual() {
        return precioMensual;
    }

    public void setPrecioMensual(double precioMensual) {
        if (precioMensual <= 0) {
            throw new IllegalArgumentException("El precio mensual debe ser mayor a 0.");
        }
        this.precioMensual = precioMensual;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoPlan getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return nombre + " (" + tipo + ") - $" + String.format("%.2f", precioMensual) + " al mes";
    }
}
