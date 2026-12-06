package main.java.org.example.UX_GUI;

import main.java.org.example.Dominio.FaseProyecto;

public class Pantallas {

    private static final String DOBLE = "=".repeat(96);
    private static final String SIMPLE = "-".repeat(96);

    public static void pantallaLogin() {
        titulo("ACCESO AL SISTEMA DE GESTIÓN DE PROYECTOS");
        linea("Usuarios de prueba -> admin / 1234  |  gestor / proyectos2026");
        separadorSimple();
    }

    public static void menuPrincipal(String nombreUsuario, String rol) {
        System.out.println("\n" + DOBLE);
        System.out.println("  GESTIÓN DE PROYECTOS (ÁRBOL + GRAFO) | Sesión: " + nombreUsuario + " (" + rol + ")");
        System.out.println(DOBLE);
        System.out.println("  --- GESTIÓN JERÁRQUICA Y CRUDL (ÁRBOL GENERAL + MAP/SET) ---");
        System.out.println("   1. Registrar fase, tarea o subtarea en el proyecto");
        System.out.println("   2. Consultar estructura jerárquica completa (Árbol visual)");
        System.out.println("   3. Listar todas las actividades en tabla (CRUDL)");
        System.out.println("   4. Buscar elemento en el árbol (padre e hijos)");
        System.out.println("   5. Mostrar recorridos del árbol (Profundidad y Niveles)");
        System.out.println("   6. Consultar nivel y altura de un elemento");
        System.out.println("   7. Modificar o eliminar elemento del proyecto");
        System.out.println("  --- RED DE DEPENDENCIAS (GRAFO DIRIGIDO) ---");
        System.out.println("   8. Registrar actividad en la red de dependencias");
        System.out.println("   9. Crear dependencia entre actividades (A -> B)");
        System.out.println("  10. Eliminar dependencia entre actividades");
        System.out.println("  11. Mostrar conexiones y grados de entrada/salida");
        System.out.println("  12. Ejecutar BFS (oleadas de impacto por niveles)");
        System.out.println("  13. Ejecutar DFS (cadena de dependencia en profundidad)");
        System.out.println("  14. Buscar camino de dependencia entre dos actividades");
        System.out.println("  15. Detectar dependencias circulares (Ciclos)");
        System.out.println("  16. Mostrar información completa del sistema");
        System.out.println("   0. Salir");
        System.out.println(SIMPLE);
        solicitar("Seleccione una opción");
    }

    public static void tablaEncabezado() {
        System.out.printf("  %-10s %-30s %-12s %-20s %-14s%n",
                "CÓDIGO", "NOMBRE", "TIPO", "RESPONSABLE", "ESTADO");
        System.out.println(SIMPLE);
    }

    public static void tablaFila(String codigo, String nombre, String tipo, String responsable, String estado) {
        System.out.printf("  %-10s %-30s %-12s %-20s %-14s%n",
                codigo, nombre, tipo, responsable, estado);
    }

    public static void mostrarFasesDisponibles() {
        FaseProyecto[] fases = FaseProyecto.values();
        for (int i = 0; i < fases.length; i++) {
            System.out.println("    " + (i + 1) + ". " + fases[i].getNombreLegible() + " [" + fases[i].getCodigo() + "]");
        }
    }

    public static void titulo(String texto) {
        System.out.println("\n" + DOBLE);
        System.out.println("  " + texto);
        System.out.println(DOBLE);
    }

    public static void separadorSimple() {
        System.out.println(SIMPLE);
    }

    public static void linea(String texto) {
        System.out.println("  " + texto);
    }

    public static void exito(String mensaje) {
        System.out.println("\n  [OK] " + mensaje);
    }

    public static void error(String mensaje) {
        System.out.println("\n  [ERROR] " + mensaje);
    }

    public static void solicitar(String etiqueta) {
        System.out.print("  " + etiqueta + ": ");
    }
}