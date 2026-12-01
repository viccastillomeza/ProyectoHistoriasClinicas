package Procesos;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.*;

/** Resumen de errores, mensajes por campo y gestión del foco en orden visual. */
public class ValidacionFormulario {
    private static final Color ROJO = new Color(160, 27, 37);
    private final List<Campo> campos = new ArrayList<>();
    private final JLabel resumen = new JLabel(" ");
    private final JLabel detalle = new JLabel(" ");
    private boolean activa;
    private Campo enfocado;
    private String nota = " ";

    private static class Campo {
        final JComponent control;
        final String nombre, instruccion, descripcion;
        final BooleanSupplier valido;
        final Border borde;
        String conflicto, error;

        Campo(JComponent control, String nombre, String instruccion, BooleanSupplier valido) {
            this.control = control;
            this.nombre = nombre;
            this.instruccion = instruccion;
            this.valido = valido;
            borde = control.getBorder();
            descripcion = control.getAccessibleContext().getAccessibleDescription();
        }
    }

    public ValidacionFormulario(JInternalFrame ventana) {
        Container formulario = ventana.getContentPane();
        JPanel contenido = new JPanel(new BorderLayout());
        JPanel avisos = new JPanel(new GridLayout(2, 1));
        avisos.setBorder(BorderFactory.createEmptyBorder(3, 10, 5, 10));
        resumen.setForeground(ROJO);
        avisos.add(resumen);
        avisos.add(detalle);
        contenido.add(formulario, BorderLayout.CENTER);
        contenido.add(avisos, BorderLayout.SOUTH);
        ventana.setContentPane(contenido);
        ventana.pack();
    }

    public void requerido(JTextField control, String nombre) {
        agregar(control, nombre, "Completa este campo.", () -> !control.getText().matches("(?U)\\s*"));
    }

    public static boolean nombreValido(String texto) {
        String nombre = SeleccionRegistro.normalizar(texto);
        return nombre.matches("\\p{L}[\\p{L}\\p{M}.’'\\p{Pd}]*(?: \\p{L}[\\p{L}\\p{M}.’'\\p{Pd}]*)*");
    }

    public void nombre(JTextField control, String etiqueta) {
        agregar(control, etiqueta, "Escribe el nombre o apellido con letras.", () -> nombreValido(control.getText()));
    }

    public static boolean positivo(String texto) {
        return texto != null && texto.trim().matches("0*[1-9][0-9]*");
    }

    public void positivo(JTextField control, String nombre) {
        agregar(control, nombre, "Escribe solo dígitos y un valor mayor que cero.",
                () -> positivo(control.getText()));
    }

    public void opcion(JComboBox<?> control, String nombre) {
        agregar(control, nombre, "Selecciona una opción.", () -> control.getSelectedIndex() >= 0
                && control.getSelectedItem() != null && !control.getSelectedItem().toString().isBlank());
    }

    public void agregar(JComponent control, String nombre, String instruccion, BooleanSupplier valido) {
        Campo campo = new Campo(control, nombre, instruccion, valido);
        campos.add(campo);
        control.getAccessibleContext().setAccessibleName(nombre);
        control.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                enfocado = campo;
                actualizarResumen();
            }
        });
        if (control instanceof JTextField) {
            ((JTextField) control).getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { cambio(campo); }
                public void removeUpdate(DocumentEvent e) { cambio(campo); }
                public void changedUpdate(DocumentEvent e) { cambio(campo); }
            });
        } else if (control instanceof JComboBox) {
            ((JComboBox<?>) control).addActionListener(e -> cambio(campo));
        }
    }

    private void cambio(Campo campo) {
        campo.conflicto = null;
        if (activa) {
            marcar(campo, campo.valido.getAsBoolean() ? null : campo.instruccion);
            actualizarResumen();
        }
    }

    public void conflicto(JComponent control, String mensaje) {
        for (Campo campo : campos) {
            if (campo.control == control) campo.conflicto = mensaje;
        }
    }

    public boolean comprobar() {
        activa = true;
        Campo primero = null;
        for (Campo campo : campos) {
            String error = campo.valido.getAsBoolean() ? campo.conflicto : campo.instruccion;
            marcar(campo, error);
            if (error != null && primero == null) primero = campo;
        }
        enfocado = primero;
        actualizarResumen();
        if (primero == null) return true;
        primero.control.requestFocusInWindow();
        return false;
    }

    public void mostrarNota(String texto) {
        nota = texto;
        actualizarResumen();
    }

    public void limpiar() {
        nota = " ";
        activa = false;
        enfocado = null;
        for (Campo campo : campos) {
            campo.conflicto = null;
            marcar(campo, null);
        }
        actualizarResumen();
    }

    private void marcar(Campo campo, String error) {
        if (Objects.equals(campo.error, error)) return;
        campo.error = error;
        JComponent control = campo.control;
        control.setBorder(error == null ? campo.borde : BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROJO, 2), campo.borde));
        control.getAccessibleContext().setAccessibleDescription(error == null ? campo.descripcion : error);
    }

    private void actualizarResumen() {
        List<Campo> errores = campos.stream().filter(c -> c.error != null).collect(Collectors.toList());
        if (errores.isEmpty()) {
            resumen.setText(" ");
            detalle.setText(nota);
            return;
        }
        String nombres = errores.stream().map(c -> c.nombre).collect(Collectors.joining(", "));
        resumen.setText("Corrige los campos indicados: " + nombres + ".");
        Campo actual = enfocado != null && enfocado.error != null ? enfocado : errores.get(0);
        detalle.setText(actual.nombre + ": " + actual.error);
    }
}
