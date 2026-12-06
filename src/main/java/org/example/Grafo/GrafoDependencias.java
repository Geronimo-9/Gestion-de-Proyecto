package main.java.org.example.Grafo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class GrafoDependencias {

    private final Map<String, List<String>> adyacencias = new LinkedHashMap<>();

    private String normalizar(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }

    public boolean agregarVertice(String codigo) {
        String clave = normalizar(codigo);
        if (clave.isEmpty() || adyacencias.containsKey(clave)) return false;
        adyacencias.put(clave, new ArrayList<>());
        return true;
    }

    public boolean eliminarVertice(String codigo) {
        String clave = normalizar(codigo);
        if (!adyacencias.containsKey(clave)) return false;

        adyacencias.remove(clave);
        for (List<String> vecinos : adyacencias.values()) {
            vecinos.remove(clave);
        }
        return true;
    }

    public boolean agregarConexion(String origen, String destino) {
        String o = normalizar(origen);
        String d = normalizar(destino);
        if (!adyacencias.containsKey(o) || !adyacencias.containsKey(d) || o.equals(d)) {
            return false;
        }
        List<String> vecinos = adyacencias.get(o);
        if (vecinos.contains(d)) return false;
        vecinos.add(d);
        return true;
    }

    public boolean eliminarConexion(String origen, String destino) {
        String o = normalizar(origen);
        String d = normalizar(destino);
        if (!adyacencias.containsKey(o)) return false;
        return adyacencias.get(o).remove(d);
    }

    public boolean existeVertice(String codigo) {
        return adyacencias.containsKey(normalizar(codigo));
    }

    public boolean existeConexionDirecta(String origen, String destino) {
        String o = normalizar(origen);
        String d = normalizar(destino);
        return adyacencias.containsKey(o) && adyacencias.get(o).contains(d);
    }

    public List<String> consultarConexionesSalida(String codigo) {
        String clave = normalizar(codigo);
        if (!adyacencias.containsKey(clave)) return Collections.emptyList();
        return Collections.unmodifiableList(adyacencias.get(clave));
    }

    public List<String> consultarConexionesEntrada(String codigo) {
        String clave = normalizar(codigo);
        List<String> entradas = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : adyacencias.entrySet()) {
            if (entry.getValue().contains(clave)) {
                entradas.add(entry.getKey());
            }
        }
        return entradas;
    }

    public int gradoSalida(String codigo) {
        String clave = normalizar(codigo);
        return adyacencias.containsKey(clave) ? adyacencias.get(clave).size() : -1;
    }

    public int gradoEntrada(String codigo) {
        if (!existeVertice(codigo)) return -1;
        return consultarConexionesEntrada(codigo).size();
    }

    public Map<String, List<String>> obtenerMapaAdyacencias() {
        return Collections.unmodifiableMap(adyacencias);
    }

    public List<String> recorridoBFS(String inicio) {
        String origen = normalizar(inicio);
        List<String> resultado = new ArrayList<>();
        if (!adyacencias.containsKey(origen)) return resultado;

        Set<String> visitados = new HashSet<>();
        Queue<String> cola = new LinkedList<>();

        visitados.add(origen);
        cola.offer(origen);
        int nivel = 0;

        while (!cola.isEmpty()) {
            int tamanoNivel = cola.size();
            List<String> nodosNivel = new ArrayList<>();

            for (int i = 0; i < tamanoNivel; i++) {
                String actual = cola.poll();
                nodosNivel.add(actual);

                for (String vecino : adyacencias.get(actual)) {
                    if (!visitados.contains(vecino)) {
                        visitados.add(vecino);
                        cola.offer(vecino);
                    }
                }
            }
            resultado.add("Nivel " + nivel + ": " + nodosNivel);
            nivel++;
        }
        return resultado;
    }

    public List<String> recorridoDFS(String inicio) {
        String origen = normalizar(inicio);
        List<String> resultado = new ArrayList<>();
        if (!adyacencias.containsKey(origen)) return resultado;

        Set<String> visitados = new HashSet<>();
        dfsRecursivo(origen, visitados, resultado);
        return resultado;
    }

    private void dfsRecursivo(String actual, Set<String> visitados, List<String> resultado) {
        visitados.add(actual);
        resultado.add(actual);
        for (String vecino : adyacencias.get(actual)) {
            if (!visitados.contains(vecino)) {
                dfsRecursivo(vecino, visitados, resultado);
            }
        }
    }

    public List<String> buscarCamino(String origen, String destino) {
        String o = normalizar(origen);
        String d = normalizar(destino);
        if (!adyacencias.containsKey(o) || !adyacencias.containsKey(d)) {
            return Collections.emptyList();
        }

        Map<String, String> predecesores = new HashMap<>();
        Queue<String> cola = new LinkedList<>();
        Set<String> visitados = new HashSet<>();

        cola.offer(o);
        visitados.add(o);
        predecesores.put(o, null);

        while (!cola.isEmpty()) {
            String actual = cola.poll();
            if (actual.equals(d)) {
                return reconstruirCamino(predecesores, d);
            }
            for (String vecino : adyacencias.get(actual)) {
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    predecesores.put(vecino, actual);
                    cola.offer(vecino);
                }
            }
        }
        return Collections.emptyList();
    }

    private List<String> reconstruirCamino(Map<String, String> predecesores, String destino) {
        LinkedList<String> camino = new LinkedList<>();
        for (String at = destino; at != null; at = predecesores.get(at)) {
            camino.addFirst(at);
        }
        return camino;
    }

    public List<String> detectarCiclo() {
        Map<String, Integer> estado = new HashMap<>();
        Map<String, String> padre = new HashMap<>();

        for (String vertice : adyacencias.keySet()) {
            estado.put(vertice, 0);
        }

        for (String vertice : adyacencias.keySet()) {
            if (estado.get(vertice) == 0) {
                List<String> ciclo = dfsDetectarCiclo(vertice, estado, padre);
                if (!ciclo.isEmpty()) return ciclo;
            }
        }
        return Collections.emptyList();
    }

    private List<String> dfsDetectarCiclo(String actual, Map<String, Integer> estado, Map<String, String> padre) {
        estado.put(actual, 1);

        for (String vecino : adyacencias.get(actual)) {
            if (estado.get(vecino) == 1) {
                LinkedList<String> ciclo = new LinkedList<>();
                ciclo.addFirst(vecino);
                String curr = actual;
                while (curr != null && !curr.equals(vecino)) {
                    ciclo.addFirst(curr);
                    curr = padre.get(curr);
                }
                ciclo.addFirst(vecino);
                return ciclo;
            }
            if (estado.get(vecino) == 0) {
                padre.put(vecino, actual);
                List<String> ciclo = dfsDetectarCiclo(vecino, estado, padre);
                if (!ciclo.isEmpty()) return ciclo;
            }
        }

        estado.put(actual, 2);
        return Collections.emptyList();
    }
}