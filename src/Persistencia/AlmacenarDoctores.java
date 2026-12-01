package Persistencia;

import Estructura.ListaDoctores;

public class AlmacenarDoctores {

    public static String archivo = "DatosDoctores.bin";

    public static boolean GuardarListaDoc(ListaDoctores ld) {
        return ArchivoRegistro.guardar(archivo, ld);
    }

    public static ListaDoctores RecuperarListaDoc() {
        return ArchivoRegistro.recuperar(archivo, ListaDoctores.class, ListaDoctores::new);
    }
}//fin clase