package Controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Supplier;
import javax.swing.JInternalFrame;
import Vista.*;

public class ControlMenu implements ActionListener {

    frmMenu vista;
    private final JInternalFrame[] formularios = new JInternalFrame[5];

    public ControlMenu(frmMenu vista) {
        this.vista = vista;
        this.vista.itemPacientes.addActionListener(this);
        this.vista.itemDoctores.addActionListener(this);
        this.vista.itemEspecialidades.addActionListener(this);
        this.vista.itemHistorias.addActionListener(this);
        this.vista.itemReportes.addActionListener(this);
        this.vista.itemCerrarSesion.addActionListener(this);
    }//fin constructor

    // Vuelve a mostrar el mismo formulario para conservar campos y consultas de la sesión.
    private void MostrarFrame(JInternalFrame iframe) {
        vista.dspEscritorio.removeAll();
        vista.dspEscritorio.add(iframe, java.awt.BorderLayout.CENTER);
        vista.dspEscritorio.setPreferredSize(new java.awt.Dimension(900, iframe instanceof frmHistoriaClinica ? 470 : 380));
        iframe.setVisible(true);
        vista.dspEscritorio.revalidate();
        vista.centrarContenido();
        vista.dspEscritorio.repaint();
    }//fin metodo

    private void abrir(int indice, Supplier<JInternalFrame> crear) {
        if (formularios[indice] == null) {
            formularios[indice] = crear.get();
            vista.integrarFormulario(formularios[indice]);
        }
        MostrarFrame(formularios[indice]);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.itemEspecialidades) {
            abrir(2, () -> {
                frmEspecialidad fesp = new frmEspecialidad();
                fesp.setTitle("Acceso y registro de Especialidades Médicas");
                new ControlEspecialidad(fesp);
                return fesp;
            });
        }
        if (e.getSource() == vista.itemDoctores) {
            abrir(1, () -> {
                frmDoctor fdoc = new frmDoctor();
                fdoc.setTitle("Acceso y registro de Doctores");
                new ControlDoctor(fdoc);
                return fdoc;
            });
        }
        if (e.getSource() == vista.itemPacientes) {
            abrir(0, () -> {
                frmPaciente fpac = new frmPaciente();
                fpac.setTitle("Registro y Mantenimiento de Pacientes");
                new ControlPaciente(fpac);
                return fpac;
            });
        }
        if (e.getSource() == vista.itemHistorias) {
            abrir(3, () -> {
                frmHistoriaClinica fhc = new frmHistoriaClinica();
                fhc.setTitle("Registro y Mantenimiento de Historias Clínicas");
                new ControlHistoria(fhc);
                return fhc;
            });
        }
        if (e.getSource() == vista.itemReportes) {
            abrir(4, () -> {
                frmReportes frep = new frmReportes();
                frep.setTitle("Reportes y Consultas (Pilas, Colas y PDF)");
                new ControlReportes(frep);
                return frep;
            });
        }
        if (e.getSource() == vista.itemCerrarSesion) {
            vista.dispose();
            frmLogin fl = new frmLogin();
            fl.setTitle("Acceso al Sistema - Posta Médica");
            fl.setLocationRelativeTo(null);
            fl.setVisible(true);
            ControlLogin cl = new ControlLogin(fl);
        }
    }//fin actionPerformed

}//fin de la clase
