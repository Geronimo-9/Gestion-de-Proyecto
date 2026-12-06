package main.java.org.example.Dominio;

import java.util.Objects;

public class Actividad {

    private final String codigo;
    private String nombre;
    private TipoActividad tipo;
    private String responsable;
    private EstadoActividad estado;

    public Actividad(String codigo, String nombre, TipoActividad tipo, String responsable) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
        this.responsable = responsable;
        this.estado = EstadoActividad.PENDIENTE;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public TipoActividad getTipo() { return tipo; }
    public void setTipo(TipoActividad tipo) { this.tipo = tipo; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public EstadoActividad getEstado() { return estado; }
    public void setEstado(EstadoActividad estado) { this.estado = estado; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - Resp: %s [%s]",
                codigo, nombre, tipo, responsable, estado);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Actividad that)) return false;
        return Objects.equals(codigo.toUpperCase(), that.codigo.toUpperCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo.toUpperCase());
    }
}