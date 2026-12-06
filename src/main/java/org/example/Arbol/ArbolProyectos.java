
package main.java.org.example.Arbol;

import main.java.org.example.Dominio.Actividad;
import main.java.org.example.Dominio.EstadoActividad;
import main.java.org.example.Nodos.NodoArbol;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ArbolProyectos {

    private NodoArbol<Actividad> raiz;

    public ArbolProyectos(Actividad proyectoRaiz) {
        this.raiz = new NodoArbol<>(proyectoRaiz);
    }

    public NodoArbol<Actividad> getRaiz() {
        return raiz;
    }

    public boolean insertar(String codigoPadre, Actividad nuevaActividad) {
        NodoArbol<Actividad> padre = buscarNodo(codigoPadre);
        if (padre == null) return false;
        padre.agregarHijo(new NodoArbol<>(nuevaActividad));
        return true;
    }

    public NodoArbol<Actividad> buscarNodo(String codigo) {
        return buscarRecursivo(raiz, codigo.trim());
    }

    private NodoArbol<Actividad> buscarRecursivo(NodoArbol<Actividad> actual, String codigo) {
        if (actual == null) return null;
        if (actual.getDato().getCodigo().equalsIgnoreCase(codigo)) {
            return actual;
        }
        for (NodoArbol<Actividad> hijo : actual.getHijos()) {
            NodoArbol<Actividad> encontrado = buscarRecursivo(hijo, codigo);
            if (encontrado != null) return encontrado;
        }
        return null;
    }

    public boolean modificar(String codigo, String nuevoNombre, String nuevoResponsable, EstadoActividad nuevoEstado) {
        NodoArbol<Actividad> nodo = buscarNodo(codigo);
        if (nodo == null) return false;
        Actividad act = nodo.getDato();
        act.setNombre(nuevoNombre);
        act.setResponsable(nuevoResponsable);
        act.setEstado(nuevoEstado);
        return true;
    }

    public List<String> eliminarSubarbol(String codigo) {
        List<String> codigosEliminados = new ArrayList<>();
        NodoArbol<Actividad> objetivo = buscarNodo(codigo);
        if (objetivo == null || objetivo == raiz) {
            return codigosEliminados;
        }
        recolectarCodigosSubarbol(objetivo, codigosEliminados);
        objetivo.getPadre().getHijos().remove(objetivo);
        objetivo.setPadre(null);
        return codigosEliminados;
    }

    private void recolectarCodigosSubarbol(NodoArbol<Actividad> nodo, List<String> lista) {
        lista.add(nodo.getDato().getCodigo());
        for (NodoArbol<Actividad> hijo : nodo.getHijos()) {
            recolectarCodigosSubarbol(hijo, lista);
        }
    }

    public List<Actividad> consultarHijos(String codigo) {
        NodoArbol<Actividad> nodo = buscarNodo(codigo);
        List<Actividad> hijos = new ArrayList<>();
        if (nodo != null) {
            for (NodoArbol<Actividad> h : nodo.getHijos()) {
                hijos.add(h.getDato());
            }
        }
        return hijos;
    }

    public Actividad consultarPadre(String codigo) {
        NodoArbol<Actividad> nodo = buscarNodo(codigo);
        if (nodo == null || nodo.getPadre() == null) return null;
        return nodo.getPadre().getDato();
    }

    public int consultarNivel(String codigo) {
        NodoArbol<Actividad> nodo = buscarNodo(codigo);
        if (nodo == null) return -1;
        int nivel = 0;
        NodoArbol<Actividad> actual = nodo;
        while (actual.getPadre() != null) {
            nivel++;
            actual = actual.getPadre();
        }
        return nivel;
    }

    public int calcularAlturaArbol() {
        return calcularAlturaSubarbol(raiz);
    }

    public int calcularAlturaSubarbol(NodoArbol<Actividad> nodo) {
        if (nodo == null) return -1;
        if (nodo.getHijos().isEmpty()) return 0;

        int maxAlturaHijos = 0;
        for (NodoArbol<Actividad> hijo : nodo.getHijos()) {
            maxAlturaHijos = Math.max(maxAlturaHijos, calcularAlturaSubarbol(hijo));
        }
        return 1 + maxAlturaHijos;
    }

    public List<Actividad> recorridoProfundidad() {
        List<Actividad> resultado = new ArrayList<>();
        dfsRecursivo(raiz, resultado);
        return resultado;
    }

    private void dfsRecursivo(NodoArbol<Actividad> actual, List<Actividad> resultado) {
        if (actual == null) return;
        resultado.add(actual.getDato());
        for (NodoArbol<Actividad> hijo : actual.getHijos()) {
            dfsRecursivo(hijo, resultado);
        }
    }

    public List<String> recorridoPorNiveles() {
        List<String> resultado = new ArrayList<>();
        if (raiz == null) return resultado;

        Queue<NodoArbol<Actividad>> cola = new LinkedList<>();
        cola.offer(raiz);
        int nivelActual = 0;

        while (!cola.isEmpty()) {
            int nodosEnEsteNivel = cola.size();
            for (int i = 0; i < nodosEnEsteNivel; i++) {
                NodoArbol<Actividad> actual = cola.poll();
                resultado.add("Nivel " + nivelActual + " -> " + actual.getDato());
                for (NodoArbol<Actividad> hijo : actual.getHijos()) {
                    cola.offer(hijo);
                }
            }
            nivelActual++;
        }
        return resultado;
    }

    public String generarRepresentacionVisual() {
        StringBuilder sb = new StringBuilder();
        if (raiz != null) {
            sb.append(raiz.getDato()).append("\n");
            List<NodoArbol<Actividad>> hijos = raiz.getHijos();
            for (int i = 0; i < hijos.size(); i++) {
                construirVisual(hijos.get(i), "", i == hijos.size() - 1, sb);
            }
        }
        return sb.toString();
    }

    private void construirVisual(NodoArbol<Actividad> nodo, String prefijo, boolean esUltimo, StringBuilder sb) {
        sb.append(prefijo)
          .append(esUltimo ? "└── " : "├── ")
          .append(nodo.getDato())
          .append("\n");

        List<NodoArbol<Actividad>> hijos = nodo.getHijos();
        String nuevoPrefijo = prefijo + (esUltimo ? "    " : "│   ");
        for (int i = 0; i < hijos.size(); i++) {
            construirVisual(hijos.get(i), nuevoPrefijo, i == hijos.size() - 1, sb);
        }
    }
}