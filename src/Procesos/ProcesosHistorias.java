package Procesos;

import Estructura.*;
import Modelo.Doctor;
import Modelo.Especialidad;
import Modelo.HistoriaClinica;
import Persistencia.AlmacenarDoctores;
import Persistencia.AlmacenarEspecialidades;
import Vista.frmHistoriaClinica;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ProcesosHistorias {

    // Carga las Especialidades y Doctores registrados en sus respectivos archivos .bin
    public static void CargarCombos(frmHistoriaClinica f) {
        f.cbxEspecialidad.removeAllItems();
        ListaEspecialidades listaEsp = AlmacenarEspecialidades.Recuperar();
        for (int i = 0; i < listaEsp.cantidad(); i++) {
            f.cbxEspecialidad.addItem(listaEsp.RecuperarEsp(i).getNom());
        }

        ListaDoctores doctores = AlmacenarDoctores.RecuperarListaDoc();
        f.cbxEspecialidad.addActionListener(e -> filtrarDoctores(f, doctores));
        filtrarDoctores(f, doctores);
    }

    private static void filtrarDoctores(frmHistoriaClinica f, ListaDoctores doctores) {
        String especialidad = (String) f.cbxEspecialidad.getSelectedItem();
        f.cbxDoctor.removeAllItems();
        if (especialidad != null) {
            String claveEsp = Especialidad.claveNombre(especialidad);
            for (int i = 0; i < doctores.CantidadDoc(); i++) {
                Doctor doctor = doctores.RecuperarDoc(i);
                if (claveEsp.equals(Especialidad.claveNombre(doctor.getEspecialidad()))) {
                    f.cbxDoctor.addItem(doctor.getNombreCompleto());
                }
            }
        }
        f.cbxDoctor.setEnabled(f.cbxDoctor.getItemCount() > 0);
    }

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(java.time.format.ResolverStyle.STRICT);

    public static boolean fechaValida(String texto) {
        if (texto == null || !texto.trim().matches("[0-9]{2}/[0-9]{2}/[0-9]{4}")) return false;
        try {
            return LocalDate.parse(texto.trim(), FECHA).getYear() > 0;
        } catch (java.time.format.DateTimeParseException ex) {
            return false;
        }
    }

    // Devuelve la fecha actual del sistema en formato dd/MM/yyyy
    public static String FechaActual() {
        return LocalDate.now().format(FECHA);
    }

    // Muestra todos los nodos ordenados por ID (comportamiento por defecto)
    public static void MostrarDatos(JTable tabla, ListaHistorias lista) {
        MostrarDatos(tabla, lista, true);
    }

    // Permite elegir entre ordenar por ID o respetar el orden actual de la Lista Enlazada
    public static void MostrarDatos(JTable tabla, ListaHistorias lista, boolean ordenarPorId) {
        String titulos[] = {
            "ID", "DNI", "Apellidos", "Nombres",
            "Especialidad", "Doctor", "Fecha", "Prioridad", "Diagnóstico", "Tratamiento"
        };
        DefaultTableModel mt = new DefaultTableModel(null, titulos);
        NodoHistoria aux = lista.getIni();
        while (aux != null) {
            mt.addRow(aux.getDato().filaAtencion());
            aux = aux.getSig();
        }
        if (ordenarPorId) {
            SeleccionRegistro.mostrarPorId(tabla, mt);
        } else {
            tabla.clearSelection();
            tabla.setRowSorter(null);
            tabla.setModel(mt);
        }
        int anchoId = tabla.getFontMetrics(tabla.getFont()).stringWidth("HC-000000000000") + 22;
        tabla.getColumnModel().getColumn(0).setMinWidth(anchoId);
    }

    // Lee los controles del formulario y crea un objeto HistoriaClinica
    public static HistoriaClinica LeerHistoria(frmHistoriaClinica f) {
        HistoriaClinica hc = new HistoriaClinica();
        hc.setDniPaciente(f.txtDniPaciente.getText().trim());
        hc.setDatosPaciente(f.txtApellidosPaciente.getText().trim(), f.txtNombresPaciente.getText().trim());
        hc.setEspecialidad(f.cbxEspecialidad.getSelectedItem().toString());
        hc.setDoctor(f.cbxDoctor.getSelectedItem().toString());
        hc.setFecha(f.txtFecha.getText().trim());
        hc.setPrioridad(f.cbxPrioridad.getSelectedItem().toString());
        hc.setDiagnostico(f.txtDiagnostico.getText().trim());
        hc.setTratamiento(f.txtTratamiento.getText().trim());
        return hc;
    }

    // Limpia los campos y coloca la fecha actual automáticamente
    public static void LimpiarEntradas(frmHistoriaClinica f) {
        f.txtDniPaciente.setText("");
        f.txtApellidosPaciente.setText("");
        f.txtNombresPaciente.setText("");
        if (f.cbxEspecialidad.getItemCount() > 0) f.cbxEspecialidad.setSelectedIndex(0);
        if (f.cbxDoctor.getItemCount() > 0) f.cbxDoctor.setSelectedIndex(0);
        f.txtFecha.setText(FechaActual());
        f.cbxPrioridad.setSelectedIndex(2);
        f.txtDiagnostico.setText("");
        f.txtTratamiento.setText("");
        f.txtDniPaciente.requestFocusInWindow();
    }

    // Carga los datos de una historia en el formulario para editarla
    public static void MostrarUnaHistoria(HistoriaClinica hc, frmHistoriaClinica f) {
        f.txtDniPaciente.setText(hc.getDniPaciente());
        f.txtApellidosPaciente.setText(hc.getApellidosPaciente());
        f.txtNombresPaciente.setText(hc.getNombresPaciente());
        seleccionarPorClave(f.cbxEspecialidad, hc.getEspecialidad(), true);
        seleccionarPorClave(f.cbxDoctor, hc.getDoctor(), false);
        f.txtFecha.setText(hc.getFecha());
        f.cbxPrioridad.setSelectedItem(hc.getPrioridad());
        f.txtDiagnostico.setText(hc.getDiagnostico());
        f.txtTratamiento.setText(hc.getTratamiento());
    }

    private static void seleccionarPorClave(JComboBox<String> combo, String valor, boolean sinTildes) {
        combo.setSelectedIndex(-1);
        if (valor == null || valor.isBlank()) return;
        String buscado = sinTildes ? Especialidad.claveNombre(valor) : SeleccionRegistro.normalizar(valor);
        for (int i = 0; i < combo.getItemCount(); i++) {
            String item = combo.getItemAt(i);
            String actual = sinTildes ? Especialidad.claveNombre(item) : SeleccionRegistro.normalizar(item);
            if (buscado.equals(actual)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}//fin de la clase