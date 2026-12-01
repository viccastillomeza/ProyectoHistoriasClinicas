package Persistencia;

import Procesos.Mensajes;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import java.util.function.Predicate;

final class ArchivoRegistro {
    // Cada formulario conserva la versión que leyó, incluso si otro formulario abre el archivo.
    private static final Map<Serializable, byte[]> versiones = new WeakHashMap<>();
    private static final byte[] SIN_ARCHIVO = new byte[0];
    private ArchivoRegistro() {}

    private static byte[] leer(Path ruta) throws IOException {
        try {
            return Files.readAllBytes(ruta);
        } catch (NoSuchFileException ex) {
            return null;
        }
    }

    private static byte[] firma(byte[] bytes) {
        if (bytes == null) return SIN_ARCHIVO;
        try {
            return MessageDigest.getInstance("SHA-256").digest(bytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    static synchronized <T extends Serializable> T recuperar(String archivo, Class<T> tipo, Supplier<T> nuevo) {
        try {
            byte[] bytes = leer(Paths.get(archivo));
            T datos;
            if (bytes == null) {
                datos = nuevo.get();
            } else {
                try (ObjectInputStream entrada = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
                    datos = tipo.cast(entrada.readObject());
                }
            }
            versiones.put(datos, firma(bytes));
            return datos;
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            Mensajes.Mostrar("No se pudo leer " + archivo + ". " + ex.getMessage());
            return nuevo.get();
        }
    }

    static synchronized <T extends Serializable> T recuperarInicializado(String archivo, Class<T> tipo,
            Supplier<T> nuevo, Predicate<T> inicializar) {
        T leido = recuperar(archivo, tipo, nuevo);
        if (!versiones.containsKey(leido) || !inicializar.test(leido)) return leido;
        Path destino = Paths.get(archivo).toAbsolutePath();
        try (FileChannel canal = abrirBloqueo(destino); FileLock bloqueo = canal.lock()) {
            T vigente = recuperar(archivo, tipo, nuevo);
            if (versiones.containsKey(vigente) && inicializar.test(vigente)) escribirVersion(destino, vigente);
            return vigente;
        } catch (IOException ex) {
            Mensajes.Mostrar("No se pudo guardar el catálogo inicial. " + ex.getMessage());
            return leido;
        }
    }

    private static FileChannel abrirBloqueo(Path destino) throws IOException {
        Path ruta = destino.resolveSibling(destino.getFileName() + ".lock");
        return FileChannel.open(ruta, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
    }

    static synchronized boolean guardar(String archivo, Serializable datos) {
        Path destino = Paths.get(archivo).toAbsolutePath();
        try (FileChannel canal = abrirBloqueo(destino);
             FileLock bloqueo = canal.lock()) {
            byte[] actual = firma(leer(destino));
            byte[] leida = versiones.getOrDefault(datos, SIN_ARCHIVO);
            if (!Arrays.equals(actual, leida)) {
                Mensajes.Mostrar("El archivo cambió desde la última lectura. Se recargarán los registros antes de continuar.");
                return false;
            }
            escribirVersion(destino, datos);
            return true;
        } catch (IOException ex) {
            Mensajes.Mostrar("No se pudieron guardar los cambios en " + archivo + ". " + ex.getMessage());
            return false;
        }
    }

    private static void escribirVersion(Path destino, Serializable datos) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream salida = new ObjectOutputStream(buffer)) {
            salida.writeObject(datos);
        }
        byte[] bytes = buffer.toByteArray();
        reemplazar(destino, bytes);
        versiones.put(datos, firma(bytes));
    }

    private static void reemplazar(Path destino, byte[] bytes) throws IOException {
        Path temporal = Files.createTempFile(destino.getParent(), destino.getFileName().toString(), ".tmp");
        try {
            Files.write(temporal, bytes);
            try {
                Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporal);
        }
    }
}
