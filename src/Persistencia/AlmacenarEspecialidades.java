package Persistencia;

import Estructura.ListaEspecialidades;

public class AlmacenarEspecialidades {

    public static String nombrearchivo = "DatosEspecialidades.bin";

    // Guarda el arreglo de objetos en el archivo binario
    public static boolean Guardar(ListaEspecialidades lista) {
        return ArchivoRegistro.guardar(nombrearchivo, lista);
    }

    // Recupera el arreglo de objetos desde el archivo binario
    public static ListaEspecialidades Recuperar() {
        return ArchivoRegistro.recuperarInicializado(nombrearchivo, ListaEspecialidades.class,
                () -> new ListaEspecialidades(30), ListaEspecialidades::inicializarCatalogo);
    }
}//fin clase