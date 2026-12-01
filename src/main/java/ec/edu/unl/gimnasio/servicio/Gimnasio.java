package ec.edu.unl.gimnasio.servicio;

import ec.edu.unl.gimnasio.excepciones.AccesoDenegadoException;
import ec.edu.unl.gimnasio.modelo.ClaseGrupal;
import ec.edu.unl.gimnasio.modelo.Entrenador;
import ec.edu.unl.gimnasio.modelo.Membresia;
import ec.edu.unl.gimnasio.modelo.Pago;
import ec.edu.unl.gimnasio.modelo.Persona;
import ec.edu.unl.gimnasio.modelo.Plan;
import ec.edu.unl.gimnasio.modelo.Socio;
import ec.edu.unl.gimnasio.modelo.TipoEntrenamiento;
import java.util.ArrayList;
import java.util.List;

public class Gimnasio {

    private final String nombre;
    private final List<Socio> socios;
    private final List<Entrenador> entrenadores;
    private final List<Plan> planes;
    private final List<ClaseGrupal> clases;
    private final List<Persona> personas; // socios y entrenadores juntos (polimorfismo)

    public Gimnasio(String nombre) {
        this.nombre = nombre;
        this.socios = new ArrayList<>();
        this.entrenadores = new ArrayList<>();
        this.planes = new ArrayList<>();
        this.clases = new ArrayList<>();
        this.personas = new ArrayList<>();
    }

    public void registrarSocio(Socio socio) {
        if (buscarPersona(socio.getCedula()) != null) {
            throw new IllegalArgumentException("Ya existe una persona con la cedula " + socio.getCedula() + ".");
        }
        socios.add(socio);
        personas.add(socio);
    }

    public void registrarEntrenador(Entrenador entrenador) {
        if (buscarPersona(entrenador.getCedula()) != null) {
            throw new IllegalArgumentException("Ya existe una persona con la cedula " + entrenador.getCedula() + ".");
        }
        entrenadores.add(entrenador);
        personas.add(entrenador);
    }

    public void agregarPlan(Plan plan) {
        planes.add(plan);
    }

    public ClaseGrupal crearClase(String nombre, String horario, int cupo,
                                  TipoEntrenamiento tipo, String cedulaEntrenador) {
        Entrenador entrenador = buscarEntrenador(cedulaEntrenador);
        if (entrenador == null) {
            throw new IllegalArgumentException("No existe un entrenador con la cedula " + cedulaEntrenador + ".");
        }
        ClaseGrupal clase = new ClaseGrupal(nombre, horario, cupo, tipo, entrenador);
        clases.add(clase);
        return clase;
    }

    public Socio buscarSocio(String cedula) {
        for (Socio socio : socios) {
            if (socio.getCedula().equals(cedula)) {
                return socio;
            }
        }
        return null;
    }

    public Entrenador buscarEntrenador(String cedula) {
        for (Entrenador entrenador : entrenadores) {
            if (entrenador.getCedula().equals(cedula)) {
                return entrenador;
            }
        }
        return null;
    }

    public void registrarAcceso(String cedula) throws AccesoDenegadoException {
        Socio socio = buscarSocio(cedula);
        if (socio == null) {
            throw new AccesoDenegadoException("No existe un socio con la cedula " + cedula + ".");
        }
        if (!socio.tieneMembresiaVigente()) {
            throw new AccesoDenegadoException(socio.getNombreCompleto() + " no tiene una membresia vigente.");
        }
        System.out.println("Acceso permitido. Bienvenido/a " + socio.getNombreCompleto() + ".");
    }

    public double calcularIngresos() {
        double total = 0;
        for (Socio socio : socios) {
            for (Membresia membresia : socio.getMembresias()) {
                for (Pago pago : membresia.getPagos()) {
                    total += pago.getMonto();
                }
            }
        }
        return total;
    }

    public List<Socio> listarSociosPorVencer() {
        List<Socio> resultado = new ArrayList<>();
        for (Socio socio : socios) {
            Membresia actual = socio.getMembresiaActual();
            if (actual != null && actual.estaPorVencer()) {
                resultado.add(socio);
            }
        }
        return resultado;
    }

    public List<Plan> getPlanes() {
        return new ArrayList<>(planes);
    }

    // Polimorfismo: cada persona ejecuta SU version de mostrarDatos()
    public void mostrarPersonas() {
        if (personas.isEmpty()) {
            System.out.println("No hay personas registradas.");
            return;
        }
        for (Persona persona : personas) {
            persona.mostrarDatos();
        }
    }

    // ----- metodos de apoyo -----
    private Persona buscarPersona(String cedula) {
        for (Persona persona : personas) {
            if (persona.getCedula().equals(cedula)) {
                return persona;
            }
        }
        return null;
    }

    public List<Persona> getPersonas() {
        return new ArrayList<>(personas);
    }

    public List<ClaseGrupal> getClases() {
        return new ArrayList<>(clases);
    }

    public String getNombre() {
        return nombre;
    }
}
