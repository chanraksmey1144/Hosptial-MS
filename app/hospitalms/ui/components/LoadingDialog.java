package hospitalms.ui.components;

import javax.swing.*;

public class LoadingDialog {
    public static void showLoading(String message) {
        JOptionPane.showMessageDialog(null, message, "Loading", JOptionPane.INFORMATION_MESSAGE);
    }
}
