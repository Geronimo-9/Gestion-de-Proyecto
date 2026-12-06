
package main.java.org.example.Controllers;

import main.java.org.example.DataBase.DataBaseUsuario;
import main.java.org.example.Dominio.FaseProyecto;
import main.java.org.example.Dominio.TipoActividad;
import main.java.org.example.Dominio.Usuario;
import main.java.org.example.UX_GUI.Pantallas;
import main.java.org.example.services.ServicioProyectos;

import java.util.Scanner;

public class ControladorMenu {

    private final ServicioProyectos servicio = new ServicioProyectos();
    private final DataBaseUsuario dbUsuario = new DataBaseUsuario();
    private final Scanner sc = new Scanner(System.in);

    public void iniciar() {
        Usuario sesion = autenticarUsuario();
        int opcion;
        do {
            Pantallas.menuPrincipal(sesion.getUsername(), sesion.getRol());
            opcion = leerEntero();
            switch (opcion) {
                case 1 -> flujoRegistroJerarquico();
                case 2 -> servicio.mostrarEstructuraArbol();
                case 3 -> servicio.listarActividadesTabla();
                case 4 -> servicio.buscarEnArbol(leerTexto("Código del elemento a buscar (ej. T-01)"));
                case 5 -> servicio.mostrarRecorridosArbol();
                case 6 -> servicio.consultarNivelYAltura(leerTexto("Código del elemento"));
                case 7 -> flujoModificarOEliminar();
                case 8 -> servicio.registrarElementoEnRed(
                        leerTexto("Código actividad (ej. T-05)"),
                        leerTexto("Nombre actividad"),
                        leerTexto("Responsable"));
                case 9 -> servicio.crearDependencia(
                        leerTexto("Actividad prerrequisito (Origen)"),
                        leerTexto("Actividad que depende de ella (Destino)"));
                case 10 -> servicio.eliminarDependencia(
                        leerTexto("Actividad origen"),
                        leerTexto("Actividad destino"));
                case 11 -> servicio.mostrarConexionesVertice(leerTexto("Código de la actividad"));
                case 12 -> servicio.ejecutarBFSGrafo(leerTexto("Actividad inicial para BFS"));
                case 13 -> servicio.ejecutarDFSGrafo(leerTexto("Actividad inicial para DFS"));
                case 14 -> servicio.buscarCaminoDependencia(
                        leerTexto("Actividad origen"),
                        leerTexto("Actividad destino"));
                case 15 -> servicio.verificarCiclosProyecto();
                case 16 -> servicio.mostrarResumenCompleto();
                case 0 -> Pantallas.exito("Saliendo del sistema de Gestión de Proyectos...");
                default -> Pantallas.error("Opción inválida.");
            }
        } while (opcion != 0);
    }

    private Usuario autenticarUsuario() {
        Pantallas.pantallaLogin();
        while (true) {
            String user = leerTexto("Usuario");
            String pass = leerTexto("Contraseña");
            Usuario autenticado = dbUsuario.autenticar(user, pass);
            if (autenticado != null) {
                Pantallas.exito("Bienvenido, " + autenticado.getUsername() + " (" + autenticado.getRol() + ")");
                return autenticado;
            }
            Pantallas.error("Credenciales incorrectas. Intente nuevamente.");
        }
    }

    private void flujoRegistroJerarquico() {
        Pantallas.linea("¿Qué desea registrar?  1. Fase (Única)  |  2. Tarea (en Fase)  |  3. Subtarea (en Tarea)");
        int tipo = leerEntero();
        if (tipo == 1) {
            Pantallas.mostrarFasesDisponibles();
            int idx = leerEntero() - 1;
            FaseProyecto[] fases = FaseProyecto.values();
            if (idx < 0 || idx >= fases.length) {
                Pantallas.error("Fase seleccionada inválida.");
                return;
            }
            servicio.registrarFase(fases[idx], leerTexto("Responsable de la fase"));
        } else if (tipo == 2 || tipo == 3) {
            TipoActividad tipoAct = (tipo == 2) ? TipoActividad.TAREA : TipoActividad.SUBTAREA;
            String ejemploPadre = (tipo == 2) ? "ej. FASE-DES" : "ej. T-01";
            servicio.registrarTareaOSubtarea(
                    leerTexto("Código del nodo padre (" + ejemploPadre + ")"),
                    leerTexto("Código nuevo (ej. T-05 o SUB-03)"),
                    leerTexto("Nombre"),
                    tipoAct,
                    leerTexto("Responsable")
            );
        } else {
            Pantallas.error("Tipo no válido.");
        }
    }

    private void flujoModificarOEliminar() {
        Pantallas.linea("1. Modificar actividad  |  2. Eliminar actividad (y sus descendientes)");
        int op = leerEntero();
        if (op == 1) {
            servicio.modificarActividad(
                    leerTexto("Código de la actividad"),
                    leerTexto("Nuevo nombre"),
                    leerTexto("Nuevo responsable"),
                    leerTexto("Nuevo estado (PENDIENTE / EN_PROGRESO / COMPLETADA / BLOQUEADA)")
            );
        } else if (op == 2) {
            servicio.eliminarActividad(leerTexto("Código a eliminar"));
        }
    }

    private String leerTexto(String etiqueta) {
        Pantallas.solicitar(etiqueta);
        return sc.nextLine();
    }

    private int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                Pantallas.error("Ingrese un número válido.");
                Pantallas.solicitar("Intente de nuevo");
            }
        }
    }
}