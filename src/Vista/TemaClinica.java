package Vista;

import java.awt.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.text.JTextComponent;

final class TemaClinica {
    static final Color FONDO = new Color(0xEEF4F5);
    private static final Color PETROLEO = new Color(0x00695C);
    private static final Color TEXTO = new Color(0x17333B);
    private static final Color AZUL = new Color(0x245477);
    private static final Color ROJO = new Color(0x922D36);
    private static final Color BORDE = new Color(0xBDD0D2);
    private static final Font CUERPO = new Font("Segoe UI", Font.PLAIN, 15);
    private static final Font BOTON = CUERPO.deriveFont(Font.BOLD, 14f);

    private TemaClinica() {}

    static JPanel pagina(String titulo, Container contenido) {
        decorar(contenido);
        JPanel pagina = new JPanel(new BorderLayout(0, 6));
        pagina.setBackground(FONDO);
        JLabel nombre = new JLabel(titulo);
        nombre.setForeground(TEXTO);
        nombre.setFont(new Font("Cambria", Font.BOLD, 28));
        nombre.setBorder(BorderFactory.createEmptyBorder(6, 14, 0, 10));
        pagina.add(nombre, BorderLayout.NORTH);
        pagina.add(contenido, BorderLayout.CENTER);
        return pagina;
    }

    static void pestanas(JTabbedPane tabs) {
        tabs.setFont(BOTON);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected void paintTabBackground(Graphics g, int posicion, int indice,
                    int x, int y, int ancho, int alto, boolean activa) {
                g.setColor(activa ? PETROLEO : FONDO);
                g.fillRect(x, y, ancho, alto);
            }
        });
        Runnable actualizar = () -> {
            for (int i = 0; i < tabs.getTabCount(); i++) {
                tabs.setForegroundAt(i, i == tabs.getSelectedIndex() ? Color.WHITE : TEXTO);
            }
        };
        actualizar.run();
        tabs.addChangeListener(e -> actualizar.run());
    }

    private static void decorar(Component c) {
        if (c instanceof JButton boton) {
            String texto = boton.getText();
            if (texto == null || texto.isBlank()) return;
            String accion = texto.toUpperCase(Locale.ROOT);
            Color fondo = Color.WHITE, tinta = TEXTO, borde = BORDE;
            if (accion.startsWith("REGISTR") || accion.startsWith("ACTUALIZ") || accion.equals("INGRESAR")) {
                fondo = PETROLEO; tinta = Color.WHITE; borde = fondo;
            } else if (accion.startsWith("VALIDAR") || accion.startsWith("BUSCAR") || accion.startsWith("CONSULTAR")) {
                fondo = AZUL; tinta = Color.WHITE; borde = fondo;
            } else if (accion.startsWith("ELIMINAR")) {
                borde = ROJO; tinta = ROJO;
            }
            boton.setUI(new BasicButtonUI());
            boton.setOpaque(true);
            boton.setFont(BOTON);
            boton.setForeground(tinta);
            boton.setBackground(fondo);
            boton.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borde),
                    BorderFactory.createEmptyBorder(3, 6, 3, 6)));
            Color normal = fondo;
            Runnable estado = () -> boton.setBackground(boton.isEnabled() ? normal : FONDO);
            boton.addPropertyChangeListener("enabled", e -> estado.run());
            estado.run();
            return;
        }
        if (c instanceof JTable tabla) {
            tabla.setFont(CUERPO);
            tabla.setForeground(TEXTO);
            tabla.setBackground(Color.WHITE);
            tabla.setGridColor(BORDE);
            tabla.setSelectionBackground(new Color(0xCAE8E3));
            tabla.setSelectionForeground(TEXTO);
            tabla.setRowHeight(30);
            tabla.getTableHeader().setFont(BOTON);
            tabla.getTableHeader().setForeground(Color.WHITE);
            tabla.getTableHeader().setBackground(PETROLEO);
            return;
        }
        if (c instanceof JTextComponent || c instanceof JComboBox<?>) {
            c.setFont(CUERPO);
            c.setBackground(Color.WHITE);
            c.setForeground(TEXTO);
        }
        if (c instanceof JPanel || c instanceof JViewport) c.setBackground(Color.WHITE);
        if (c instanceof JTabbedPane tabs) pestanas(tabs);
        if (c instanceof JComponent jc) tituloBorde(jc.getBorder());
        if (c instanceof Container cont && !(c instanceof JComboBox<?>)) {
            for (Component hijo : cont.getComponents()) decorar(hijo);
        }
    }

    private static void tituloBorde(Border borde) {
        if (borde instanceof TitledBorder titulo) {
            titulo.setTitleColor(TEXTO);
            titulo.setTitleFont(CUERPO.deriveFont(Font.BOLD, 12f));
            titulo.setBorder(BorderFactory.createLineBorder(BORDE));
        } else if (borde instanceof CompoundBorder compuesto) {
            tituloBorde(compuesto.getOutsideBorder());
            tituloBorde(compuesto.getInsideBorder());
        }
    }
}
