package ec.edu.unl.gimnasio.modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Membresia {

    public static final int MESES_MINIMOS = 1;
    public static final int MESES_MAXIMOS = 12;
    public static final int DIAS_AVISO_VENCIMIENTO = 3;

    private final Plan plan;
    private final int meses;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private EstadoMembresia estado;
    private final List<Pago> pagos;
    private final PoliticaDescuento politicaDescuento;

    public Membresia(Plan plan, int meses, LocalDate fechaInicio, PoliticaDescuento politicaDescuento) {
        if (plan == null) {
            throw new IllegalArgumentException("Debe elegir un plan.");
        }
        if (meses < MESES_MINIMOS || meses > MESES_MAXIMOS) {
            throw new IllegalArgumentException("Los meses deben estar entre "
                    + MESES_MINIMOS + " y " + MESES_MAXIMOS + ".");
        }
        this.plan = plan;
        this.meses = meses;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaInicio.plusMonths(meses);
        this.politicaDescuento = politicaDescuento;
        this.pagos = new ArrayList<>();
        this.estado = EstadoMembresia.VIGENTE;
    }

    public double calcularPrecio() {
        double precioBase = plan.getPrecioMensual() * meses;
        double descuento = politicaDescuento.calcularDescuento(precioBase, meses);
        return precioBase - descuento;
    }

    public Pago registrarPago(double monto, MetodoPago metodo) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0.");
        }
        if (monto > getSaldoPendiente() + 0.001) {
            throw new IllegalArgumentException("El monto supera el saldo pendiente ($"
                    + String.format("%.2f", getSaldoPendiente()) + ").");
        }
        if (!metodo.procesar(monto)) {
            throw new IllegalStateException("El pago no pudo procesarse.");
        }
        Pago pago = new Pago(monto, metodo);
        pagos.add(pago);
        return pago;
    }

    public double getTotalPagado() {
        double total = 0;
        for (Pago pago : pagos) {
            total += pago.getMonto();
        }
        return total;
    }

    public double getSaldoPendiente() {
        return calcularPrecio() - getTotalPagado();
    }

    public boolean estaVigente() {
        LocalDate hoy = LocalDate.now();
        return estado == EstadoMembresia.VIGENTE
                && !hoy.isBefore(fechaInicio)
                && !hoy.isAfter(fechaFin);
    }

    public boolean estaPorVencer() {
        return estaVigente() && getDiasRestantes() <= DIAS_AVISO_VENCIMIENTO;
    }

    public long getDiasRestantes() {
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), fechaFin);
        return Math.max(dias, 0);
    }

    public void cambiarEstado(EstadoMembresia nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public Plan getPlan() {
        return plan;
    }

    public EstadoMembresia getEstado() {
        return estado;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public List<Pago> getPagos() {
        return new ArrayList<>(pagos);
    }

    @Override
    public String toString() {
        return "Plan: " + plan.getNombre() + " | " + meses + " mes(es) | " + fechaInicio + " a " + fechaFin
                + " | Estado: " + estado + " | Precio: $" + String.format("%.2f", calcularPrecio())
                + " | Pagado: $" + String.format("%.2f", getTotalPagado())
                + " | Saldo: $" + String.format("%.2f", getSaldoPendiente());
    }
}
