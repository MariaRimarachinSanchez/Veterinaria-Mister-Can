package com.mycompany.veterinaria;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Impide que dos ventanas del programa usen a la vez la misma carpeta de datos.
 * El sistema operativo libera el bloqueo cuando el programa termina.
 */
public final class BloqueoDatos implements AutoCloseable {

    private final FileChannel canal;

    private BloqueoDatos(FileChannel canal) {
        this.canal = canal;
    }

    /**
     * Reserva la carpeta de datos para este programa.
     *
     * @return bloqueo que debe conservarse mientras el programa esté abierto
     * @throws PersistenciaException si otra ventana ya usa la carpeta o no es accesible
     */
    public static BloqueoDatos adquirir() {
        Path carpeta = ArchivoUtil.carpetaDatos();
        FileChannel canal = null;
        try {
            Files.createDirectories(carpeta);
            canal = FileChannel.open(carpeta.resolve(".bloqueo"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            FileLock bloqueo = canal.tryLock();
            if (bloqueo != null) {
                return new BloqueoDatos(canal);
            }
            canal.close();
        } catch (OverlappingFileLockException e) {
            cerrar(canal);
        } catch (IOException e) {
            cerrar(canal);
            throw new PersistenciaException("No se puede usar la carpeta de datos: " + carpeta);
        }
        throw new PersistenciaException("El sistema ya está abierto en otra ventana.");
    }

    private static void cerrar(FileChannel canal) {
        try {
            if (canal != null) {
                canal.close();
            }
        } catch (IOException e) {
            System.err.println("No se pudo liberar el bloqueo: " + e.getMessage());
        }
    }

    /** Libera la carpeta de datos. */
    @Override
    public void close() {
        cerrar(canal);
    }
}
