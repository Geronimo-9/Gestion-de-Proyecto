package main.java.org.example.DataBase;

import main.java.org.example.Arbol.ArbolProyectos;
import main.java.org.example.Dominio.Actividad;
import main.java.org.example.Dominio.FaseProyecto;
import main.java.org.example.Dominio.TipoActividad;
import main.java.org.example.Grafo.GrafoDependencias;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DataBaseProyecto {

    private final ArbolProyectos arbol;
    private final GrafoDependencias grafo;
    private final Set<FaseProyecto> fasesRegistradas;
    private final Map<String, Actividad> indiceActividades;

    public DataBaseProyecto() {
        Actividad raiz = new Actividad("PROY-01", "Plataforma Académica Web", TipoActividad.PROYECTO, "Director TI");
        this.arbol = new ArbolProyectos(raiz);
        this.grafo = new GrafoDependencias();
        this.fasesRegistradas = new LinkedHashSet<>();
        this.indiceActividades = new LinkedHashMap<>();

        this.indiceActividades.put(raiz.getCodigo(), raiz);
        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        agregarFase(FaseProyecto.DISENO, "Líder Arquitectura");
        agregarFase(FaseProyecto.DESARROLLO, "Líder Backend");
        agregarFase(FaseProyecto.PRUEBAS, "Líder QA");

        agregarActividadJerarquica(FaseProyecto.DISENO.getCodigo(),
                new Actividad("T-01", "Modelar Base de Datos", TipoActividad.TAREA, "Ana Torres"), true);
        agregarActividadJerarquica(FaseProyecto.DISENO.getCodigo(),
                new Actividad("T-02", "Diseñar Mockups UI", TipoActividad.TAREA, "Carlos Ruiz"), true);
        agregarActividadJerarquica(FaseProyecto.DESARROLLO.getCodigo(),
                new Actividad("T-03", "Implementar API REST", TipoActividad.TAREA, "Luis Gómez"), true);
        agregarActividadJerarquica(FaseProyecto.PRUEBAS.getCodigo(),
                new Actividad("T-04", "Ejecutar Pruebas Integración", TipoActividad.TAREA, "Sofía Méndez"), true);

        agregarActividadJerarquica("T-01",
                new Actividad("SUB-01", "Crear script SQL tablas", TipoActividad.SUBTAREA, "Ana Torres"), true);
        agregarActividadJerarquica("T-03",
                new Actividad("SUB-02", "Configurar seguridad JWT", TipoActividad.SUBTAREA, "Luis Gómez"), true);

        grafo.agregarConexion("T-01", "SUB-01");
        grafo.agregarConexion("SUB-01", "T-03");
        grafo.agregarConexion("T-02", "T-03");
        grafo.agregarConexion("T-03", "SUB-02");
        grafo.agregarConexion("SUB-02", "T-04");
    }

    public void agregarFase(FaseProyecto fase, String responsable) {
        Actividad actFase = new Actividad(fase.getCodigo(), fase.getNombreLegible(), TipoActividad.FASE, responsable);
        arbol.insertar("PROY-01", actFase);
        fasesRegistradas.add(fase);
        indiceActividades.put(actFase.getCodigo(), actFase);
    }

    public boolean agregarActividadJerarquica(String codigoPadre, Actividad actividad, boolean incluirEnGrafo) {
        boolean insertado = arbol.insertar(codigoPadre, actividad);
        if (insertado) {
            indiceActividades.put(actividad.getCodigo().toUpperCase(), actividad);
            if (incluirEnGrafo) {
                grafo.agregarVertice(actividad.getCodigo());
            }
        }
        return insertado;
    }

    public boolean registrarSoloEnGrafo(Actividad actividad) {
        indiceActividades.putIfAbsent(actividad.getCodigo().toUpperCase(), actividad);
        return grafo.agregarVertice(actividad.getCodigo());
    }

    public List<String> eliminarElementoCompleto(String codigo) {
        String cod = codigo.trim().toUpperCase();
        List<String> eliminados = arbol.eliminarSubarbol(cod);
        for (String id : eliminados) {
            indiceActividades.remove(id.toUpperCase());
            grafo.eliminarVertice(id);
            for (FaseProyecto f : FaseProyecto.values()) {
                if (f.getCodigo().equalsIgnoreCase(id)) {
                    fasesRegistradas.remove(f);
                }
            }
        }
        return eliminados;
    }

    public Actividad buscarPorCodigo(String codigo) {
        return indiceActividades.get(codigo.trim().toUpperCase());
    }

    public Collection<Actividad> obtenerTodasLasActividades() {
        return indiceActividades.values();
    }

    public ArbolProyectos getArbol() { return arbol; }
    public GrafoDependencias getGrafo() { return grafo; }
    public Set<FaseProyecto> getFasesRegistradas() { return fasesRegistradas; }
}