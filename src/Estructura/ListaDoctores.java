package Estructura;

import java.io.Serializable;
import java.util.ArrayList;
import Modelo.Doctor;

public class ListaDoctores implements Serializable {

    private static final long serialVersionUID = 1452792691099180800L;
    private long ultimoId;
    private ArrayList<Doctor> Lista;

    private void readObject(java.io.ObjectInputStream entrada)
            throws java.io.IOException, ClassNotFoundException {
        entrada.defaultReadObject();
        for (Doctor doctor : Lista) {
            if (doctor.getId() == 0) doctor.setId(++ultimoId);
        }
    }

    public ListaDoctores() {
        Lista = new ArrayList<>();
    }

    public void AgregarDoc(Doctor doc) {
        doc.setId(++ultimoId);
        Lista.add(doc);
    }

    public Doctor RecuperarDoc(int pos) {
        return Lista.get(pos);
    }

    public void ActualizarDoc(int pos, Doctor nuevodoc) {
        Doctor anterior = Lista.get(pos);
        nuevodoc.setId(anterior.getId());
        nuevodoc.setCodCmp(anterior.getCodCmp()); // Conserva el dato histórico de las fichas antiguas.
        Lista.set(pos, nuevodoc);
    }

    public void EliminarDoc(int pos) {
        Lista.remove(pos);
    }

    public int CantidadDoc() {
        return Lista.size();
    }

    // Busca un doctor por su ID o por DNI
    public int BuscarDoc(String datoBuscado) {
        for (int i = 0; i < Lista.size(); i++) {
            if (Lista.get(i).getCodigoId().equalsIgnoreCase(datoBuscado)
                    || datoBuscado.equalsIgnoreCase(Lista.get(i).getDni())) {
                return i;
            }
        }
        return -1;
    }

    public ArrayList<Doctor> getLista() {
        return Lista;
    }

    public void setLista(ArrayList<Doctor> Lista) {
        this.Lista = Lista;
    }
}//fin clase