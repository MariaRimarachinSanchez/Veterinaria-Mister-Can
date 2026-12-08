package com.mycompany.veterinaria;

/**
 * Contrato común de las entidades que el sistema identifica, muestra y guarda.
 * Gracias a esta interfaz, {@link GestionVeterinaria} busca por identificador y
 * {@link ArchivoUtil} guarda cualquier entidad sin conocer su clase concreta.
 */
public interface Registrable {

    /**
     * Devuelve el identificador único de la entidad dentro de su tipo.
     *
     * @return identificador positivo
     */
    int obtenerId();

    /**
     * Convierte la entidad en una línea de texto con campos separados por punto y coma.
     *
     * @return línea lista para guardarse en un archivo TXT
     */
    String aLineaArchivo();

    /** Muestra en consola los datos de la entidad. */
    void mostrarDatos();
}
