package Controlador;

import Estructura.ArbolPaciente;
import Estructura.ListaHistorias;
import Estructura.NodoHistoria;
import Estructura.NodoPaciente;
import Modelo.HistoriaClinica;
import Modelo.Paciente;
import Ordenamientos.OrdenarHistorias;
import Persistencia.AlmacenarHistorias;
import Persistencia.AlmacenarPacientes;
import Procesos.Mensajes;
import Procesos.ProcesosHistorias;
import Procesos.SeleccionRegistro;
import Procesos.ValidacionFormulario;
import Vista.frmHistoriaClinica;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class ControlHistoria {
    private final frmHistoriaClinica vista;
    private final ValidacionFormulario validacion;
    private ListaHistorias lista;
    private NodoHistoria editando;

    public ControlHistoria(frmHistoriaClinica vista) {
        this.vista = vista;
        vista.btnOrdenar.setText("ORDENAR A-Z");
        vista.btnCargarSeleccion.setText("CARGAR PARA EDITAR");

        validacion = new ValidacionFormulario(vista);
        validacion.requerido(vista.txtDniPaciente, "DNI");
        validacion.agregar(vista.txtFecha, "Fecha", "Ingresa una fecha válida en formato dd/MM/aaaa.",
                () -> ProcesosHistorias.fechaValida(vista.txtFecha.getText()));
        validacion.requerido(vista.txtApellidosPaciente, "Apellidos");
        validacion.requerido(vista.txtNombresPaciente, "Nombres");
        validacion.agregar(vista.cbxEspecialidad, "Especialidad", "Selecciona una especialidad del catálogo.",
                () -> vista.cbxEspecialidad.getSelectedItem() != null);
        validacion.agregar(vista.cbxDoctor, "Doctor", "Selecciona un doctor de la especialidad. Si la lista está vacía, registra uno en Doctores.",
                () -> vista.cbxDoctor.getSelectedIndex() >= 0);

        SeleccionRegistro.preparar(vista.tblDatos);
        vista.btnValidarDni.addActionListener(e -> validarDni());
        vista.btnRegistrar.addActionListener(e -> guardar());
        vista.btnActualizar.addActionListener(e -> guardar());
        vista.btnBuscarDni.addActionListener(e -> buscar(true));
        vista.btnBuscarNombre.addActionListener(e -> buscar(false));
        vista.btnMostrarTodos.addActionListener(e -> recargar());
        vista.btnCargarSeleccion.addActionListener(e -> cargar());
        vista.btnEliminar.addActionListener(e -> eliminar());
        vista.btnOrdenar.addActionListener(e -> ordenarPorPaciente());
        ProcesosHistorias.CargarCombos(vista);
        recargar();
    }

    private void recargar() {
        lista = AlmacenarHistorias.Recuperar();
        ProcesosHistorias.MostrarDatos(vista.tblDatos, lista, true);
        limpiarEdicion();
    }

    private void limpiarEdicion() {
        editando = null;
        validacion.limpiar();
        ProcesosHistorias.LimpiarEntradas(vista);
        vista.btnRegistrar.setEnabled(true);
        vista.btnActualizar.setEnabled(false);
    }

    private void ordenarPorPaciente() {
        if (lista.Cantidad() == 0) {
            Mensajes.Mostrar("No hay atenciones registradas para ordenar.");
            return;
        }
        OrdenarHistorias.OrdenarPorNombrePaciente(lista);
        boolean guardado = AlmacenarHistorias.Guardar(lista);
        if (!guardado) {
            recargar();
            return;
        }
        limpiarEdicion();
        ProcesosHistorias.MostrarDatos(vista.tblDatos, lista, false);
        validacion.mostrarNota("Atenciones ordenadas alfabéticamente por paciente (Ordenamiento por Selección).");
    }

    private void validarDni() {
        String dni = vista.txtDniPaciente.getText().trim();
        if (dni.isEmpty()) {
            validacion.mostrarNota("Escribe el DNI del paciente que deseas consultar.");
            vista.txtDniPaciente.requestFocusInWindow();
            return;
        }
        ArbolPaciente pacientes = AlmacenarPacientes.RecuperarDeArchivo();
        NodoPaciente encontrado = pacientes.BuscarPorDni(pacientes.getRaiz(), dni);
        if (encontrado == null) {
            vista.txtApellidosPaciente.setText("");
            vista.txtNombresPaciente.setText("");
            validacion.mostrarNota("No se encontró un paciente con ese DNI.");
            return;
        }
        Paciente p = encontrado.getElemento();
        vista.txtApellidosPaciente.setText(p.getApellidos());
        vista.txtNombresPaciente.setText(p.getNombres());
        validacion.mostrarNota("Paciente encontrado: " + p.NombreCompleto() + ".");
    }

    private void guardar() {
        if (!validacion.comprobar()) return;
        HistoriaClinica hc = ProcesosHistorias.LeerHistoria(vista);
        boolean nueva = editando == null;
        if (nueva) {
            hc.setNumHistoria(lista.nuevoId());
            lista.AgregarAlFinal(hc);
        } else {
            hc.setNumHistoria(editando.getDato().getNumHistoria());
            editando.setDato(hc);
        }
        guardarYRecargar((nueva ? "Atención registrada." : "Atención actualizada.") + "\nID: " + hc.getNumHistoria());
    }

    private void guardarYRecargar(String mensaje) {
        boolean guardado = AlmacenarHistorias.Guardar(lista);
        recargar();
        if (guardado) Mensajes.Mostrar(mensaje);
    }

    private void buscar(boolean porDni) {
        String texto = Mensajes.Leer(porDni ? "Ingrese el DNI del paciente:" : "Ingrese apellidos o nombres del paciente:");
        if (texto == null) return;
        if (texto.isBlank()) {
            recargar();
            return;
        }
        ListaHistorias filtrada = porDni ? lista.BuscarPorDni(texto.trim()) : lista.BuscarPorNombres(texto.trim());
        if (filtrada.Cantidad() == 0) {
            Mensajes.Mostrar("No se encontraron atenciones con ese dato.");
            return;
        }
        limpiarEdicion();
        ProcesosHistorias.MostrarDatos(vista.tblDatos, filtrada, true);
    }

    private HistoriaClinica seleccionada() {
        int fila = SeleccionRegistro.filaSeleccionada(vista.tblDatos);
        if (fila < 0) return null;
        String id = (String) vista.tblDatos.getModel().getValueAt(fila, 0);
        NodoHistoria nodo = lista.BuscarPorNumero(id);
        return nodo == null ? null : nodo.getDato();
    }

    private void cargar() {
        HistoriaClinica hc = seleccionada();
        if (hc == null) {
            Mensajes.Mostrar("Selecciona la atención que deseas editar.");
            return;
        }
        editando = lista.BuscarPorNumero(hc.getNumHistoria());
        validacion.limpiar();
        ProcesosHistorias.MostrarUnaHistoria(hc, vista);
        vista.btnRegistrar.setEnabled(false);
        vista.btnActualizar.setEnabled(true);
        String nota = "Editando " + hc.getNumHistoria() + ". ";
        validacion.mostrarNota(nota + (hc.tieneNombreAnterior()
                ? "Separa los apellidos y los nombres del registro anterior. " : "")
                + "Para cancelar y ver todas las atenciones, deja vacía una búsqueda.");
    }

    private String descripcion(HistoriaClinica hc) {
        return hc.getNumHistoria() + "  |  " + hc.getFecha() + "  |  " + hc.getNombrePaciente()
                + "  |  DNI " + hc.getDniPaciente() + "  |  " + hc.getEspecialidad();
    }

    private HistoriaClinica buscarParaEliminar() {
        String consulta = SeleccionRegistro.normalizar(Mensajes.Leer("Ingrese el ID de la atención o el DNI del paciente:"));
        if (consulta.isEmpty()) return null;
        List<HistoriaClinica> coincidencias = new ArrayList<>();
        for (NodoHistoria nodo = lista.getIni(); nodo != null; nodo = nodo.getSig()) {
            HistoriaClinica hc = nodo.getDato();
            if (consulta.equals(SeleccionRegistro.normalizar(hc.getNumHistoria()))
                    || consulta.equals(hc.getDniPaciente())) {
                coincidencias.add(hc);
            }
        }
        if (coincidencias.isEmpty()) {
            Mensajes.Mostrar("No se encontró una atención con ese dato.");
            return null;
        }
        if (coincidencias.size() == 1) return coincidencias.get(0);
        List<String> opciones = coincidencias.stream().map(this::descripcion).toList();
        String elegida = Mensajes.Elegir(vista, "Seleccionar atención",
                "Hay varias atenciones. Elige una por su ID y fecha:", opciones);
        return elegida == null ? null : coincidencias.get(opciones.indexOf(elegida));
    }

    private void eliminar() {
        HistoriaClinica hc = seleccionada();
        if (hc == null) hc = buscarParaEliminar();
        if (hc == null) return;
        int respuesta = Mensajes.Preguntar("Confirmar eliminación", "¿Deseas eliminar esta atención?\n" + descripcion(hc));
        if (respuesta == JOptionPane.YES_OPTION) {
            lista.Eliminar(hc.getNumHistoria());
            guardarYRecargar("Atención eliminada.");
        }
    }
}
