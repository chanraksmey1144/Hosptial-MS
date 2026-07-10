package hospitalms.ui.components;

import hospitalms.ui.theme.ThemeManager;
import javax.swing.*;
import java.awt.*;

public class HeaderPanel extends JPanel {
    public HeaderPanel() {
        setLayout(new BorderLayout());
        ThemeManager.setRole(this, ThemeManager.ROLE_SURFACE);
        ThemeManager.applyToComponent(this);
    }
}
