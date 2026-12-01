package ec.edu.unl.gimnasio.app;

import ec.edu.unl.gimnasio.modelo.Administrador;
import ec.edu.unl.gimnasio.modelo.Entrenador;
import ec.edu.unl.gimnasio.modelo.PagoEfectivo;
import ec.edu.unl.gimnasio.modelo.Plan;
import ec.edu.unl.gimnasio.modelo.Rol;
import ec.edu.unl.gimnasio.modelo.Socio;
import ec.edu.unl.gimnasio.modelo.TipoEntrenamiento;
import ec.edu.unl.gimnasio.modelo.TipoPlan;
import ec.edu.unl.gimnasio.modelo.Usuario;
import ec.edu.unl.gimnasio.servicio.Gimnasio;
import ec.edu.unl.gimnasio.vista.MenuConsola;

public class Main {

    public static void main(String[] args) {
        Gimnasio gimnasio = new Gimnasio("You VS You");

        Administrador admin = new Administrador("1100000001", "Ana", "Torres", "0990000001",
                "Gerente", gimnasio);
        admin.setUsuario(new Usuario("admin", "admin123", Rol.ADMINISTRADOR));

        cargarDatosIniciales(admin);

        new MenuConsola(gimnasio, admin).iniciar();
    }

    // Datos de ejemplo para poder probar el sistema desde el inicio
    private static void cargarDatosIniciales(Administrador admin) {
        Plan normal = new Plan("Plan Normal", TipoPlan.NORMAL, 25.00);
        Plan estudiantil = new Plan("Plan Estudiantil", TipoPlan.ESTUDIANTIL, 25.00);
        admin.agregarPlan(normal);
        admin.agregarPlan(estudiantil);

        Entrenador carlos = new Entrenador("1100000002", "Carlos", "Jaramillo", "0990000002", "Crossfit");
        carlos.setUsuario(new Usuario("carlos", "1234", Rol.ENTRENADOR));
        admin.registrarEntrenador(carlos);

        Socio maria = new Socio("1100000003", "Maria", "Lopez", "0990000003", "maria@correo.com");
        maria.setUsuario(new Usuario("maria", "1234", Rol.SOCIO));
        admin.registrarSocio(maria);
        maria.contratarMembresia(normal, 3).registrarPago(30.00, new PagoEfectivo());

        admin.crearClase("Crossfit Nocturno", "Lun-Mie-Vie 19:00", 20,
                TipoEntrenamiento.CROSSFIT, "1100000002");
    }
}
