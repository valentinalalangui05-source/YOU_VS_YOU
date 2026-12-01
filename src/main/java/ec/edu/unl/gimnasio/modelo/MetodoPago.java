package ec.edu.unl.gimnasio.modelo;

public interface MetodoPago {

    boolean procesar(double monto);

    String getNombre();
}
