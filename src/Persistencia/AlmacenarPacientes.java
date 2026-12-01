package Persistencia;

import Estructura.ArbolPaciente;

public class AlmacenarPacientes {

    public static String archivo = "DatosPacientes.bin";

    public static boolean GuardarEnArchivo(ArbolPaciente arbol) {
        return ArchivoRegistro.guardar(archivo, arbol);
    }

    public static ArbolPaciente RecuperarDeArchivo() {
        return ArchivoRegistro.recuperar(archivo, ArbolPaciente.class, ArbolPaciente::new);
    }
}//fin class