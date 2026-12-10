package Procesos;

import Estructura.*;
import Modelo.HistoriaClinica;
import Modelo.Paciente;
import Persistencia.AlmacenarDoctores;
import Persistencia.AlmacenarEspecialidades;
import Vista.DetalleAtencion;
import Vista.frmReportes;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Stack;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ProcesosReportes {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("d/M/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    // Carga los médicos y especialidades registrados en los combos de ambas pestañas
    public static void CargarCombos(frmReportes f) {
        // 1. Combo de Doctores (para RF-08)
        f.cbxDoctor.removeAllItems();
        ListaDoctores listaDoc = AlmacenarDoctores.RecuperarListaDoc();
        if (listaDoc.CantidadDoc() == 0) {
            f.cbxDoctor.addItem("SIN DOCTORES REGISTRADOS");
        } else {
            for (int i = 0; i < listaDoc.CantidadDoc(); i++) {
                f.cbxDoctor.addItem(listaDoc.RecuperarDoc(i).getNombreCompleto());
            }
        }

        // 2. Combo de Especialidades (para RF-09)
        f.cbxEspecialidad.removeAllItems();
        f.cbxEspecialidad.addItem("TODAS");
        ListaEspecialidades listaEsp = AlmacenarEspecialidades.Recuperar();
        for (int i = 0; i < listaEsp.cantidad(); i++) {
            f.cbxEspecialidad.addItem(listaEsp.RecuperarEsp(i).getNom());
        }

        // 3. Autocompletar fechas con el día actual
        String hoy = ProcesosHistorias.FechaActual();
        f.txtFechaDia.setText(hoy);
        f.txtFechaInicio.setText(hoy);
        f.txtFechaFin.setText(hoy);
    }

    // Convierte un texto dd/MM/yyyy (o d/M/yyyy) a LocalDate en modo estricto
    public static LocalDate ConvertirFecha(String textoFecha) {
        return LocalDate.parse(textoFecha.trim(), FORMATO_FECHA);
    }

    // Muestra las atenciones respetando estrictamente el orden de la lista recibida (LIFO o Prioridad)
    private static void mostrarAtenciones(JTable tabla, List<HistoriaClinica> filas) {
        String[] columnas = {"Nro", "ID de atención", "DNI", "Paciente", "Especialidad", "Doctor",
                "Fecha", "Prioridad", "Diagnóstico", "Tratamiento"};
        DefaultTableModel modelo = new DefaultTableModel(null, columnas);
        for (int i = 0; i < filas.size(); i++) {
            modelo.addRow(filas.get(i).Registro(i + 1));
        }
        tabla.clearSelection();
        tabla.setRowSorter(null);
        tabla.setModel(modelo);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] anchos = {45, 145, 90, 170, 145, 170, 100, 160, 220, 220};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    // Ordena solo la vista por ID; la pila conserva su orden para POP y Peek.
    public static void MostrarPila(JTable tabla, PilaAtenciones pilaAt, DetalleAtencion panel) {
        Stack<HistoriaClinica> st = pilaAt.getPila();
        List<HistoriaClinica> ordenPorId = new ArrayList<>();
        for (int i = st.size() - 1; i >= 0; i--) {
            ordenPorId.add(st.get(i));
        }
        ordenPorId.sort((a, b) -> SeleccionRegistro.compararId(a.getNumHistoria(), b.getNumHistoria()));
        mostrarAtenciones(tabla, ordenPorId);

        if (pilaAt.EstaVacia()) {
            panel.mostrarResumen("No existen atenciones en la pila para el médico y fecha indicados.");
        } else {
            HistoriaClinica primera = pilaAt.VerPrimera();
            HistoriaClinica ultima = pilaAt.VerUltima();
            panel.mostrarResumen(
                "Total de atenciones del médico en el día : " + pilaAt.Cantidad() + "\n" +
                "Primera atención del día (Base)          : " + primera.getNumHistoria() + " - " + primera.getNombrePaciente() + "\n" +
                "Última atención registrada (Cima / Peek) : " + ultima.getNumHistoria() + " - " + ultima.getNombrePaciente()
            );
        }
    }

    // Muestra la Cola de Prioridad respetando el orden del Comparador y genera su resumen
    public static void MostrarCola(JTable tabla, ColaAtenciones colaAt, DetalleAtencion panel) {
        PriorityQueue<HistoriaClinica> copia = new PriorityQueue<>(new ComparadorAtenciones());
        copia.addAll(colaAt.getCola());

        List<HistoriaClinica> ordenPrioridad = new ArrayList<>();
        int cEmerg = 0, cUrg = 0, cExt = 0;
        while (!copia.isEmpty()) {
            HistoriaClinica hc = copia.poll();
            ordenPrioridad.add(hc);
            if (hc.getPrioridad().startsWith("1")) cEmerg++;
            else if (hc.getPrioridad().startsWith("2")) cUrg++;
            else cExt++;
        }
        mostrarAtenciones(tabla, ordenPrioridad);

        if (colaAt.EstaVacia()) {
            panel.mostrarResumen("No existen atenciones en la cola para el rango de fechas y especialidad seleccionados.");
        } else {
            HistoriaClinica frente = colaAt.VerFrente();
            panel.mostrarResumen(
                "Total de atenciones en el rango          : " + colaAt.Cantidad() + "\n" +
                "   - Emergencias (Prioridad 1)           : " + cEmerg + "\n" +
                "   - Urgencias (Prioridad 2)             : " + cUrg + "\n" +
                "   - Consulta Externa (Prioridad 3)      : " + cExt + "\n" +
                "Atención prioritaria al frente (Peek)    : " + frente.getNumHistoria() + " - " + frente.getNombrePaciente() + " [" + frente.getPrioridad() + "]"
            );
        }
    }

    // Construye y muestra la vista previa de la Historia Clínica antes de exportar a PDF
    public static void MostrarVistaPreviaPDF(Paciente pac, ListaHistorias historial, frmReportes f) {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================================\n");
        sb.append("                POSTA MÉDICA - HISTORIA CLÍNICA DEL PACIENTE              \n");
        sb.append("==========================================================================\n");
        sb.append("DNI          : ").append(pac.getDni()).append("\n");
        sb.append("Paciente     : ").append(pac.NombreCompleto()).append("\n");
        sb.append("Edad         : ").append(pac.getEdad() > 0 ? pac.getEdad() + " años" : "No registrado").append("\n");
        sb.append("Sexo         : ").append(pac.getSexo()).append("\n");
        sb.append("Teléfono     : ").append(pac.getTelefono()).append("\n");
        sb.append("Total visitas: ").append(historial.Cantidad()).append("\n");
        sb.append("--------------------------------------------------------------------------\n");

        if (historial.Cantidad() == 0) {
            sb.append("El paciente aún no registra atenciones médicas.\n");
        } else {
            NodoHistoria aux = historial.getIni();
            int nro = 0;
            while (aux != null) {
                nro++;
                HistoriaClinica hc = aux.getDato();
                sb.append("ATENCIÓN #").append(nro)
                        .append("  |  ID de atención: ").append(hc.getNumHistoria())
                        .append("  |  Fecha: ").append(hc.getFecha()).append("\n");
                sb.append("  Especialidad : ").append(hc.getEspecialidad()).append("\n");
                sb.append("  Médico       : ").append(hc.getDoctor()).append("\n");
                sb.append("  Prioridad    : ").append(hc.getPrioridad()).append("\n");
                sb.append("  Diagnóstico  : ").append(hc.getDiagnostico()).append("\n");
                sb.append("  Tratamiento  : ").append(hc.getTratamiento()).append("\n");
                sb.append("--------------------------------------------------------------------------\n");
                aux = aux.getSig();
            }
        }
        f.txaVistaPrevia.setText(sb.toString());
        f.txaVistaPrevia.setCaretPosition(0);
    }
}//fin de la clase
