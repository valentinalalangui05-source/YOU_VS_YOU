package ec.edu.unl.gimnasio.modelo;

public interface PoliticaDescuento {

    // Devuelve el valor (en dolares) que se descuenta del precio base
    double calcularDescuento(double precioBase, int meses);
}
