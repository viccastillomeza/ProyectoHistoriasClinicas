package Vista;

import Procesos.SeleccionRegistro;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.TableModel;

/** Presenta el resumen del reporte y la atención seleccionada en su panel derecho. */
public final class DetalleAtencion {
    private final JTable tabla;
    private final JTextArea panel;
    private String resumen = "";

    public DetalleAtencion(JTable tabla, JTextArea panel) {
        this.tabla = tabla;
        this.panel = panel;
        SeleccionRegistro.preparar(tabla);
        panel.setEditable(false);
        panel.setLineWrap(true);
        panel.setWrapStyleWord(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizar();
        });
    }

    public void mostrarResumen(String resumen) {
        this.resumen = resumen;
        actualizar();
    }

    private void actualizar() {
        StringBuilder contenido = new StringBuilder(resumen);
        int fila = SeleccionRegistro.filaSeleccionada(tabla);
        if (fila >= 0) {
            TableModel modelo = tabla.getModel();
            contenido.append("\n\nDETALLE DE LA ATENCIÓN SELECCIONADA\n");
            // La primera columna enumera filas. Los datos de la atención comienzan en el ID.
            for (int columna = 1; columna < modelo.getColumnCount(); columna++) {
                Object valor = modelo.getValueAt(fila, columna);
                contenido.append('\n').append(modelo.getColumnName(columna)).append(": ");
                if (valor != null) contenido.append(valor);
            }
        }
        panel.setText(contenido.toString());
        panel.setCaretPosition(0);
    }
}
