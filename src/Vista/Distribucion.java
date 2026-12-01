package Vista;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import javax.swing.table.TableColumn;

/** Distribución adaptable, independiente del código generado por NetBeans. */
final class Distribucion {
    private Distribucion() {}

    static JPanel panel() { return new JPanel(new BorderLayout(10, 10)); }

    static void cuadricula(JPanel panel, int columnas, int alto, Component... controles) {
        panel.removeAll();
        panel.setLayout(new GridLayout(0, columnas, 10, 8));
        for (Component c : controles) {
            c.setPreferredSize(new Dimension(140, alto));
            panel.add(c);
        }
    }

    static JPanel fila(int columnas, int alto, Component... controles) {
        JPanel p = new JPanel();
        cuadricula(p, columnas, alto, controles);
        return p;
    }

    static JPanel grupo(String titulo, int columnas, int alto, Component... controles) {
        JPanel p = fila(columnas, alto, controles);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(titulo),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        return p;
    }

    static void prepararGrupo(JPanel p, int columnas, int alto, Component... controles) {
        Border borde = p.getBorder();
        cuadricula(p, columnas, alto, controles);
        p.setBorder(BorderFactory.createCompoundBorder(borde, BorderFactory.createEmptyBorder(4,8,8,8)));
    }

    static void rellenar(Container destino, Component superior, Component central) {
        destino.removeAll();
        destino.setLayout(new BorderLayout(10, 10));
        if (destino instanceof JComponent c) c.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        if (superior != null) destino.add(superior, BorderLayout.NORTH);
        destino.add(central, BorderLayout.CENTER);
    }

    static void formulario(JInternalFrame ventana, Component campos, Component acciones, JScrollPane tabla) {
        JPanel arriba = panel();
        arriba.add(campos, BorderLayout.CENTER);
        arriba.add(acciones, BorderLayout.SOUTH);
        tabla.setPreferredSize(new Dimension(750, 230));
        rellenar(ventana.getContentPane(), arriba, tabla);
    }

    static JSplitPane resultados(JScrollPane tabla, JScrollPane resumen) {
        tabla.setMinimumSize(new Dimension(200,100));
        resumen.setMinimumSize(new Dimension(160,100));
        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tabla, resumen);
        division.setResizeWeight(0.65);
        division.setContinuousLayout(true);
        division.setBorder(null);
        return division;
    }

    static void integrar(JInternalFrame ventana) {
        if (ventana.getUI() instanceof BasicInternalFrameUI ui) ui.setNorthPane(null);
        ventana.setBorder(null);
        ventana.setClosable(false);
        ventana.setResizable(false);
        ventana.setIconifiable(false);
        ventana.setMaximizable(false);
        tablas(ventana);
    }

    private static void tablas(Component c) {
        if (c instanceof JTable t) {
            t.setFillsViewportHeight(true);
            t.setRowHeight(Math.max(30, t.getFontMetrics(t.getFont()).getHeight() + 8));
            t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
            for (int i=0;i<t.getColumnCount();i++) {
                TableColumn col=t.getColumnModel().getColumn(i);
                String nombre=t.getColumnName(i).toLowerCase(java.util.Locale.ROOT);
                int ancho=Math.max(60,t.getFontMetrics(t.getFont()).stringWidth(t.getColumnName(i))+18);
                if (nombre.contains("apellido") || nombre.contains("especialidad") || nombre.contains("diagnóstico") || nombre.contains("tratamiento") || nombre.contains("doctor")) ancho=Math.max(ancho,145);
                else if (nombre.contains("nombre") || nombre.contains("prioridad") || nombre.contains("teléfono")) ancho=Math.max(ancho,105);
                if (nombre.equals("fecha")) ancho = t.getFontMetrics(t.getFont()).stringWidth("00/00/0000") + 16;
                col.setPreferredWidth(ancho);
                if (nombre.equals("fecha")) col.setMinWidth(ancho);
                else col.setMinWidth(Math.min(ancho, Math.max(45,t.getFontMetrics(t.getFont()).stringWidth(t.getColumnName(i))+12)));
            }
        }
        if (c instanceof Container p) for(Component hijo:p.getComponents()) tablas(hijo);
    }
}
