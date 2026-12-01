package Procesos;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import Modelo.Especialidad;
import Vista.frmEspecialidad;

public class ProcesosEspecialidades {

    // Muestra las especialidades del arreglo en el JTable
    public static void MostrarDatos(JTable tabla, Especialidad[] lista, int cantEsp) {
        String titulos[] = {"ID", "Especialidad", "Consultorio", "Costo (S/)"};
        DefaultTableModel mt = new DefaultTableModel(null, titulos);
        for (int i = 0; i < cantEsp; i++) {
            mt.addRow(lista[i].Registro());
        }
        SeleccionRegistro.mostrarPorId(tabla, mt);
    }

    public static boolean costoValido(String texto) {
        String numero = texto.trim().replace(',', '.');
        if (!numero.matches("[0-9]+(?:\\.[0-9]+)?")) return false;
        return Double.isFinite(Double.parseDouble(numero));
    }

    // Lee los datos de las cajas de texto y devuelve un objeto Especialidad
    public static Especialidad LeerEspecialidad(frmEspecialidad f) {
        Especialidad esp = new Especialidad();
        esp.setNom(f.txtNombre.getText().trim());
        esp.setConsultorio(f.txtConsultorio.getText().trim());
        esp.setCosto(Double.parseDouble(f.txtCosto.getText().trim().replace(',', '.')));
        return esp;
    }

    // Limpia las cajas de texto
    public static void LimpiarEntradas(frmEspecialidad f) {
        f.txtNombre.setText("");
        f.txtConsultorio.setText("");
        f.txtCosto.setText("");
        f.txtNombre.requestFocusInWindow();
    }

    // Carga los datos de una especialidad encontrada en las cajas para actualizarla
    public static void MostrarUnaEspecialidad(Especialidad esp, frmEspecialidad f) {
        f.txtNombre.setText(esp.getNom());
        f.txtConsultorio.setText(esp.getConsultorio());
        f.txtCosto.setText(String.valueOf(esp.getCosto()));
        f.txtNombre.requestFocusInWindow();
    }
}//fin clase
