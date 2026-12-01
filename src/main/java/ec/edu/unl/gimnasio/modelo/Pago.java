package ec.edu.unl.gimnasio.modelo;

import java.time.LocalDate;

public class Pago {

    private static int totalPagos = 0;

    private final int numero;
    private final double monto;
    private final LocalDate fecha;
    private final MetodoPago metodo;

    public Pago(double monto, MetodoPago metodo) {
        totalPagos++;
        this.numero = totalPagos;
        this.monto = monto;
        this.metodo = metodo;
        this.fecha = LocalDate.now();
    }

    public void mostrarPago() {
        System.out.println("Pago #" + numero + " | " + fecha + " | $"
                + String.format("%.2f", monto) + " | " + metodo.getNombre());
    }

    public static int getTotalPagos() {
        return totalPagos;
    }

    public double getMonto() {
        return monto;
    }
}
