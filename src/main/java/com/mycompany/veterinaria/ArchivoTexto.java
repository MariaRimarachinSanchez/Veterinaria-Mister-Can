package com.mycompany.veterinaria;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Base de las clases de persistencia. Define cómo se guarda y se recorre un archivo;
 * cada subclase solo indica cómo convertir una línea en una entidad.
 *
 * @param <T> tipo de entidad que guarda el archivo
 */
public abstract class ArchivoTexto<T extends Registrable> {

    private static final String BOM = "﻿";

    private final String archivo;
    private final int cantidadCampos;

    /**
     * Crea el acceso a un archivo.
     *
     * @param archivo nombre del archivo TXT
     * @param cantidadCampos campos que debe tener cada línea
     */
    protected ArchivoTexto(String archivo, int cantidadCampos) {
        this.archivo = archivo;
        this.cantidadCampos = cantidadCampos;
    }

    /**
     * Guarda una entidad al final del archivo.
     *
     * @param registro entidad válida
     * @throws PersistenciaException si no se pudo escribir
     */
    public void guardar(T registro) {
        guardar(registro, "");
    }

    /**
     * Guarda una entidad seguida de un texto adicional.
     *
     * @param registro entidad válida
     * @param sufijo texto que completa la línea
     * @throws PersistenciaException si no se pudo escribir
     */
    protected void guardar(T registro, String sufijo) {
        ArchivoUtil.guardar(archivo, registro, sufijo);
    }

    /**
     * Carga en la gestión las líneas válidas del archivo. Ignora las líneas vacías y no
     * modifica el archivo.
     *
     * @param gestion destino de las entidades recuperadas
     * @return incidencias encontradas, con el archivo, la línea y el motivo
     */
    public List<String> cargar(GestionVeterinaria gestion) {
        List<String> incidencias = new ArrayList<>();
        Path ruta = ArchivoUtil.carpetaDatos().resolve(archivo);
        if (!Files.exists(ruta)) {
            return incidencias;
        }
        try {
            int numero = 0;
            for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
                numero++;
                String contenido = linea.startsWith(BOM) ? linea.substring(1) : linea;
                if (!contenido.isBlank()) {
                    cargarLinea(contenido, numero, gestion, incidencias);
                }
            }
        } catch (CharacterCodingException e) {
            incidencias.add(archivo + ": no está guardado con codificación UTF-8.");
        } catch (IOException e) {
            incidencias.add(archivo + ": no se pudo leer.");
        }
        return incidencias;
    }

    private void cargarLinea(String linea, int numero, GestionVeterinaria gestion, List<String> incidencias) {
        String motivo;
        try {
            interpretar(ArchivoUtil.separar(linea, cantidadCampos), gestion);
            return;
        } catch (NumberFormatException e) {
            motivo = "contiene un número no válido.";
        } catch (VeterinariaException e) {
            motivo = e.getMessage();
        }
        incidencias.add(archivo + ", línea " + numero + ": " + motivo);
    }

    /**
     * Convierte los campos de una línea en una entidad y la agrega a la gestión.
     *
     * @param campos campos de la línea
     * @param gestion destino de la entidad
     * @throws NumberFormatException si un campo numérico no es válido
     * @throws VeterinariaException si la entidad incumple una regla
     */
    protected abstract void interpretar(String[] campos, GestionVeterinaria gestion);
}
