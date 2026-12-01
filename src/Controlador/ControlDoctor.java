package Controlador;

import Estructura.ListaDoctores;
import Modelo.Doctor;
import Persistencia.AlmacenarDoctores;
import Procesos.*;
import Vista.frmDoctor;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

public class ControlDoctor {
    private final frmDoctor vista;
    private final ValidacionFormulario validacion;
    private ListaDoctores lista;

    public ControlDoctor(frmDoctor vista) {
        this.vista = vista;
        validacion = new ValidacionFormulario(vista);
        validacion.positivo(vista.txtDni, "DNI");
        validacion.nombre(vista.txtApellidos, "Apellidos");
        validacion.nombre(vista.txtNombres, "Nombres");
        validacion.opcion(vista.cbxEspecialidad, "Especialidad");
        validacion.opcion(vista.cbxTurno, "Turno");
        ProcesosDoctores.CargarEspecialidades(vista);
        vista.cbxEspecialidad.addPopupMenuListener(new PopupMenuListener() {
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) { ProcesosDoctores.CargarEspecialidades(vista); }
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {}
            public void popupMenuCanceled(PopupMenuEvent e) {}
        });
        SeleccionRegistro.preparar(vista.tblDatos);
        vista.tblDatos.getSelectionModel().addListSelectionListener(e -> {
            int fila = SeleccionRegistro.filaSeleccionada(vista.tblDatos);
            vista.btnActualizar.setEnabled(fila >= 0);
            if (!e.getValueIsAdjusting() && fila >= 0) cargar(fila);
        });
        vista.btnRegistrar.addActionListener(e -> guardar(false));
        vista.btnActualizar.addActionListener(e -> guardar(true));
        vista.btnConsultar.addActionListener(e -> {
            int fila = buscar(true);
            if (fila >= 0) mostrar(fila);
        });
        vista.btnEliminar.addActionListener(e -> eliminar());
        recargar();
    }

    private void recargar() {
        validacion.limpiar();
        lista = AlmacenarDoctores.RecuperarListaDoc();
        ProcesosDoctores.MostrarDatos(vista.tblDatos, lista);
        ProcesosDoctores.LimpiarEntradas(vista);
        vista.btnActualizar.setEnabled(false);
    }

    private int buscar(boolean porNombre) {
        return SeleccionRegistro.buscar(vista.tblDatos, "doctor", 1, 2, 3, porNombre);
    }

    private void cargar(int fila) {
        validacion.limpiar();
        Doctor doc = lista.RecuperarDoc(fila);
        ProcesosDoctores.MostrarUnDoctor(doc, vista);
        if (doc.requiereSeparacion()) {
            validacion.mostrarNota("Ficha anterior: separa los apellidos y los nombres y pulsa Actualizar.");
        }
    }

    private void mostrar(int fila) {
        int visible = vista.tblDatos.convertRowIndexToView(fila);
        vista.tblDatos.setRowSelectionInterval(visible, visible);
        vista.tblDatos.scrollRectToVisible(vista.tblDatos.getCellRect(visible, 0, true));
        cargar(fila);
    }

    private void guardar(boolean editar) {
        int actual = editar ? SeleccionRegistro.filaSeleccionada(vista.tblDatos) : -1;
        if (editar && actual < 0) return;
        String dni = vista.txtDni.getText().trim();
        String apellidos = SeleccionRegistro.normalizar(vista.txtApellidos.getText());
        String nombres = SeleccionRegistro.normalizar(vista.txtNombres.getText());
        validacion.conflicto(vista.txtDni, null);
        for (int i = 0; i < lista.CantidadDoc(); i++) {
            if (i == actual) continue;
            Doctor doc = lista.RecuperarDoc(i);
            if (ValidacionFormulario.positivo(dni) && dni.equals(doc.getDni())) {
                if (!editar && coincideNombre(doc, apellidos, nombres)) {
                    mostrar(i);
                    Mensajes.Mostrar("Este usuario ya existe.\nID: " + doc.getCodigoId());
                    return;
                }
                validacion.conflicto(vista.txtDni, "El DNI ya pertenece a la ficha " + doc.getCodigoId() + ". Revisa los datos.");
            }
        }
        ProcesosDoctores.CargarEspecialidades(vista);
        if (!validacion.comprobar()) return;
        Doctor doc = ProcesosDoctores.LeerDoctor(vista);
        if (editar) lista.ActualizarDoc(actual, doc);
        else lista.AgregarDoc(doc);
        boolean guardado = AlmacenarDoctores.GuardarListaDoc(lista);
        recargar();
        if (guardado) Mensajes.Mostrar((editar ? "Doctor actualizado." : "Doctor registrado.") + "\nID: " + doc.getCodigoId());
    }

    private boolean coincideNombre(Doctor doc, String apellidos, String nombres) {
        if (apellidos.isEmpty() || nombres.isEmpty()) return false;
        if (doc.requiereSeparacion()) {
            return (apellidos + " " + nombres).equals(SeleccionRegistro.normalizar(doc.getNombreCompleto()));
        }
        return apellidos.equals(SeleccionRegistro.normalizar(doc.getApellidos()))
                && nombres.equals(SeleccionRegistro.normalizar(doc.getNombres()));
    }

    private void eliminar() {
        int fila = SeleccionRegistro.filaSeleccionada(vista.tblDatos);
        if (fila < 0) fila = buscar(false);
        if (fila < 0) return;
        Doctor doc = lista.RecuperarDoc(fila);
        if (!SeleccionRegistro.confirmar(vista.tblDatos, "doctor", doc.getNombreCompleto(), doc.getCodigoId(), doc.getDni())) return;
        lista.EliminarDoc(fila);
        boolean guardado = AlmacenarDoctores.GuardarListaDoc(lista);
        recargar();
        if (guardado) Mensajes.Mostrar("Doctor eliminado.");
    }
}
