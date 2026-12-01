package ec.edu.unl.gimnasio.modelo;

public abstract class Persona {

    public static final int LONGITUD_CEDULA = 10;
    public static final int LONGITUD_TELEFONO = 10;

    private final String cedula;
    private String nombre;
    private String apellido;
    private String telefono;
    private Usuario usuario;

    public Persona(String cedula, String nombre, String apellido, String telefono) {
        if (cedula == null || !cedula.matches("\\d{" + LONGITUD_CEDULA + "}")) {
            throw new IllegalArgumentException("La cedula debe tener " + LONGITUD_CEDULA + " digitos.");
        }
        this.cedula = cedula;
        setNombre(nombre);
        setApellido(apellido);
        setTelefono(telefono);
    }

    // Metodos abstractos: cada subclase los implementa a su manera (polimorfismo)
    public abstract String getRol();

    public abstract void mostrarDatos();

    public void setNombre(String nombre) {
        this.nombre = validarTextoObligatorio(nombre, "nombre");
    }

    public void setApellido(String apellido) {
        this.apellido = validarTextoObligatorio(apellido, "apellido");
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("\\d{" + LONGITUD_TELEFONO + "}")) {
            throw new IllegalArgumentException("El telefono debe tener " + LONGITUD_TELEFONO + " digitos.");
        }
        this.telefono = telefono;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    protected static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
