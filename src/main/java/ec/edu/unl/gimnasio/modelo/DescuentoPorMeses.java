package ec.edu.unl.gimnasio.modelo;

public class DescuentoPorMeses implements PoliticaDescuento {

    private static final double DESCUENTO_3_MESES = 0.05;
    private static final double DESCUENTO_6_MESES = 0.10;
    private static final double DESCUENTO_12_MESES = 0.15;

    @Override
    public double calcularDescuento(double precioBase, int meses) {
        if (meses >= 12) {
            return precioBase * DESCUENTO_12_MESES;
        } else if (meses >= 6) {
            return precioBase * DESCUENTO_6_MESES;
        } else if (meses >= 3) {
            return precioBase * DESCUENTO_3_MESES;
        }
        return 0;
    }
}
