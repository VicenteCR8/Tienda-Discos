package cl.duoc.tiendadiscos.repository;

import cl.duoc.tiendadiscos.conexion.ConexionBD;
import cl.duoc.tiendadiscos.dao.PersistenciaException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ImagenRepository {

    public String guardar(String codigo, File archivo) throws PersistenciaException {

        String nombre = codigo + obtenerExtension(archivo.getName());

        try {
            Files.createDirectories(ConexionBD.CARPETA_MEDIA);
            Files.copy(archivo.toPath(), ConexionBD.CARPETA_MEDIA.resolve(nombre),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("No fue posible guardar la portada del disco " + codigo + ".", e);
        }

        return nombre;
    }

    public Path obtener(String nombre) {
        return ConexionBD.CARPETA_MEDIA.resolve(nombre);
    }

    public void eliminar(String nombre) throws PersistenciaException {
        try {
            Files.deleteIfExists(obtener(nombre));
        } catch (IOException e) {
            throw new PersistenciaException("No fue posible eliminar la portada " + nombre + ".", e);
        }
    }

    private String obtenerExtension(String nombreArchivo) {
        int punto = nombreArchivo.lastIndexOf('.');
        if (punto < 0) {
            return "";
        }
        return nombreArchivo.substring(punto).toLowerCase();
    }
}
