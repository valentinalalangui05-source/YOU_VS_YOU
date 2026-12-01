package ec.edu.unl.gimnasio.modelo;

import ec.edu.unl.gimnasio.servicio.Gimnasio;
import java.util.List;

public class Administrador extends Persona {

    private String cargo;
    private final Gimnasio gimnasio; // asociacion "administra"

    public Administrador(String cedula, String nombre, String apellido, String telefono,
                         String cargo, Gimnasio gimnasio) {
        super(cedula, nombre, apellido, telefono);
        this.cargo = validarTextoObligatorio(cargo, "cargo");
        this.gimnasio = gimnasio;
    }

    @Override
    public String getRol() {
        return "ADMINISTRADOR";
    }

    @Override
    public void mostrarDatos() {
        System.out.println("[ADMINISTRADOR] " + getNombreCompleto() + " | Cedula: " + getCedula()
                + " | Tel: " + getTelefono() + " | Cargo: " + cargo);
    }

    // El Administrador da la orden y el Gimnasio guarda los datos
    public void registrarSocio(Socio socio) {
        gimnasio.registrarSocio(socio);
    }

    public void registrarEntrenador(Entrenador entrenador) {
        gimnasio.registrarEntrenador(entrenador);
    }

    public void agregarPlan(Plan plan) {
        gimnasio.agregarPlan(plan);
    }

    public ClaseGrupal crearClase(String nombre, String horario, int cupo,
                                  TipoEntrenamiento tipo, String cedulaEntrenador) {
        return gimnasio.crearClase(nombre, horario, cupo, tipo, cedulaEntrenador);
    }

    public void cambiarPrecioPlan(Plan plan, double nuevoPrecio) {
        plan.setPrecioMensual(nuevoPrecio);
    }

    public double calcularIngresos() {
        return gimnasio.calcularIngresos();
    }

    public List<Socio> listarSociosPorVencer() {
        return gimnasio.listarSociosPorVencer();
    }

    public void activarCuenta(Usuario usuario) {
        usuario.activar();
    }

    public void bloquearCuenta(Usuario usuario) {
        usuario.bloquear();
    }

    public String getCargo() {
        return cargo;
    }
}
