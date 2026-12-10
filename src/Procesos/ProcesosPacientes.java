package Procesos;

import Estructura.NodoPaciente;
import Modelo.Paciente;
import Vista.frmPaciente;
import javax.swing.table.DefaultTableModel;

public class ProcesosPacientes {

    // El formulario queda listo para registrar al abrir y después de limpiar o guardar.
    public static void Estado_Registro(frmPaciente f) {
        f.txtDni.setEnabled(true);
        f.txtApellidos.setEnabled(true);
        f.txtNombres.setEnabled(true);
        f.txtEdad.setEnabled(true);
        f.cbxSexo.setEnabled(true);
        f.txtTelefono.setEnabled(true);

        f.btnAgregar.setEnabled(true);
        f.btnCancelar.setEnabled(true);
        f.btnBuscar.setEnabled(true);
        f.btnActualizar.setEnabled(false);
        f.btnEliminar.setEnabled(true);
        f.tblDatos.setEnabled(true);
    }

    // Modo cuando se selecciona o busca un paciente para actualizarlo o eliminarlo
    public static void Estado_Actualizar(frmPaciente f) {
        f.txtDni.setEnabled(true);
        f.txtApellidos.setEnabled(true);
        f.txtNombres.setEnabled(true);
        f.txtEdad.setEnabled(true);
        f.cbxSexo.setEnabled(true);
        f.txtTelefono.setEnabled(true);

        f.btnAgregar.setEnabled(false);
        f.btnCancelar.setEnabled(true);
        f.btnBuscar.setEnabled(true);
        f.btnActualizar.setEnabled(true);
        f.btnEliminar.setEnabled(true);
        f.tblDatos.setEnabled(true);
    }

    public static void LimpiarEntradas(frmPaciente f) {
        f.txtDni.setText("");
        f.txtApellidos.setText("");
        f.txtNombres.setText("");
        f.txtEdad.setText("");
        f.cbxSexo.setSelectedIndex(-1);
        f.txtTelefono.setText("");
        f.txtDni.requestFocus();
    }

    public static void LimpiarTabla(DefaultTableModel modtabla) {
        modtabla.setRowCount(0);
    }

    // Lee los datos del formulario usando el constructor Object[] de Paciente
    public static Paciente LeerPaciente(frmPaciente f) {
        Object[] Registro = {
            f.txtDni.getText().trim(),
            f.txtApellidos.getText().trim(),
            f.txtNombres.getText().trim(),
            Integer.parseInt(f.txtEdad.getText().trim()),
            f.cbxSexo.getSelectedItem().toString(),
            f.txtTelefono.getText().trim()
        };
        return new Paciente(Registro);
    }

    // Carga los datos de un nodo encontrado en las cajas de texto
    public static void MostrarDatosNodo(NodoPaciente actual, frmPaciente f1) {
        f1.txtDni.setText(actual.getElemento().getDni());
        f1.txtApellidos.setText(actual.getElemento().getApellidos());
        f1.txtNombres.setText(actual.getElemento().getNombres());
        f1.txtEdad.setText(String.valueOf(actual.getElemento().getEdad()));
        f1.cbxSexo.setSelectedItem(actual.getElemento().getSexo());
        f1.txtTelefono.setText(actual.getElemento().getTelefono());
    }
}//fin de la clase
