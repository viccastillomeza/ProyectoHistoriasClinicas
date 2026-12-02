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

        ActualizarVista();
    }

    private void ActualizarVista() {
        validacion.limpiar();
        Lista = AlmacenarEspecialidades.Recuperar();
        ProcesosEspecialidades.MostrarDatos(vista.tblDatos, Lista.getLista(), Lista.cantidad());
        ProcesosEspecialidades.LimpiarEntradas(vista);
        pos = -1;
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
                pos = Lista.BuscarEsp(idBuscado);
                if (pos == -1) {
                    Mensajes.Mostrar("El ID " + idBuscado + " no existe.");
                } else {
                    validacion.limpiar();
                    ProcesosEspecialidades.MostrarUnaEspecialidad(Lista.RecuperarEsp(pos), vista);
                }
            }
        }

        if (e.getSource() == vista.btnActualizar) {
            if (pos != -1) {
                validarNombreDuplicado(pos);
                if (!validacion.comprobar()) {
                    return;
                }
            }
            Especialidad nuevaEsp = ProcesosEspecialidades.LeerEspecialidad(vista);
            Lista.ActualizarEsp(pos, nuevaEsp);
            if (AlmacenarEspecialidades.Guardar(Lista)) {
                Mensajes.Mostrar("Datos de la especialidad actualizados.");
            }
            ActualizarVista();
        } else {
            Mensajes.Mostrar("Primero consulte una especialidad para actualizarla.");
        }

        if (e.getSource() == vista.btnEliminar) {
            int seleccion = SeleccionRegistro.filaSeleccionada(vista.tblDatos);
            String idBuscado = seleccion >= 0
                    ? (String) vista.tblDatos.getModel().getValueAt(seleccion, 0)
                    : Mensajes.Leer("Ingrese el ID de la especialidad (por ejemplo, ESP-1) a eliminar:");
            if (idBuscado != null) {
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
