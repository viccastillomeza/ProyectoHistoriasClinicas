package Estructura;

import Modelo.Paciente;
import java.io.Serializable;
import javax.swing.table.DefaultTableModel;

public class ArbolPaciente implements Serializable {

    private static final long serialVersionUID = 2488310708673170481L;
    private long ultimoId;
    private NodoPaciente Raiz;

    // Los archivos de versiones anteriores no guardaban ID. El orden es estable.
    private void readObject(java.io.ObjectInputStream entrada)
            throws java.io.IOException, ClassNotFoundException {
        entrada.defaultReadObject();
        for (NodoPaciente nodo : nodosEnOrden()) {
            if (nodo.getElemento().getId() == 0) {
                nodo.getElemento().setId(++ultimoId);
            }
        }
    }

    public java.util.List<NodoPaciente> nodosEnOrden() {
        java.util.List<NodoPaciente> nodos = new java.util.ArrayList<>();
        recoger(Raiz, nodos);
        return nodos;
    }

    private void recoger(NodoPaciente actual, java.util.List<NodoPaciente> nodos) {
        if (actual != null) {
            recoger(actual.getIzq(), nodos);
            nodos.add(actual);
            recoger(actual.getDer(), nodos);
        }
    }

    public ArbolPaciente() {
        Raiz = null;
    }

    // Método que agrega un nodo ordenado por Apellidos y Nombres
    public NodoPaciente AgregarPaciente(NodoPaciente Nodo, Paciente elemento) {
        if (Nodo == null) {
            if (elemento.getId() == 0) elemento.setId(++ultimoId);
            NodoPaciente nuevo = new NodoPaciente(elemento);
            return nuevo;
        } else {
            if (elemento.NombreCompleto().compareToIgnoreCase(
                    Nodo.getElemento().NombreCompleto()) > 0) {
                Nodo.setDer(AgregarPaciente(Nodo.getDer(), elemento));
            } else {
                Nodo.setIzq(AgregarPaciente(Nodo.getIzq(), elemento));
            }
        }
        return Nodo;
    }

    // Método que muestra los datos ordenados alfabéticamente en el JTable (In-Orden)
    public void MostrarEnOrden(NodoPaciente Nodo, DefaultTableModel modelo) {
        if (Nodo != null) {
            MostrarEnOrden(Nodo.getIzq(), modelo);
            modelo.addRow(Nodo.getElemento().getRegistro());
            MostrarEnOrden(Nodo.getDer(), modelo);
        }
    }

    // Método que busca un nodo por Apellidos/Nombres 
    public NodoPaciente BuscarNombres(String dato) {
        NodoPaciente auxiliar = Raiz;
        while (auxiliar != null) {
            if (auxiliar.getElemento().NombreCompleto().toUpperCase()
                    .startsWith(dato.toUpperCase())) {
                return auxiliar;
            } else {
                if (dato.compareToIgnoreCase(auxiliar.getElemento().NombreCompleto()) > 0) {
                    auxiliar = auxiliar.getDer();
                } else {
                    auxiliar = auxiliar.getIzq();
                }
            }
        }//fin while
        return null;
    }

    // Búsqueda complementaria por DNI (recorre el árbol para localizar por documento)
    public NodoPaciente BuscarPorDni(NodoPaciente Nodo, String dniBuscado) {
        if (Nodo == null) {
            return null;
        }
        if (dniBuscado != null && dniBuscado.equalsIgnoreCase(Nodo.getElemento().getDni())) {
            return Nodo;
        }
        NodoPaciente izq = BuscarPorDni(Nodo.getIzq(), dniBuscado);
        if (izq != null) {
            return izq;
        }
        return BuscarPorDni(Nodo.getDer(), dniBuscado);
    }

    // Getter y Setter
    public NodoPaciente getRaiz() { return Raiz; }
    public void setRaiz(NodoPaciente Raiz) { this.Raiz = Raiz; }

    // Método que busca el mayor elemento del subárbol izquierdo
    public NodoPaciente BuscarMayorIzquierda(NodoPaciente auxiliar) {
        if (auxiliar != null) {
            while (auxiliar.getDer() != null) {
                auxiliar = auxiliar.getDer();
            }
        }
        return auxiliar;
    }//fin metodo

    // Método que elimina el mayor paciente del lado izquierdo (corregido: == null)
    public NodoPaciente EliminarMayorIzquierda(NodoPaciente auxiliar) {
        if (auxiliar == null) {
            return null;
        } else if (auxiliar.getDer() != null) {
            auxiliar.setDer(EliminarMayorIzquierda(auxiliar.getDer()));
            return auxiliar;
        }
        return auxiliar.getIzq();
    }//fin metodo

    // Los homónimos se insertan por la izquierda. El ID distingue la ficha exacta.
    public NodoPaciente eliminarPaciente(NodoPaciente nodo, Paciente buscado) {
        if (nodo == null) return null;
        int orden = buscado.NombreCompleto().compareToIgnoreCase(nodo.getElemento().NombreCompleto());
        if (orden > 0) {
            nodo.setDer(eliminarPaciente(nodo.getDer(), buscado));
        } else if (orden < 0 || nodo.getElemento().getId() != buscado.getId()) {
            nodo.setIzq(eliminarPaciente(nodo.getIzq(), buscado));
        } else {
            return quitarNodo(nodo);
        }
        return nodo;
    }

    private NodoPaciente quitarNodo(NodoPaciente nodo) {
        if (nodo.getIzq() == null) return nodo.getDer();
        if (nodo.getDer() == null) return nodo.getIzq();
        nodo.setElemento(BuscarMayorIzquierda(nodo.getIzq()).getElemento());
        nodo.setIzq(EliminarMayorIzquierda(nodo.getIzq()));
        return nodo;
    }

    // Método que busca un nodo por NombreCompleto y lo elimina
    public NodoPaciente Eliminar(NodoPaciente auxiliar, String dato) {
        if (auxiliar == null) {
            return null;
        }
        if (dato.compareToIgnoreCase(auxiliar.getElemento().NombreCompleto()) < 0) {
            auxiliar.setIzq(Eliminar(auxiliar.getIzq(), dato));
        } else if (dato.compareToIgnoreCase(auxiliar.getElemento().NombreCompleto()) > 0) {
            auxiliar.setDer(Eliminar(auxiliar.getDer(), dato));
        } else {
            return quitarNodo(auxiliar);
        }
        return auxiliar;
    }//fin metodo
}//fin de la clase