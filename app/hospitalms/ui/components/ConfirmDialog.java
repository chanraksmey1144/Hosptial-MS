package hospitalms.ui.components;

import javax.swing.*;

public class ConfirmDialog {
    public static int show(String message, String title) {
        return JOptionPane.showConfirmDialog(null, message, title, JOptionPane.YES_NO_OPTION);
    }
}
