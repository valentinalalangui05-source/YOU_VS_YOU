package ec.edu.unl.gimnasio.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Socio extends Persona {

    private static int totalSocios = 0;

    private String correo;
    private final LocalDate fechaRegistro;
    private final List<Membresia> membresias;

    public Socio(String cedula, String nombre, String apellido, String telefono, String correo) {
        super(cedula, nombre, apellido, telefono);
        setCorreo(correo);
        this.fechaRegistro = LocalDate.now();
        this.membresias = new ArrayList<>();
        totalSocios++;
    }

    @Override
    public String getRol() {
        return "SOCIO";
    }

    // Sobrecarga: si no se da fecha, la membresia empieza hoy
    public Membresia contratarMembresia(Plan plan, int meses) {
        return contratarMembresia(plan, meses, LocalDate.now());
    }

    public Membresia contratarMembresia(Plan plan, int meses, LocalDate fechaInicio) {
        if (tieneMembresiaVigente()) {
            throw new IllegalStateException("El socio ya tiene una membresia vigente.");
        }
        PoliticaDescuento politica;
        if (plan.getTipo() == TipoPlan.ESTUDIANTIL) {
            politica = new DescuentoEstudiantil();
        } else {
            politica = new DescuentoPorMeses();
        }
        Membresia membresia = new Membresia(plan, meses, fechaInicio, politica);
        membresias.add(membresia);
        return membresia;
    }

    public boolean tieneMembresiaVigente() {
        return getMembresiaActual() != null;
    }

    public Membresia getMembresiaActual() {
        for (int i = membresias.size() - 1; i >= 0; i--) {
            if (membresias.get(i).estaVigente()) {
                return membresias.get(i);
            }
        }
        return null;
    }

    public static int getTotalSocios() {
        return totalSocios;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("El correo no es valido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public void mostrarDatos() {
        System.out.println("[SOCIO] " + getNombreCompleto() + " | Cedula: " + getCedula()
                + " | Tel: " + getTelefono() + " | Correo: " + correo
                + " | Registro: " + fechaRegistro
                + " | Membresia vigente: " + (tieneMembresiaVigente() ? "Si" : "No"));
    }

    public String getCorreo() {
        return correo;
    }

    public List<Membresia> getMembresias() {
        return new ArrayList<>(membresias);
    }
}
