package ec.edu.unl.gimnasio.modelo;

import java.util.ArrayList;
import java.util.List;

public class ClaseGrupal {

    public static final int CUPO_MAXIMO_PERMITIDO = 30;

    private String nombre;
    private String horario;
    private final int cupoMaximo;
    private final Entrenador entrenador;
    private final List<Socio> inscritos;
    private TipoEntrenamiento tipo;

    public ClaseGrupal(String nombre, String horario, int cupoMaximo, TipoEntrenamiento tipo, Entrenador entrenador) {
        if (cupoMaximo < 1 || cupoMaximo > CUPO_MAXIMO_PERMITIDO) {
            throw new IllegalArgumentException("El cupo debe estar entre 1 y " + CUPO_MAXIMO_PERMITIDO + ".");
        }
        if (entrenador == null) {
            throw new IllegalArgumentException("La clase necesita un entrenador.");
        }
        setNombre(nombre);
        setHorario(horario);
        this.cupoMaximo = cupoMaximo;
        this.tipo = tipo;
        this.entrenador = entrenador;
        this.inscritos = new ArrayList<>();
    }

    public void inscribirSocio(Socio socio) {
        if (!hayCupo()) {
            throw new IllegalStateException("La clase " + nombre + " no tiene cupos disponibles.");
        }
        if (inscritos.contains(socio)) {
            throw new IllegalStateException("El socio ya esta inscrito en esta clase.");
        }
        if (!socio.tieneMembresiaVigente()) {
            throw new IllegalStateException("El socio necesita una membresia vigente para inscribirse.");
        }
        inscritos.add(socio);
    }

    public boolean hayCupo() {
        return inscritos.size() < cupoMaximo;
    }

    public int getCuposDisponibles() {
        return cupoMaximo - inscritos.size();
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la clase es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public void setHorario(String horario) {
        if (horario == null || horario.isBlank()) {
            throw new IllegalArgumentException("El horario es obligatorio.");
        }
        this.horario = horario.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public Entrenador getEntrenador() {
        return entrenador;
    }

    public List<Socio> getInscritos() {
        return new ArrayList<>(inscritos);
    }

    @Override
    public String toString() {
        return nombre + " (" + tipo + ") | " + horario + " | Entrenador: " + entrenador.getNombreCompleto()
                + " | Cupos: " + getCuposDisponibles() + "/" + cupoMaximo;
    }
}
