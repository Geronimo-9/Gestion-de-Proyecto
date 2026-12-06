package main.java.org.example.Nodos;

import java.util.ArrayList;
import java.util.List;

public class NodoArbol<T> {

    private T dato;
    private NodoArbol<T> padre;
    private final List<NodoArbol<T>> hijos;

    public NodoArbol(T dato) {
        this.dato = dato;
        this.padre = null;
        this.hijos = new ArrayList<>();
    }

    public T getDato() { return dato; }
    public void setDato(T dato) { this.dato = dato; }

    public NodoArbol<T> getPadre() { return padre; }
    public void setPadre(NodoArbol<T> padre) { this.padre = padre; }

    public List<NodoArbol<T>> getHijos() { return hijos; }

    public void agregarHijo(NodoArbol<T> hijo) {
        hijo.setPadre(this);
        this.hijos.add(hijo);
    }
}