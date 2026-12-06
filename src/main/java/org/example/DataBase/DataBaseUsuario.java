package main.java.org.example.DataBase;

import main.java.org.example.Dominio.Usuario;


import java.util.HashMap;
import java.util.Map;

public class DataBaseUsuario {

    private final Map<String, Usuario> usuarios = new HashMap<>();

    public DataBaseUsuario() {
        usuarios.put("admin", new Usuario("admin", "1234", "Director de Proyectos"));
        usuarios.put("gestor", new Usuario("gestor", "proyectos2026", "Líder Técnico"));
    }

    public Usuario autenticar(String username, String password) {
        if (username == null || password == null) return null;
        Usuario u = usuarios.get(username.trim().toLowerCase());
        if (u != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }
}