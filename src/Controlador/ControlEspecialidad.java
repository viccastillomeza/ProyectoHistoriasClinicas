package Controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import Estructura.ListaEspecialidades;
import Modelo.Especialidad;
import Persistencia.AlmacenarEspecialidades;
import Procesos.Mensajes;
import Procesos.ProcesosEspecialidades;
import Vista.frmEspecialidad;
import Procesos.ValidacionFormulario;
import Procesos.SeleccionRegistro;

public class ControlEspecialidad implements ActionListener {

    private final ValidacionFormulario validacion;
    frmEspecialidad vista;
    ListaEspecialidades Lista;
    int pos = -1; // Guarda la posición buscada para actualizar

    public ControlEspecialidad(frmEspecialidad f) {
        this.vista = f;
        validacion = new ValidacionFormulario(vista);
        validacion.requerido(vista.txtNombre, "Especialidades");
        validacion.requerido(vista.txtConsultorio, "Consultorio");
        validacion.agregar(vista.txtCosto, "Costo", "Ingresa un importe igual o mayor que cero, por ejemplo 25,50.",
                () -> ProcesosEspecialidades.costoValido(vista.txtCosto.getText()));
        SeleccionRegistro.preparar(vista.tblDatos);
        this.vista.btnRegistrar.addActionListener(this);
        this.vista.btnConsultar.addActionListener(this);
        this.vista.btnActualizar.addActionListener(this);
        this.vista.btnEliminar.addActionListener(this);
        this.vista.tblDatos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = SeleccionRegistro.filaSeleccionada(vista.tblDatos);
                if (fila >= 0) {
                    String id = String.valueOf(vista.tblDatos.getModel().getValueAt(fila, 0));
                    cargar(Lista.BuscarEsp(id));
                }
            }
        });

        ActualizarVista();
    }

    private void ActualizarVista() {
        validacion.limpiar();
        Lista = AlmacenarEspecialidades.Recuperar();
        pos = -1;
        ProcesosEspecialidades.MostrarDatos(vista.tblDatos, Lista.getLista(), Lista.cantidad());
        ProcesosEspecialidades.LimpiarEntradas(vista);
    }

    private void cargar(int indice) {
        if (indice < 0) {
            pos = -1;
            return;
        }
        pos = indice;
        validacion.limpiar();
        ProcesosEspecialidades.MostrarUnaEspecialidad(Lista.RecuperarEsp(pos), vista);
    }

    private void mostrar(int indice) {
        cargar(indice);
        String id = Lista.RecuperarEsp(indice).getCodigoId();
        for (int fila = 0; fila < vista.tblDatos.getModel().getRowCount(); fila++) {
            if (id.equals(vista.tblDatos.getModel().getValueAt(fila, 0))) {
                int visible = vista.tblDatos.convertRowIndexToView(fila);
                vista.tblDatos.setRowSelectionInterval(visible, visible);
                vista.tblDatos.scrollRectToVisible(vista.tblDatos.getCellRect(visible, 0, true));
                break;
            }
        }
    }

    private void validarNombreDuplicado(int omitir) {
        String claveNueva = Especialidad.claveNombre(vista.txtNombre.getText());
        validacion.conflicto(vista.txtNombre, null);
        for (int i = 0; i < Lista.cantidad(); i++) {
            if (i != omitir && claveNueva.equals(Especialidad.claveNombre(Lista.RecuperarEsp(i).getNom()))) {
                validacion.conflicto(vista.txtNombre, "Ya existe una especialidad con ese nombre ("
                        + Lista.RecuperarEsp(i).getCodigoId() + ").");
                break;
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnRegistrar) {
            validarNombreDuplicado(-1);
            if (!validacion.comprobar()) {
                return;
            }
            Especialidad esp = ProcesosEspecialidades.LeerEspecialidad(vista);
            Lista.AgregarEsp(esp);
            if (AlmacenarEspecialidades.Guardar(Lista)) {
                Mensajes.Mostrar("Especialidad médica registrada.\nID: " + esp.getCodigoId());
            }
            ActualizarVista();
        }

        if (e.getSource() == vista.btnConsultar) {
            String idBuscado = Mensajes.Leer("Ingrese el ID de la especialidad (por ejemplo, ESP-1) a buscar:");
            if (idBuscado != null) {
                int encontrada = Lista.BuscarEsp(idBuscado);
                if (encontrada == -1) {
                    pos = -1;
                    vista.tblDatos.clearSelection();
                    ProcesosEspecialidades.LimpiarEntradas(vista);
                    Mensajes.Mostrar("El ID " + idBuscado + " no existe.");
                } else {
                    mostrar(encontrada);
                }
            }
        }

        if (e.getSource() == vista.btnActualizar) {
            if (pos == -1) {
                Mensajes.Mostrar("Primero seleccione una fila o consulte una especialidad para actualizarla.");
                return;
            }
            validarNombreDuplicado(pos);
            if (!validacion.comprobar()) {
                return;
            }
            Especialidad nuevaEsp = ProcesosEspecialidades.LeerEspecialidad(vista);
            Lista.ActualizarEsp(pos, nuevaEsp);
            if (AlmacenarEspecialidades.Guardar(Lista)) {
                Mensajes.Mostrar("Datos de la especialidad actualizados.");
            }
            ActualizarVista();
        }

        if (e.getSource() == vista.btnEliminar) {
            String idBuscado = Mensajes.Leer("Ingrese el ID de la especialidad:");
            if (idBuscado != null && !idBuscado.trim().isEmpty()) {
                int fila = Lista.BuscarEsp(idBuscado);
                if (fila == -1) {
                    Mensajes.Mostrar("El ID " + idBuscado + " no existe.");
                } else {
                    Especialidad elegida = Lista.RecuperarEsp(fila);
                    int resp = Mensajes.Preguntar("Confirmar eliminación", "¿Desea eliminar la especialidad "
                            + elegida.getNom() + " (" + elegida.getCodigoId() + ")?");
                    if (resp == 0) {
                        Lista.EliminarEsp(idBuscado);
                        if (AlmacenarEspecialidades.Guardar(Lista)) {
                            Mensajes.Mostrar("Especialidad eliminada.");
                        }
                        ActualizarVista();
                    }
                }
            }
        }
    }
}//fin clase
