package Procesos;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.TableModel;

/** Resuelve una búsqueda a la fila del modelo, incluso cuando hay homónimos. */
public class SeleccionRegistro {
    public static String normalizar(String texto) {
        return Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFC)
                .replaceAll("(?U)\\s+", " ").trim().toLowerCase(Locale.ROOT);
    }

    public static void preparar(JTable tabla) {
        tabla.setDefaultEditor(Object.class, null);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    public static int compararId(String a, String b) {
        String numeroA = a.substring(a.indexOf('-') + 1);
        String numeroB = b.substring(b.indexOf('-') + 1);
        boolean decimalA = numeroA.matches("[0-9]+");
        boolean decimalB = numeroB.matches("[0-9]+");
        if (decimalA != decimalB) return decimalA ? -1 : 1;
        if (decimalA) {
            int orden = new java.math.BigInteger(numeroA).compareTo(new java.math.BigInteger(numeroB));
            if (orden != 0) return orden;
        }
        return a.compareToIgnoreCase(b);
    }

    public static void ordenarPorId(JTable tabla) {
        javax.swing.table.TableRowSorter<TableModel> orden = new javax.swing.table.TableRowSorter<>(tabla.getModel());
        orden.setComparator(0, (String a, String b) -> compararId(a, b));
        orden.setSortKeys(List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING)));
        orden.setSortsOnUpdates(true);
        tabla.setRowSorter(orden);
    }

    public static void mostrarPorId(JTable tabla, TableModel modelo) {
        tabla.clearSelection();
        tabla.setRowSorter(null);
        tabla.setModel(modelo);
        ordenarPorId(tabla);
    }

    public static int filaSeleccionada(JTable tabla) {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? -1 : tabla.convertRowIndexToModel(fila);
    }

    private static class Coincidencia {
        final int fila;
        final String descripcion;
        Coincidencia(int fila, String descripcion) {
            this.fila = fila;
            this.descripcion = descripcion;
        }
        @Override public String toString() { return descripcion; }
    }

    // En ambos modelos la primera columna contiene el ID permanente.
    public static int buscar(JTable tabla, String tipo, int colDni, int colNombre, int colOtroNombre, boolean porNombre) {
        String pregunta = (porNombre ? "Ingresa el apellido, el ID o el DNI del " : "Ingresa el ID o el DNI del ") + tipo;
        String consulta = normalizar(JOptionPane.showInputDialog(tabla, pregunta + ":"));
        if (consulta.isEmpty()) return -1;
        TableModel modelo = tabla.getModel();
        List<Coincidencia> opciones = new ArrayList<>();
        for (int fila = 0; fila < modelo.getRowCount(); fila++) {
            String id = String.valueOf(modelo.getValueAt(fila, 0));
            String dni = String.valueOf(modelo.getValueAt(fila, colDni));
            String nombre = String.valueOf(modelo.getValueAt(fila, colNombre));
            if (colOtroNombre >= 0) nombre += " " + modelo.getValueAt(fila, colOtroNombre);
            if (consulta.equals(normalizar(id)) || consulta.equals(dni)
                    || (porNombre && (" " + normalizar(nombre)).contains(" " + consulta))) {
                opciones.add(new Coincidencia(fila, nombre + "  |  DNI " + dni + "  |  " + id));
            }
        }
        if (opciones.isEmpty()) {
            JOptionPane.showMessageDialog(tabla, "No se encontró ningún registro con ese dato.");
            return -1;
        }
        if (opciones.size() == 1) return opciones.get(0).fila;
        Object elegida = JOptionPane.showInputDialog(tabla, "Hay varias coincidencias. Elige la ficha por DNI o ID.",
                "Seleccionar " + tipo, JOptionPane.QUESTION_MESSAGE, null, opciones.toArray(), opciones.get(0));
        return elegida == null ? -1 : ((Coincidencia) elegida).fila;
    }

    public static boolean confirmar(JTable tabla, String tipo, String nombre, String id, String dni) {
        String pregunta = "¿Desea eliminar al " + tipo + ": " + nombre + "?\nID: " + id + "   |   DNI: " + dni;
        return JOptionPane.showConfirmDialog(tabla, pregunta, "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
