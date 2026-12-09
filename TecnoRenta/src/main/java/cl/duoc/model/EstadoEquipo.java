package cl.duoc.model;

public enum EstadoEquipo {
    DISPONIBLE("Disponible"),
    ARRENDADO("Arrendado"),
    EN_MANTENCION("En mantención");

    private final String descripcion;

    EstadoEquipo(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
