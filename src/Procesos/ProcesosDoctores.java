package Procesos;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import Estructura.ListaDoctores;
import Estructura.ListaEspecialidades;
import Modelo.Doctor;
import Modelo.Especialidad;
import javax.swing.DefaultComboBoxModel;
import Persistencia.AlmacenarEspecialidades;
import Vista.frmDoctor;

public class ProcesosDoctores {

    // Carga en el ComboBox las especialidades guardadas en DatosEspecialidades.bin
    public static void CargarEspecialidades(frmDoctor f) {
        String seleccion = (String) f.cbxEspecialidad.getSelectedItem();
        ListaEspecialidades catalogo = AlmacenarEspecialidades.Recuperar();
        String[] nombres = new String[catalogo.cantidad()];
        boolean cambio = nombres.length != f.cbxEspecialidad.getItemCount();
        for (int i = 0; i < nombres.length; i++) {
            nombres[i] = catalogo.RecuperarEsp(i).getNom();
            if (!cambio) cambio = !java.util.Objects.equals(nombres[i], f.cbxEspecialidad.getItemAt(i));
        }
        if (cambio) {
            f.cbxEspecialidad.setModel(new DefaultComboBoxModel<>(nombres));
            seleccionarValor(f.cbxEspecialidad, seleccion);
        }
    }

    public static void MostrarDatos(JTable tabla, ListaDoctores lista) {
        String titulos[] = {"ID", "DNI", "Apellidos", "Nombres", "Especialidad", "Turno"};
        DefaultTableModel mt = new DefaultTableModel(null, titulos);
        for (int i = 0; i < lista.CantidadDoc(); i++) {
            mt.addRow(lista.RecuperarDoc(i).Registro());
        }
        SeleccionRegistro.mostrarPorId(tabla, mt);
    }

    public static Doctor LeerDoctor(frmDoctor f) {
        Doctor doc = new Doctor();
        doc.setDni(f.txtDni.getText().trim());
        doc.setApellidos(f.txtApellidos.getText().trim());
        doc.setNombres(f.txtNombres.getText().trim());
        doc.setEspecialidad(f.cbxEspecialidad.getSelectedItem().toString());
        doc.setTurno(f.cbxTurno.getSelectedItem().toString());
        return doc;
    }

    public static void LimpiarEntradas(frmDoctor f) {
        f.txtDni.setText("");
        f.txtApellidos.setText("");
        f.txtNombres.setText("");
        f.cbxEspecialidad.setSelectedIndex(-1);
        f.cbxTurno.setSelectedIndex(-1);
        f.txtDni.requestFocusInWindow();
    }

    public static void MostrarUnDoctor(Doctor doc, frmDoctor f) {
        f.txtDni.setText(doc.getDni());
        f.txtApellidos.setText(doc.getApellidos());
        f.txtNombres.setText(doc.getNombres());
        seleccionarValor(f.cbxEspecialidad, doc.getEspecialidad());
        seleccionarValor(f.cbxTurno, doc.getTurno());
        f.txtDni.requestFocusInWindow();
    }
    private static void seleccionarValor(javax.swing.JComboBox<String> combo, String valor) {
        combo.setSelectedIndex(-1);
        if (valor == null || valor.isBlank()) return;
        String clave = Especialidad.claveNombre(valor);
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (clave.equals(Especialidad.claveNombre(combo.getItemAt(i)))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}//fin clase
