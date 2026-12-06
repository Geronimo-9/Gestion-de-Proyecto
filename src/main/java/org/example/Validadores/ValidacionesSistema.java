package main.java.org.example.Validadores;

import main.java.org.example.Dominio.Actividad;
import main.java.org.example.Dominio.EstadoActividad;
import main.java.org.example.Dominio.FaseProyecto;
import main.java.org.example.Dominio.TipoActividad;

import java.util.Set;

public class ValidacionesSistema {

    private ValidacionesSistema() {}

    public static void validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede estar vacío.");
        }
    }

    public static void validarCodigoNoExiste(boolean existe, String codigo) {
        if (existe) {
            throw new IllegalArgumentException("Ya existe un elemento registrado con el código: " + codigo);
        }
    }

    public static void validarExistencia(Object objeto, String mensaje) {
        if (objeto == null) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    public static void validarFaseUnica(Set<FaseProyecto> fasesActivas, FaseProyecto fase) {
        if (fasesActivas.contains(fase)) {
            throw new IllegalArgumentException("La fase '" + fase.getNombreLegible() + "' ya existe en este proyecto.");
        }
    }

    public static void validarJerarquiaPadre(Actividad padre, TipoActividad tipoHijo) {
        if (tipoHijo == TipoActividad.TAREA && padre.getTipo() != TipoActividad.FASE) {
            throw new IllegalArgumentException("Una TAREA solo puede registrarse dentro de una FASE (el padre '"
                    + padre.getCodigo() + "' es " + padre.getTipo() + ").");
        }
        if (tipoHijo == TipoActividad.SUBTAREA && padre.getTipo() != TipoActividad.TAREA) {
            throw new IllegalArgumentException("Una SUBTAREA solo puede registrarse dentro de una TAREA (el padre '"
                    + padre.getCodigo() + "' es " + padre.getTipo() + ").");
        }
    }

    public static EstadoActividad validarYConvertirEstado(String textoEstado) {
        validarTexto(textoEstado, "Estado");
        try {
            return EstadoActividad.valueOf(textoEstado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado inválido. Valores permitidos: PENDIENTE, EN_PROGRESO, COMPLETADA, BLOQUEADA.");
        }
    }

    public static void validarNoEsRaiz(Actividad actividad) {
        if (actividad != null && actividad.getTipo() == TipoActividad.PROYECTO) {
            throw new IllegalArgumentException("No se puede eliminar la raíz principal del proyecto.");
        }
    }

    public static void validarDependencia(String origen, String destino, boolean existeOrigen, boolean existeDestino, boolean yaConectados) {
        if (origen.equalsIgnoreCase(destino)) {
            throw new IllegalArgumentException("Una actividad no puede depender de sí misma (" + origen + ").");
        }
        if (!existeOrigen) {
            throw new IllegalArgumentException("La actividad origen '" + origen + "' no existe en la red.");
        }
        if (!existeDestino) {
            throw new IllegalArgumentException("La actividad destino '" + destino + "' no existe en la red.");
        }
        if (yaConectados) {
            throw new IllegalArgumentException("La dependencia " + origen + " -> " + destino + " ya existe.");
        }
    }
}