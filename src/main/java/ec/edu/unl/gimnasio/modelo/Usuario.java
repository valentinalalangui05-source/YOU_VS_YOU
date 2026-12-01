package ec.edu.unl.gimnasio.modelo;

public class Usuario implements Autenticable {

    private String usuario;
    private String contrasena;
    private boolean activo;
    private Rol rol;

    public Usuario(String usuario, String contrasena, Rol rol) {
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("El usuario es obligatorio.");
        }
        if (contrasena == null || contrasena.length() < 4) {
            throw new IllegalArgumentException("La contrasena debe tener al menos 4 caracteres.");
        }
        this.usuario = usuario.trim();
        this.contrasena = contrasena;
        this.rol = rol;
        this.activo = true;
    }

    @Override
    public boolean iniciarSesion(String usuario, String contrasena) {
        return activo && this.usuario.equals(usuario) && this.contrasena.equals(contrasena);
    }

    @Override
    public void cerrarSesion() {
        System.out.println("Sesion de " + usuario + " cerrada.");
    }

    public boolean cambiarContrasena(String actual, String nueva) {
        if (!contrasena.equals(actual) || nueva == null || nueva.length() < 4) {
            return false;
        }
        contrasena = nueva;
        return true;
    }

    public void activar() {
        activo = true;
    }

    public void bloquear() {
        activo = false;
    }

    public String getUsuario() {
        return usuario;
    }

    public boolean isActivo() {
        return activo;
    }

    public Rol getRol() {
        return rol;
    }
}
