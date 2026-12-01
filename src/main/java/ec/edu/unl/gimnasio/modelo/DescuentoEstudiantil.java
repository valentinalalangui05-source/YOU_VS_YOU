package ec.edu.unl.gimnasio.modelo;

public class DescuentoEstudiantil implements PoliticaDescuento {

    private static final double PORCENTAJE_ESTUDIANTIL = 0.20;

    @Override
    public double calcularDescuento(double precioBase, int meses) {
        return precioBase * PORCENTAJE_ESTUDIANTIL;
    }
}
