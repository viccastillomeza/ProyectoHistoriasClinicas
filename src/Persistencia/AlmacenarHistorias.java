package Persistencia;

import Estructura.ArbolPaciente;
import Estructura.ListaHistorias;
import Estructura.NodoHistoria;
import Estructura.NodoPaciente;
import Modelo.HistoriaClinica;
import Modelo.Paciente;
import Procesos.SeleccionRegistro;

public class AlmacenarHistorias {

    public static String archivo = "DatosHistorias.bin";

    public static boolean Guardar(ListaHistorias lista) {
        return ArchivoRegistro.guardar(archivo, lista);
    }

    public static ListaHistorias Recuperar() {
        ListaHistorias lista = ArchivoRegistro.recuperar(archivo, ListaHistorias.class, ListaHistorias::new);
        ArbolPaciente pacientes = null;
        for (NodoHistoria nodo = lista.getIni(); nodo != null; nodo = nodo.getSig()) {
            HistoriaClinica hc = nodo.getDato();
            if (!hc.tieneNombreAnterior()) continue;
            if (pacientes == null) pacientes = AlmacenarPacientes.RecuperarDeArchivo();
            NodoPaciente encontrado = pacientes.BuscarPorDni(pacientes.getRaiz(), hc.getDniPaciente());
            if (encontrado != null) {
                Paciente p = encontrado.getElemento();
                if (SeleccionRegistro.normalizar(hc.getNombrePaciente()).equals(
                        SeleccionRegistro.normalizar(p.NombreCompleto()))) {
                    hc.setDatosPaciente(p.getApellidos(), p.getNombres());
                }
            }
        }
        return lista;
    }
}
