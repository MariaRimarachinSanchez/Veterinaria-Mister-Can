package com.mycompany.veterinaria;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Operaciones comunes de los archivos TXT: ubicación, escritura y separación de campos. */
public final class ArchivoUtil {

    /** Propiedad del sistema que permite usar otra carpeta de datos, por ejemplo en las pruebas. */
    public static final String PROPIEDAD_DATOS = "mistercan.datos";

    private ArchivoUtil() {
    }

    /**
     * Ubica la carpeta de datos. Siempre es la carpeta "datos" del proyecto, sin depender
     * del directorio desde el que se ejecute el programa.
     *
     * @return carpeta que contiene los archivos TXT
     */
    public static Path carpetaDatos() {
        String elegida = System.getProperty(PROPIEDAD_DATOS, "");
        Path carpeta = elegida.isBlank() ? carpetaAplicacion().resolve("datos") : Path.of(elegida);
        return carpeta.toAbsolutePath().normalize();
    }

    private static Path carpetaAplicacion() {
        Path actual = Path.of("").toAbsolutePath();
        try {
            Path origen = Path.of(ArchivoUtil.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            Path contenedor = origen.getParent();
            if (contenedor != null && contenedor.endsWith("target")) {
                return contenedor.getParent();
            }
            return Files.isRegularFile(origen) ? contenedor : actual;
        } catch (URISyntaxException | RuntimeException e) {
            return actual;
        }
    }

    /**
     * Guarda cualquier entidad mediante el contrato polimórfico {@link Registrable}.
     *
     * @param archivo nombre del archivo TXT
     * @param registro entidad que se guardará
     * @param sufijo texto adicional al final de la línea; puede estar vacío
     * @throws PersistenciaException si no se pudo escribir
     */
    public static void guardar(String archivo, Registrable registro, String sufijo) {
        agregarLinea(archivo, registro.aLineaArchivo() + sufijo);
    }

    private static synchronized void agregarLinea(String archivo, String linea) {
        Path ruta = carpetaDatos().resolve(archivo);
        try {
            Files.createDirectories(ruta.getParent());
            String prefijo = terminaEnSalto(ruta) ? "" : System.lineSeparator();
            Files.writeString(ruta, prefijo + linea + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar en " + archivo
                    + ". Revise los permisos y el espacio en disco.");
        }
    }

    private static boolean terminaEnSalto(Path ruta) throws IOException {
        if (!Files.exists(ruta) || Files.size(ruta) == 0) {
            return true;
        }
        try (RandomAccessFile lector = new RandomAccessFile(ruta.toFile(), "r")) {
            lector.seek(lector.length() - 1);
            int ultimo = lector.read();
            return ultimo == '\n' || ultimo == '\r';
        }
    }

    /**
     * Separa los campos de una línea.
     *
     * @param linea línea leída del archivo
     * @param cantidad número de campos esperado
     * @return campos de la línea
     * @throws DatoInvalidoException si la cantidad de campos no coincide
     */
    public static String[] separar(String linea, int cantidad) {
        String[] campos = linea.split(";", -1);
        if (campos.length != cantidad) {
            throw new DatoInvalidoException("tiene " + campos.length
                    + " campos y se esperaban " + cantidad + ".");
        }
        return campos;
    }
}
