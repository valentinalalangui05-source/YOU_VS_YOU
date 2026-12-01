package ec.edu.unl.gimnasio.modelo;

public class Entrenador extends Persona {

    private String especialidad;

    public Entrenador(String cedula, String nombre, String apellido, String telefono, String especialidad) {
        super(cedula, nombre, apellido, telefono);
        setEspecialidad(especialidad);
    }

    @Override
    public String getRol() {
        return "ENTRENADOR";
    }

    @Override
    public void mostrarDatos() {
        System.out.println("[ENTRENADOR] " + getNombreCompleto() + " | Cedula: " + getCedula()
                + " | Tel: " + getTelefono() + " | Especialidad: " + especialidad);
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = validarTextoObligatorio(especialidad, "especialidad");
    }

    public String getEspecialidad() {
        return especialidad;
    }
}
