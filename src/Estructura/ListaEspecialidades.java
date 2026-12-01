package Estructura;

import java.io.Serializable;
import Modelo.Especialidad;

public class ListaEspecialidades implements Serializable {

    private Especialidad[] lista;
    private static final long serialVersionUID = 5558190276359920442L;
    private long ultimoId;
    private boolean catalogoInicializado;

    public boolean inicializarCatalogo() {
        if (catalogoInicializado) return false;
        // Consultorios y costos editables de ejemplo para el piloto.
        Especialidad[] iniciales = {
            Especialidad.inicial("Medicina general", "101", 30.00),
            Especialidad.inicial("Obstetricia", "102", 30.00),
            Especialidad.inicial("Odontología", "103", 30.00),
            Especialidad.inicial("Dermatología", "104", 30.00)
        };
        for (Especialidad inicial : iniciales) {
            if (buscarNombre(inicial.getNom()) < 0) AgregarEsp(inicial);
        }
        catalogoInicializado = true;
        return true;
    }

    private int buscarNombre(String nombre) {
        String clave = Especialidad.claveNombre(nombre);
        for (int i = 0; i < cantidad; i++) {
            if (clave.equals(Especialidad.claveNombre(lista[i].getNom()))) return i;
        }
        return -1;
    }
    private transient int cantidad;

    public int cantidad() { return cantidad; }

    private void readObject(java.io.ObjectInputStream entrada)
            throws java.io.IOException, ClassNotFoundException {
        entrada.defaultReadObject();
        prepararLista();
    }

    public ListaEspecialidades(int TOPE) {
        lista = new Especialidad[TOPE];
    }

    // Encapsulamiento del arreglo
    public void setLista(Especialidad[] lista) {
        this.lista = lista;
        prepararLista();
    }

    public Especialidad[] getLista() {
        return this.lista;
    }

    // Los registros anteriores reciben ID en su orden original.
    private void prepararLista() {
        cantidad = 0;
        for (Especialidad esp : lista) {
            if (esp != null) {
                lista[cantidad++] = esp;
                ultimoId = Math.max(ultimoId, esp.getId());
            }
        }
        java.util.Arrays.fill(lista, cantidad, lista.length, null);
        for (int i = 0; i < cantidad; i++) {
            if (lista[i].getId() == 0) lista[i].setId(++ultimoId);
        }
    }

    // Agrega una especialidad al arreglo
    public void AgregarEsp(Especialidad esp) {
        if (cantidad == lista.length) {
            lista = java.util.Arrays.copyOf(lista, Math.max(4, cantidad * 2));
        }
        esp.setId(++ultimoId);
        lista[cantidad++] = esp;
    }

    // Recupera una especialidad según su posición en el arreglo
    public Especialidad RecuperarEsp(int posicion) {
        return lista[posicion];
    }

    // Busca una especialidad por su ID (Retorna la posición o -1 si no existe)
    public int BuscarEsp(String idBuscado) {
        for (int i = 0; i < cantidad; i++) {
            if (lista[i].getCodigoId().equalsIgnoreCase(idBuscado.trim())) {
                return i;
            }
        }
        return -1;
    }

    // Actualiza una especialidad en una posición específica (Mantenimiento)
    public void ActualizarEsp(int posicion, Especialidad nuevaEsp) {
        Especialidad anterior = lista[posicion];
        nuevaEsp.setId(anterior.getId());
        nuevaEsp.setCod(anterior.getCod());
        lista[posicion] = nuevaEsp;
    }

    // Elimina una especialidad desplazando los elementos del arreglo
    public void EliminarEsp(String id) {
        int posicion = BuscarEsp(id);
        if (posicion < 0) return;
        System.arraycopy(lista, posicion + 1, lista, posicion, cantidad - posicion - 1);
        lista[--cantidad] = null;
    }
}//fin clase