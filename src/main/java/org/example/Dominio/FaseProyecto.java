package main.java.org.example.Dominio;

public enum FaseProyecto {
    INICIO("FASE-INI", "Inicio y Planificación"),
    DISENO("FASE-DIS", "Diseño y Arquitectura"),
    DESARROLLO("FASE-DES", "Desarrollo e Implementación"),
    PRUEBAS("FASE-PRU", "Pruebas y Calidad"),
    DESPLIEGUE("FASE-DEP", "Despliegue y Cierre");

    private final String codigo;
    private final String nombreLegible;

    FaseProyecto(String codigo, String nombreLegible) {
        this.codigo = codigo;
        this.nombreLegible = nombreLegible;
    }

    public String getCodigo() { return codigo; }
    public String getNombreLegible() { return nombreLegible; }
}