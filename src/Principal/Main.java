package Principal;

import Controlador.ControlLogin;
import Vista.frmLogin;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            frmLogin fl = new frmLogin();
            fl.setTitle("ACCESO AL SISTEMA - POSTA MÉDICA");
            new ControlLogin(fl);
            fl.setLocationRelativeTo(null);
            fl.setVisible(true);
        });
    }
}
