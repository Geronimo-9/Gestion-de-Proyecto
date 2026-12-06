package main.java.org.example.services;

import main.java.org.example.DataBase.DataBaseProyecto;
import main.java.org.example.Dominio.Actividad;
import main.java.org.example.Dominio.EstadoActividad;
import main.java.org.example.Dominio.FaseProyecto;
import main.java.org.example.Dominio.TipoActividad;
import main.java.org.example.Grafo.GrafoDependencias;
import main.java.org.example.Nodos.NodoArbol;
import main.java.org.example.UX_GUI.Pantallas;
import main.java.org.example.Validadores.ValidacionesSistema;

import java.util.List;
import java.util.Map;

public class ServicioProyectos {

    private final DataBaseProyecto db = new DataBaseProyecto();

    public void registrarFase(FaseProyecto fase, String responsable) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(responsable, "Responsable de fase");
            ValidacionesSistema.validarFaseUnica(db.getFasesRegistradas(), fase);
            db.agregarFase(fase, responsable.trim());
            Pantallas.exito("Fase '" + fase.getNombreLegible() + "' (" + fase.getCodigo() + ") agregada al proyecto.");
        });
    }

    public void registrarTareaOSubtarea(String codigoPadre, String codigo, String nombre, TipoActividad tipo, String responsable) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(codigoPadre, "Código padre");
            ValidacionesSistema.validarTexto(codigo, "Código actividad");
            ValidacionesSistema.validarTexto(nombre, "Nombre actividad");
            ValidacionesSistema.validarTexto(responsable, "Responsable");

            String codNorm = codigo.trim().toUpperCase();
            ValidacionesSistema.validarCodigoNoExiste(db.buscarPorCodigo(codNorm) != null, codNorm);

            Actividad padre = db.buscarPorCodigo(codigoPadre);
            ValidacionesSistema.validarExistencia(padre, "No existe el elemento padre con código: " + codigoPadre);
            ValidacionesSistema.validarJerarquiaPadre(padre, tipo);

            Actividad nueva = new Actividad(codNorm, nombre.trim(), tipo, responsable.trim());
            db.agregarActividadJerarquica(padre.getCodigo(), nueva, true);
            Pantallas.exito(tipo + " '" + codNorm + "' registrada bajo '" + padre.getCodigo() + "' e integrada al grafo.");
        });
    }

    public void listarActividadesTabla() {
        Pantallas.titulo("LISTADO GENERAL DE ACTIVIDADES DEL PROYECTO (CRUDL - MAP)");
        Pantallas.tablaEncabezado();
        for (Actividad a : db.obtenerTodasLasActividades()) {
            Pantallas.tablaFila(a.getCodigo(), a.getNombre(), a.getTipo().name(), a.getResponsable(), a.getEstado().name());
        }
        Pantallas.linea("Total de elementos registrados: " + db.obtenerTodasLasActividades().size());
    }

    public void modificarActividad(String codigo, String nuevoNombre, String nuevoResponsable, String textoEstado) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(codigo, "Código");
            ValidacionesSistema.validarTexto(nuevoNombre, "Nuevo nombre");
            ValidacionesSistema.validarTexto(nuevoResponsable, "Nuevo responsable");

            Actividad act = db.buscarPorCodigo(codigo);
            ValidacionesSistema.validarExistencia(act, "No se encontró ninguna actividad con código: " + codigo);
            EstadoActividad nuevoEstado = ValidacionesSistema.validarYConvertirEstado(textoEstado);

            db.getArbol().modificar(act.getCodigo(), nuevoNombre.trim(), nuevoResponsable.trim(), nuevoEstado);
            Pantallas.exito("Actividad '" + act.getCodigo() + "' actualizada a estado [" + nuevoEstado + "].");
        });
    }

    public void eliminarActividad(String codigo) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(codigo, "Código");
            Actividad act = db.buscarPorCodigo(codigo);
            ValidacionesSistema.validarExistencia(act, "No existe la actividad: " + codigo);
            ValidacionesSistema.validarNoEsRaiz(act);

            List<String> eliminados = db.eliminarElementoCompleto(act.getCodigo());
            Pantallas.exito("Se eliminó '" + act.getCodigo() + "' y sus descendientes en Árbol y Grafo: " + eliminados);
        });
    }

    public void mostrarEstructuraArbol() {
        Pantallas.titulo("ESTRUCTURA JERÁRQUICA DEL PROYECTO (ÁRBOL GENERAL)");
        System.out.println(db.getArbol().generarRepresentacionVisual());
    }

    public void buscarEnArbol(String codigo) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(codigo, "Código");
            Actividad act = db.buscarPorCodigo(codigo);
            ValidacionesSistema.validarExistencia(act, "No se encontró el elemento: " + codigo);

            Actividad padre = db.getArbol().consultarPadre(act.getCodigo());
            List<Actividad> hijos = db.getArbol().consultarHijos(act.getCodigo());

            Pantallas.titulo("DETALLE DEL ELEMENTO EN EL ÁRBOL");
            Pantallas.linea("Elemento : " + act);
            Pantallas.linea("Padre    : " + (padre != null ? padre.getCodigo() + " - " + padre.getNombre() : "Ninguno (Es la Raíz)"));
            Pantallas.linea("Hijos (" + hijos.size() + "): " + (hijos.isEmpty() ? "Sin hijos (Nodo hoja)" : hijos));
        });
    }

    public void mostrarRecorridosArbol() {
        Pantallas.titulo("RECORRIDO 1: EN PROFUNDIDAD / PREORDEN (DFS)");
        Pantallas.linea("Explicación: Visita primero el nodo actual y desciende rama por rama hasta las subtareas");
        Pantallas.linea("             antes de pasar a la siguiente fase (útil para inspeccionar un módulo completo).");
        Pantallas.separadorSimple();
        for (Actividad a : db.getArbol().recorridoProfundidad()) {
            Pantallas.linea("-> " + a);
        }

        Pantallas.titulo("RECORRIDO 2: POR NIVELES / ANCHURA (BFS CON COLA)");
        Pantallas.linea("Explicación: Explora horizontalmente nivel por nivel (Nivel 0: Proyecto -> Nivel 1: Fases");
        Pantallas.linea("             -> Nivel 2: Tareas -> Nivel 3: Subtareas) usando una estructura FIFO (Queue).");
        Pantallas.separadorSimple();
        for (String lineaNivel : db.getArbol().recorridoPorNiveles()) {
            Pantallas.linea(lineaNivel);
        }
    }

    public void consultarNivelYAltura(String codigo) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(codigo, "Código");
            NodoArbol<Actividad> nodo = db.getArbol().buscarNodo(codigo);
            ValidacionesSistema.validarExistencia(nodo, "No existe el elemento: " + codigo);

            int nivel = db.getArbol().consultarNivel(codigo);
            int alturaNodo = db.getArbol().calcularAlturaSubarbol(nodo);
            int alturaTotal = db.getArbol().calcularAlturaArbol();

            Pantallas.titulo("MÉTRICAS JERÁRQUICAS");
            Pantallas.linea("Elemento                 : " + nodo.getDato());
            Pantallas.linea("Nivel en el árbol        : " + nivel + " (Raíz = 0)");
            Pantallas.linea("Altura de su subárbol    : " + alturaNodo + " (distancia a su hoja más lejana)");
            Pantallas.linea("Altura total del proyecto: " + alturaTotal);
        });
    }

    public void registrarElementoEnRed(String codigo, String nombre, String responsable) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(codigo, "Código");
            ValidacionesSistema.validarTexto(nombre, "Nombre");
            ValidacionesSistema.validarTexto(responsable, "Responsable");

            String codNorm = codigo.trim().toUpperCase();
            if (db.getGrafo().existeVertice(codNorm)) {
                throw new IllegalArgumentException("El vértice '" + codNorm + "' ya está registrado en la red.");
            }
            Actividad act = db.buscarPorCodigo(codNorm);
            if (act == null) {
                act = new Actividad(codNorm, nombre.trim(), TipoActividad.TAREA, responsable.trim());
            }
            db.registrarSoloEnGrafo(act);
            Pantallas.exito("Actividad '" + codNorm + "' habilitada como vértice en la red de dependencias.");
        });
    }

    public void crearDependencia(String origen, String destino) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(origen, "Actividad prerrequisito");
            ValidacionesSistema.validarTexto(destino, "Actividad dependiente");

            String o = origen.trim().toUpperCase();
            String d = destino.trim().toUpperCase();
            GrafoDependencias grafo = db.getGrafo();

            ValidacionesSistema.validarDependencia(o, d,
                    grafo.existeVertice(o), grafo.existeVertice(d), grafo.existeConexionDirecta(o, d));

            grafo.agregarConexion(o, d);
            Pantallas.exito("Dependencia creada: [" + o + "] debe completarse antes de iniciar [" + d + "].");
        });
    }

    public void eliminarDependencia(String origen, String destino) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(origen, "Actividad origen");
            ValidacionesSistema.validarTexto(destino, "Actividad destino");

            if (!db.getGrafo().eliminarConexion(origen, destino)) {
                throw new IllegalArgumentException("No existe una dependencia directa entre " + origen + " y " + destino);
            }
            Pantallas.exito("Dependencia eliminada: " + origen.toUpperCase() + " -X-> " + destino.toUpperCase());
        });
    }

    public void mostrarConexionesVertice(String codigo) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(codigo, "Código");
            String cod = codigo.trim().toUpperCase();
            GrafoDependencias grafo = db.getGrafo();
            if (!grafo.existeVertice(cod)) {
                throw new IllegalArgumentException("La actividad '" + cod + "' no pertenece a la red.");
            }

            Pantallas.titulo("CONEXIONES Y GRADOS EN EL GRAFO: " + cod);
            Pantallas.linea("Prerrequisitos (Grado entrada = " + grafo.gradoEntrada(cod) + "): " + grafo.consultarConexionesEntrada(cod));
            Pantallas.linea("Desbloquea a   (Grado salida  = " + grafo.gradoSalida(cod) + "): " + grafo.consultarConexionesSalida(cod));
        });
    }

    public void ejecutarBFSGrafo(String inicio) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(inicio, "Código inicial");
            List<String> niveles = db.getGrafo().recorridoBFS(inicio);
            if (niveles.isEmpty()) {
                throw new IllegalArgumentException("La actividad '" + inicio + "' no existe en el grafo.");
            }
            Pantallas.titulo("RECORRIDO BFS (EXPLORACIÓN POR ANCHURA DESDE " + inicio.toUpperCase() + ")");
            Pantallas.linea("Estrategia: Usa una Cola (FIFO) para descubrir primero las actividades bloqueadas");
            Pantallas.linea("            directamente (Nivel 1) y luego las indirectas por oleadas de distancia.");
            Pantallas.separadorSimple();
            niveles.forEach(Pantallas::linea);
        });
    }

    public void ejecutarDFSGrafo(String inicio) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(inicio, "Código inicial");
            List<String> ruta = db.getGrafo().recorridoDFS(inicio);
            if (ruta.isEmpty()) {
                throw new IllegalArgumentException("La actividad '" + inicio + "' no existe en el grafo.");
            }
            Pantallas.titulo("RECORRIDO DFS (EXPLORACIÓN EN PROFUNDIDAD DESDE " + inicio.toUpperCase() + ")");
            Pantallas.linea("Estrategia: Sigue una cadena de dependencias hasta el final antes de retroceder");
            Pantallas.linea("            (backtracking) a explorar ramas alternativas.");
            Pantallas.separadorSimple();
            Pantallas.linea(String.join(" -> ", ruta));
        });
    }

    public void buscarCaminoDependencia(String origen, String destino) {
        ejecutar(() -> {
            ValidacionesSistema.validarTexto(origen, "Origen");
            ValidacionesSistema.validarTexto(destino, "Destino");
            List<String> camino = db.getGrafo().buscarCamino(origen, destino);

            Pantallas.titulo("BÚSQUEDA DE RUTA DE DEPENDENCIA (CAMINO MÁS CORTO EN SALTOS)");
            if (camino.isEmpty()) {
                Pantallas.linea("No existe una cadena de dependencia entre " + origen.toUpperCase() + " y " + destino.toUpperCase());
            } else {
                Pantallas.linea("Ruta encontrada (" + (camino.size() - 1) + " salto/s): " + String.join(" -> ", camino));
            }
        });
    }

    public void verificarCiclosProyecto() {
        List<String> ciclo = db.getGrafo().detectarCiclo();
        Pantallas.titulo("DIAGNÓSTICO DE DEPENDENCIAS CIRCULARES (DETECCIÓN DE CICLOS)");
        if (ciclo.isEmpty()) {
            Pantallas.exito("Proyecto válido (Grafo Acíclico Dirigido): No existen dependencias circulares.");
        } else {
            Pantallas.error("¡BLOQUEO DETECTADO! Dependencia circular encontrada: " + String.join(" -> ", ciclo));
        }
    }

    public void mostrarResumenCompleto() {
        mostrarEstructuraArbol();
        listarActividadesTabla();
        Pantallas.titulo("RED COMPLETA DE DEPENDENCIAS (LISTA DE ADYACENCIA)");
        for (Map.Entry<String, List<String>> entry : db.getGrafo().obtenerMapaAdyacencias().entrySet()) {
            Pantallas.linea(String.format("%-8s ---> %s", entry.getKey(), entry.getValue()));
        }
        verificarCiclosProyecto();
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException e) {
            Pantallas.error(e.getMessage());
        }
    }
}