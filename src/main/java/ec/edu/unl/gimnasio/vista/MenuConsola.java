package ec.edu.unl.gimnasio.vista;

import ec.edu.unl.gimnasio.excepciones.AccesoDenegadoException;
import ec.edu.unl.gimnasio.modelo.Administrador;
import ec.edu.unl.gimnasio.modelo.ClaseGrupal;
import ec.edu.unl.gimnasio.modelo.Entrenador;
import ec.edu.unl.gimnasio.modelo.Membresia;
import ec.edu.unl.gimnasio.modelo.MetodoPago;
import ec.edu.unl.gimnasio.modelo.Pago;
import ec.edu.unl.gimnasio.modelo.PagoEfectivo;
import ec.edu.unl.gimnasio.modelo.PagoTarjeta;
import ec.edu.unl.gimnasio.modelo.PagoTransferencia;
import ec.edu.unl.gimnasio.modelo.Persona;
import ec.edu.unl.gimnasio.modelo.Plan;
import ec.edu.unl.gimnasio.modelo.Rol;
import ec.edu.unl.gimnasio.modelo.Socio;
import ec.edu.unl.gimnasio.modelo.TipoEntrenamiento;
import ec.edu.unl.gimnasio.modelo.TipoPlan;
import ec.edu.unl.gimnasio.modelo.Usuario;
import ec.edu.unl.gimnasio.servicio.Gimnasio;
import java.util.List;
import java.util.Scanner;

public class MenuConsola {

    private final Gimnasio gimnasio;
    private final Administrador administrador;
    private final Scanner scanner;

    public MenuConsola(Gimnasio gimnasio, Administrador administrador) {
        this.gimnasio = gimnasio;
        this.administrador = administrador;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        int opcion;
        do {
            System.out.println("\n===== " + gimnasio.getNombre() + " =====");
            System.out.println("1. Iniciar sesion");
            System.out.println("2. Registrar acceso al gimnasio (cedula)");
            System.out.println("0. Salir");
            opcion = leerEntero("Opcion: ");
            switch (opcion) {
                case 1 -> iniciarSesion();
                case 2 -> registrarAcceso();
                case 0 -> System.out.println("Hasta pronto.");
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    // ================= LOGIN =================
    private void iniciarSesion() {
        String usuario = leerTexto("Usuario: ");
        String contrasena = leerTexto("Contrasena: ");

        Usuario cuentaAdmin = administrador.getUsuario();
        if (cuentaAdmin != null && cuentaAdmin.iniciarSesion(usuario, contrasena)) {
            menuAdministrador();
            cuentaAdmin.cerrarSesion();
            return;
        }
        for (Persona persona : gimnasio.getPersonas()) {
            Usuario cuenta = persona.getUsuario();
            if (cuenta != null && cuenta.iniciarSesion(usuario, contrasena)) {
                if (cuenta.getRol() == Rol.SOCIO) {
                    menuSocio((Socio) persona);
                } else if (cuenta.getRol() == Rol.ENTRENADOR) {
                    menuEntrenador((Entrenador) persona);
                }
                cuenta.cerrarSesion();
                return;
            }
        }
        System.out.println("Usuario o contrasena incorrectos, o la cuenta esta bloqueada.");
    }

    private void registrarAcceso() {
        try {
            gimnasio.registrarAcceso(leerTexto("Cedula del socio: "));
        } catch (AccesoDenegadoException e) {
            System.out.println("ACCESO DENEGADO: " + e.getMessage());
        }
    }

    // ================= ADMINISTRADOR =================
    private void menuAdministrador() {
        int opcion;
        do {
            System.out.println("\n--- Menu Administrador: " + administrador.getNombreCompleto() + " ---");
            System.out.println("1. Registrar socio");
            System.out.println("2. Registrar entrenador");
            System.out.println("3. Agregar plan");
            System.out.println("4. Crear clase grupal");
            System.out.println("5. Cambiar precio de un plan");
            System.out.println("6. Ver ingresos");
            System.out.println("7. Socios con membresia por vencer");
            System.out.println("8. Activar / bloquear cuenta");
            System.out.println("9. Mostrar todas las personas");
            System.out.println("0. Cerrar sesion");
            opcion = leerEntero("Opcion: ");
            try {
                switch (opcion) {
                    case 1 -> registrarSocio();
                    case 2 -> registrarEntrenador();
                    case 3 -> agregarPlan();
                    case 4 -> crearClase();
                    case 5 -> cambiarPrecioPlan();
                    case 6 -> System.out.printf("Ingresos totales: $%.2f%n", administrador.calcularIngresos());
                    case 7 -> listarPorVencer();
                    case 8 -> activarBloquearCuenta();
                    case 9 -> gimnasio.mostrarPersonas();
                    case 0 -> { }
                    default -> System.out.println("Opcion no valida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void registrarSocio() {
        Socio socio = new Socio(leerTexto("Cedula: "), leerTexto("Nombre: "), leerTexto("Apellido: "),
                leerTexto("Telefono: "), leerTexto("Correo: "));
        socio.setUsuario(new Usuario(leerTexto("Usuario para la cuenta: "), leerTexto("Contrasena: "), Rol.SOCIO));
        administrador.registrarSocio(socio);
        System.out.println("Socio registrado. Total de socios: " + Socio.getTotalSocios());
    }

    private void registrarEntrenador() {
        Entrenador entrenador = new Entrenador(leerTexto("Cedula: "), leerTexto("Nombre: "),
                leerTexto("Apellido: "), leerTexto("Telefono: "), leerTexto("Especialidad: "));
        entrenador.setUsuario(new Usuario(leerTexto("Usuario para la cuenta: "),
                leerTexto("Contrasena: "), Rol.ENTRENADOR));
        administrador.registrarEntrenador(entrenador);
        System.out.println("Entrenador registrado.");
    }

    private void agregarPlan() {
        String nombre = leerTexto("Nombre del plan: ");
        TipoPlan tipo = elegirOpcion("Tipo de plan:", TipoPlan.values());
        double precio = leerDecimal("Precio mensual: ");
        administrador.agregarPlan(new Plan(nombre, tipo, precio));
        System.out.println("Plan agregado.");
    }

    private void crearClase() {
        String nombre = leerTexto("Nombre de la clase: ");
        String horario = leerTexto("Horario (ej. Lun-Mie 18:00): ");
        int cupo = leerEntero("Cupo maximo (1-" + ClaseGrupal.CUPO_MAXIMO_PERMITIDO + "): ");
        TipoEntrenamiento tipo = elegirOpcion("Tipo de entrenamiento:", TipoEntrenamiento.values());
        String cedula = leerTexto("Cedula del entrenador: ");
        ClaseGrupal clase = administrador.crearClase(nombre, horario, cupo, tipo, cedula);
        System.out.println("Clase creada: " + clase);
    }

    private void cambiarPrecioPlan() {
        Plan plan = elegirPlan();
        if (plan != null) {
            administrador.cambiarPrecioPlan(plan, leerDecimal("Nuevo precio mensual: "));
            System.out.println("Precio actualizado: " + plan);
        }
    }

    private void listarPorVencer() {
        List<Socio> lista = administrador.listarSociosPorVencer();
        if (lista.isEmpty()) {
            System.out.println("Ninguna membresia esta por vencer.");
        }
        for (Socio socio : lista) {
            System.out.println("- " + socio.getNombreCompleto() + " | vence en "
                    + socio.getMembresiaActual().getDiasRestantes() + " dia(s)");
        }
    }

    private void activarBloquearCuenta() {
        String cedula = leerTexto("Cedula de la persona: ");
        Persona persona = null;
        for (Persona p : gimnasio.getPersonas()) {
            if (p.getCedula().equals(cedula)) {
                persona = p;
            }
        }
        if (persona == null || persona.getUsuario() == null) {
            System.out.println("No se encontro una cuenta con esa cedula.");
            return;
        }
        Usuario cuenta = persona.getUsuario();
        if (cuenta.isActivo()) {
            administrador.bloquearCuenta(cuenta);
            System.out.println("Cuenta de " + persona.getNombreCompleto() + " BLOQUEADA.");
        } else {
            administrador.activarCuenta(cuenta);
            System.out.println("Cuenta de " + persona.getNombreCompleto() + " ACTIVADA.");
        }
    }

    // ================= SOCIO =================
    private void menuSocio(Socio socio) {
        int opcion;
        do {
            System.out.println("\n--- Menu Socio: " + socio.getNombreCompleto() + " ---");
            System.out.println("1. Ver mis datos");
            System.out.println("2. Ver planes disponibles");
            System.out.println("3. Contratar membresia");
            System.out.println("4. Ver mi membresia actual");
            System.out.println("5. Pagar membresia");
            System.out.println("6. Inscribirme en una clase grupal");
            System.out.println("7. Cambiar contrasena");
            System.out.println("0. Cerrar sesion");
            opcion = leerEntero("Opcion: ");
            try {
                switch (opcion) {
                    case 1 -> socio.mostrarDatos();
                    case 2 -> mostrarPlanes();
                    case 3 -> contratarMembresia(socio);
                    case 4 -> verMembresia(socio);
                    case 5 -> pagar(socio);
                    case 6 -> inscribirEnClase(socio);
                    case 7 -> cambiarContrasena(socio.getUsuario());
                    case 0 -> { }
                    default -> System.out.println("Opcion no valida.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private void contratarMembresia(Socio socio) {
        Plan plan = elegirPlan();
        if (plan == null) {
            return;
        }
        int meses = leerEntero("Meses (" + Membresia.MESES_MINIMOS + "-" + Membresia.MESES_MAXIMOS + "): ");
        Membresia membresia = socio.contratarMembresia(plan, meses);
        System.out.printf("Membresia contratada. Total a pagar: $%.2f%n", membresia.calcularPrecio());
    }

    private void verMembresia(Socio socio) {
        Membresia actual = socio.getMembresiaActual();
        if (actual == null) {
            System.out.println("No tienes una membresia vigente.");
            return;
        }
        System.out.println(actual);
        System.out.println("Dias restantes: " + actual.getDiasRestantes()
                + (actual.estaPorVencer() ? "  (POR VENCER)" : ""));
        for (Pago pago : actual.getPagos()) {
            pago.mostrarPago();
        }
    }

    private void pagar(Socio socio) {
        Membresia actual = socio.getMembresiaActual();
        if (actual == null) {
            System.out.println("No tienes una membresia vigente.");
            return;
        }
        System.out.printf("Saldo pendiente: $%.2f%n", actual.getSaldoPendiente());
        if (actual.getSaldoPendiente() <= 0) {
            System.out.println("Tu membresia ya esta pagada.");
            return;
        }
        double monto = leerDecimal("Monto a pagar: ");
        if (monto <= 0 || monto > actual.getSaldoPendiente() + 0.001) {
            System.out.println("El monto debe ser mayor a 0 y no superar el saldo pendiente.");
            return;
        }
        MetodoPago[] metodos = {new PagoEfectivo(), new PagoTarjeta(), new PagoTransferencia()};
        for (int i = 0; i < metodos.length; i++) {
            System.out.println((i + 1) + ". " + metodos[i].getNombre());
        }
        int op = leerEntero("Metodo de pago: ");
        if (op < 1 || op > metodos.length) {
            System.out.println("Metodo no valido.");
            return;
        }
        Pago pago = actual.registrarPago(monto, metodos[op - 1]); // polimorfismo con la interfaz
        pago.mostrarPago();
    }

    private void inscribirEnClase(Socio socio) {
        List<ClaseGrupal> clases = gimnasio.getClases();
        if (clases.isEmpty()) {
            System.out.println("No hay clases disponibles.");
            return;
        }
        for (int i = 0; i < clases.size(); i++) {
            System.out.println((i + 1) + ". " + clases.get(i));
        }
        int op = leerEntero("Clase: ");
        if (op < 1 || op > clases.size()) {
            System.out.println("Clase no valida.");
            return;
        }
        clases.get(op - 1).inscribirSocio(socio);
        System.out.println("Inscripcion exitosa.");
    }

    // ================= ENTRENADOR =================
    private void menuEntrenador(Entrenador entrenador) {
        int opcion;
        do {
            System.out.println("\n--- Menu Entrenador: " + entrenador.getNombreCompleto() + " ---");
            System.out.println("1. Ver mis datos");
            System.out.println("2. Ver mis clases e inscritos");
            System.out.println("3. Cambiar contrasena");
            System.out.println("0. Cerrar sesion");
            opcion = leerEntero("Opcion: ");
            switch (opcion) {
                case 1 -> entrenador.mostrarDatos();
                case 2 -> verClasesEntrenador(entrenador);
                case 3 -> cambiarContrasena(entrenador.getUsuario());
                case 0 -> { }
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private void verClasesEntrenador(Entrenador entrenador) {
        boolean tiene = false;
        for (ClaseGrupal clase : gimnasio.getClases()) {
            if (clase.getEntrenador() == entrenador) {
                tiene = true;
                System.out.println(clase);
                for (Socio socio : clase.getInscritos()) {
                    System.out.println("   - " + socio.getNombreCompleto());
                }
            }
        }
        if (!tiene) {
            System.out.println("No tienes clases asignadas.");
        }
    }

    // ================= COMUNES =================
    private void cambiarContrasena(Usuario cuenta) {
        boolean ok = cuenta.cambiarContrasena(leerTexto("Contrasena actual: "),
                leerTexto("Nueva contrasena (min. 4): "));
        System.out.println(ok ? "Contrasena actualizada." : "No se pudo cambiar la contrasena.");
    }

    private void mostrarPlanes() {
        List<Plan> planes = gimnasio.getPlanes();
        if (planes.isEmpty()) {
            System.out.println("No hay planes registrados.");
        }
        for (int i = 0; i < planes.size(); i++) {
            System.out.println((i + 1) + ". " + planes.get(i));
        }
    }

    private Plan elegirPlan() {
        List<Plan> planes = gimnasio.getPlanes();
        if (planes.isEmpty()) {
            System.out.println("No hay planes registrados.");
            return null;
        }
        mostrarPlanes();
        int op = leerEntero("Plan: ");
        if (op < 1 || op > planes.size()) {
            System.out.println("Plan no valido.");
            return null;
        }
        return planes.get(op - 1);
    }

    private <T> T elegirOpcion(String titulo, T[] opciones) {
        System.out.println(titulo);
        for (int i = 0; i < opciones.length; i++) {
            System.out.println((i + 1) + ". " + opciones[i]);
        }
        int op;
        do {
            op = leerEntero("Opcion: ");
        } while (op < 1 || op > opciones.length);
        return opciones[op - 1];
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero entero.");
            }
        }
    }

    private double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }
}
