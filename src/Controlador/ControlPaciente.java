package Controlador;

import Estructura.ArbolPaciente;
import Estructura.NodoPaciente;
import Modelo.Paciente;
import Persistencia.AlmacenarPacientes;
import Procesos.*;
import Vista.frmPaciente;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class ControlPaciente {
    private final frmPaciente vista;
    private final ValidacionFormulario validacion;
    private final DefaultTableModel tabla = new DefaultTableModel(
            new String[]{"ID", "DNI", "Apellidos", "Nombres", "Edad", "Sexo", "Teléfono"}, 0);
    private ArbolPaciente arbol;
    private List<NodoPaciente> filas;
    private NodoPaciente actual;

    public ControlPaciente(frmPaciente vista) {
        this.vista = vista;
        vista.tblDatos.setModel(tabla);
        SeleccionRegistro.preparar(vista.tblDatos);
        SeleccionRegistro.ordenarPorId(vista.tblDatos);
        validacion = new ValidacionFormulario(vista);
        validacion.positivo(vista.txtDni, "DNI");
        validacion.agregar(vista.txtEdad, "Edad", "Ingresa una edad entera mayor que cero.", () -> {
            String edad = vista.txtEdad.getText().trim();
            try { return ValidacionFormulario.positivo(edad) && Integer.parseInt(edad) > 0; }
            catch (NumberFormatException ex) { return false; }
        });
        validacion.nombre(vista.txtApellidos, "Apellidos");
        validacion.nombre(vista.txtNombres, "Nombres");
        validacion.opcion(vista.cbxSexo, "Sexo");
        validacion.positivo(vista.txtTelefono, "Teléfono");

        vista.btnNuevo.addActionListener(e -> {
            limpiar();
            ProcesosPacientes.Estado_Botones(true, vista);
            vista.txtDni.requestFocusInWindow();
        });
        vista.btnCancelar.addActionListener(e -> limpiar());
        vista.btnAgregar.addActionListener(e -> guardar(false));
        vista.btnActualizar.addActionListener(e -> guardar(true));
        vista.btnBuscar.addActionListener(e -> {
            int fila = buscar(true);
            if (fila >= 0) mostrar(fila);
        });
        vista.btnEliminar.addActionListener(e -> eliminar());
        vista.tblDatos.getSelectionModel().addListSelectionListener(e -> {
            int fila = SeleccionRegistro.filaSeleccionada(vista.tblDatos);
            if (!e.getValueIsAdjusting() && fila >= 0 && !vista.btnAgregar.isEnabled()) cargar(fila);
        });
        recargar();
    }

    private void recargar() {
        limpiar();
        arbol = AlmacenarPacientes.RecuperarDeArchivo();
        filas = arbol.nodosEnOrden();
        tabla.setRowCount(0);
        for (NodoPaciente nodo : filas) tabla.addRow(nodo.getElemento().getRegistro());
    }

    private void limpiar() {
        actual = null;
        validacion.limpiar();
        vista.tblDatos.clearSelection();
        ProcesosPacientes.LimpiarEntradas(vista);
        ProcesosPacientes.Estado_Botones(false, vista);
    }

    private int buscar(boolean porNombre) {
        return SeleccionRegistro.buscar(vista.tblDatos, "paciente", 1, 2, 3, porNombre);
    }

    private void cargar(int fila) {
        actual = filas.get(fila);
        validacion.limpiar();
        ProcesosPacientes.Estado_Actualizar(vista);
        ProcesosPacientes.MostrarDatosNodo(actual, vista);
    }

    private void mostrar(int fila) {
        cargar(fila);
        int visible = vista.tblDatos.convertRowIndexToView(fila);
        vista.tblDatos.setRowSelectionInterval(visible, visible);
        vista.tblDatos.scrollRectToVisible(vista.tblDatos.getCellRect(visible, 0, true));
    }

    private void guardar(boolean editar) {
        if (editar && actual == null) return;
        String dni = vista.txtDni.getText().trim();
        validacion.conflicto(vista.txtDni, null);
        // Recorre todas las coincidencias para permitir corregir duplicados de archivos antiguos.
        for (NodoPaciente nodo : filas) {
            Paciente p = nodo.getElemento();
            if (!ValidacionFormulario.positivo(dni) || !dni.equals(p.getDni()) || (editar && actual == nodo)) continue;
            boolean mismosNombres = SeleccionRegistro.normalizar(vista.txtNombres.getText())
                    .equals(SeleccionRegistro.normalizar(p.getNombres()));
            boolean mismosApellidos = SeleccionRegistro.normalizar(vista.txtApellidos.getText())
                    .equals(SeleccionRegistro.normalizar(p.getApellidos()));
            if (!editar && mismosNombres && mismosApellidos) {
                mostrar(filas.indexOf(nodo));
                Mensajes.Mostrar("Este usuario ya existe.\nID: " + p.getCodigoId());
                return;
            }
            validacion.conflicto(vista.txtDni, "El DNI ya pertenece a la ficha " + p.getCodigoId() + ". Revisa los datos.");
        }
        if (!validacion.comprobar()) return;
        Paciente nuevo = ProcesosPacientes.LeerPaciente(vista);
        if (editar) {
            Paciente anterior = actual.getElemento();
            nuevo.setId(anterior.getId());
            arbol.setRaiz(arbol.eliminarPaciente(arbol.getRaiz(), anterior));
        }
        arbol.setRaiz(arbol.AgregarPaciente(arbol.getRaiz(), nuevo));
        boolean guardado = AlmacenarPacientes.GuardarEnArchivo(arbol);
        recargar();
        if (guardado) Mensajes.Mostrar((editar ? "Paciente actualizado." : "Paciente registrado.") + "\nID: " + nuevo.getCodigoId());
    }

    private void eliminar() {
        int fila = SeleccionRegistro.filaSeleccionada(vista.tblDatos);
        if (fila < 0) fila = buscar(false);
        if (fila < 0) return;
        Paciente elegido = filas.get(fila).getElemento();
        if (!SeleccionRegistro.confirmar(vista.tblDatos, "paciente", elegido.NombreCompleto(),
                elegido.getCodigoId(), elegido.getDni())) return;
        arbol.setRaiz(arbol.eliminarPaciente(arbol.getRaiz(), elegido));
        boolean guardado = AlmacenarPacientes.GuardarEnArchivo(arbol);
        recargar();
        if (guardado) Mensajes.Mostrar("Paciente eliminado.");
    }
}
