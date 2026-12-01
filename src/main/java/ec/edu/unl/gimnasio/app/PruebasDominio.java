package ec.edu.unl.gimnasio.app;

import ec.edu.unl.gimnasio.excepciones.AccesoDenegadoException;
import ec.edu.unl.gimnasio.modelo.Administrador;
import ec.edu.unl.gimnasio.modelo.ClaseGrupal;
import ec.edu.unl.gimnasio.modelo.Entrenador;
import ec.edu.unl.gimnasio.modelo.EstadoMembresia;
import ec.edu.unl.gimnasio.modelo.Membresia;
import ec.edu.unl.gimnasio.modelo.PagoTarjeta;
import ec.edu.unl.gimnasio.modelo.Plan;
import ec.edu.unl.gimnasio.modelo.Rol;
import ec.edu.unl.gimnasio.modelo.Socio;
import ec.edu.unl.gimnasio.modelo.TipoEntrenamiento;
import ec.edu.unl.gimnasio.modelo.TipoPlan;
import ec.edu.unl.gimnasio.modelo.Usuario;
import ec.edu.unl.gimnasio.servicio.Gimnasio;
import java.time.LocalDate;

// Pruebas sencillas de las reglas del dominio (se ejecuta como un main aparte)
public class PruebasDominio {

    private static int correctas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        Gimnasio gimnasio = new Gimnasio("Gimnasio de prueba");
        Administrador admin = new Administrador("1199999999", "Admin", "Prueba", "0999999999", "Gerente", gimnasio);
        Plan normal = new Plan("Normal", TipoPlan.NORMAL, 20);
        Plan estudiantil = new Plan("Estudiantil", TipoPlan.ESTUDIANTIL, 20);
        admin.agregarPlan(normal);
        admin.agregarPlan(estudiantil);

        // 1. Descuento por meses: 6 meses x $20 = 120, menos 10% = 108
        Socio s1 = new Socio("1100000011", "Luis", "Perez", "0990000011", "luis@correo.com");
        admin.registrarSocio(s1);
        Membresia m1 = s1.contratarMembresia(normal, 6);
        verificar("Descuento 6 meses = $108", Math.abs(m1.calcularPrecio() - 108) < 0.01);

        // 2. Descuento estudiantil: 3 meses x $20 = 60, menos 20% = 48
        Socio s2 = new Socio("1100000012", "Eva", "Ruiz", "0990000012", "eva@correo.com");
        admin.registrarSocio(s2);
        Membresia m2 = s2.contratarMembresia(estudiantil, 3);
        verificar("Descuento estudiantil = $48", Math.abs(m2.calcularPrecio() - 48) < 0.01);

        // 3. Pagos y saldo pendiente
        m2.registrarPago(20, new PagoTarjeta());
        verificar("Saldo pendiente = $28", Math.abs(m2.getSaldoPendiente() - 28) < 0.01);
        verificar("Ingresos del gimnasio = $20", Math.abs(admin.calcularIngresos() - 20) < 0.01);
        verificar("No se puede pagar mas del saldo", lanzaError(() -> m2.registrarPago(100, new PagoTarjeta())));

        // 4. Meses fuera de rango
        Socio s3 = new Socio("1100000013", "Juan", "Mora", "0990000013", "juan@correo.com");
        admin.registrarSocio(s3);
        verificar("No se aceptan 13 meses", lanzaError(() -> s3.contratarMembresia(normal, 13)));

        // 5. Cedula y telefono invalidos
        verificar("Cedula con 9 digitos es invalida",
                lanzaError(() -> new Socio("123456789", "A", "B", "0990000000", "a@b.com")));
        verificar("Cedula repetida no se registra", lanzaError(() -> admin.registrarSocio(
                new Socio("1100000011", "Otro", "Socio", "0990000099", "otro@correo.com"))));

        // 6. Membresia que vence pronto
        Socio s4 = new Socio("1100000014", "Rosa", "Vega", "0990000014", "rosa@correo.com");
        admin.registrarSocio(s4);
        s4.contratarMembresia(normal, 1, LocalDate.now().minusMonths(1).plusDays(2));
        verificar("Rosa aparece en socios por vencer", admin.listarSociosPorVencer().contains(s4));

        // 7. Clases grupales y cupos
        Entrenador e1 = new Entrenador("1100000015", "Pedro", "Ortiz", "0990000015", "Box");
        admin.registrarEntrenador(e1);
        ClaseGrupal clase = admin.crearClase("Box", "Mar 18:00", 1, TipoEntrenamiento.BOX, "1100000015");
        clase.inscribirSocio(s1);
        verificar("Clase llena no acepta mas socios", lanzaError(() -> clase.inscribirSocio(s2)));
        verificar("Socio sin membresia no se inscribe",
                lanzaError(() -> admin.crearClase("Funcional", "Jue 7:00", 5, TipoEntrenamiento.FUNCIONAL,
                        "1100000015").inscribirSocio(s3)));

        // 8. Acceso al gimnasio
        verificar("Socio con membresia entra", !lanzaAcceso(gimnasio, "1100000011"));
        verificar("Socio sin membresia no entra", lanzaAcceso(gimnasio, "1100000013"));
        m1.cambiarEstado(EstadoMembresia.SUSPENDIDA);
        verificar("Membresia suspendida no deja entrar", lanzaAcceso(gimnasio, "1100000011"));

        // 9. Cuentas de usuario
        Usuario cuenta = new Usuario("luis", "1234", Rol.SOCIO);
        verificar("Login correcto", cuenta.iniciarSesion("luis", "1234"));
        admin.bloquearCuenta(cuenta);
        verificar("Cuenta bloqueada no inicia sesion", !cuenta.iniciarSesion("luis", "1234"));
        admin.activarCuenta(cuenta);
        verificar("Cambio de contrasena con clave incorrecta falla", !cuenta.cambiarContrasena("0000", "abcd"));

        // 10. Polimorfismo
        System.out.println("\nPolimorfismo con mostrarPersonas():");
        gimnasio.mostrarPersonas();

        System.out.println("\nResultado: " + correctas + " correctas, " + fallidas + " fallidas.");
    }

    private static void verificar(String descripcion, boolean condicion) {
        if (condicion) {
            correctas++;
            System.out.println("[OK]    " + descripcion);
        } else {
            fallidas++;
            System.out.println("[FALLA] " + descripcion);
        }
    }

    private static boolean lanzaError(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return true;
        }
    }

    private static boolean lanzaAcceso(Gimnasio gimnasio, String cedula) {
        try {
            gimnasio.registrarAcceso(cedula);
            return false;
        } catch (AccesoDenegadoException e) {
            return true;
        }
    }
}
