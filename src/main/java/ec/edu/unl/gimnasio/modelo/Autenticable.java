package ec.edu.unl.gimnasio.modelo;

public interface Autenticable {

    boolean iniciarSesion(String usuario, String contrasena);

    void cerrarSesion();
}
