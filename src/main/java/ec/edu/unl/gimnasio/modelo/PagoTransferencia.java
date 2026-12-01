package ec.edu.unl.gimnasio.modelo;

public class PagoTransferencia implements MetodoPago {

    @Override
    public boolean procesar(double monto) {
        if (monto <= 0) {
            return false;
        }
        System.out.println("Pago de $" + String.format("%.2f", monto) + " procesado con transferencia.");
        return true;
    }

    @Override
    public String getNombre() {
        return "Transferencia";
    }
}
